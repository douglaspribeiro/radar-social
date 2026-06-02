package com.radarsocial.services;

import com.radarsocial.models.QuotaResource;
import com.radarsocial.models.QuotaStatus;
import com.radarsocial.repositories.MonitoredProfileRepository;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuotaService {

    public static final long DEFAULT_ACCOUNT_ID = 1L;

    private final JdbcClient jdbcClient;
    private final MonitoredProfileRepository profileRepository;

    public QuotaService(JdbcClient jdbcClient, MonitoredProfileRepository profileRepository) {
        this.jdbcClient = jdbcClient;
        this.profileRepository = profileRepository;
    }

    public QuotaStatus profileQuota() {
        int used = profileRepository.countActiveProfiles();
        int limit = limitFor(QuotaResource.PROFILES);
        return buildStatus(QuotaResource.PROFILES, used, limit);
    }

    public QuotaStatus termQuota(int used) {
        int limit = limitFor(QuotaResource.TERMS);
        return buildStatus(QuotaResource.TERMS, used, limit);
    }

    public void ensureProfileQuotaAvailable() {
        QuotaStatus status = profileQuota();
        if (status.limitReached()) {
            queueNudge(status);
            throw new QuotaExceededException("Limite de perfis do plano freemium atingido");
        }
        if (status.nearLimit()) {
            queueNudge(status);
        }
    }

    public void ensureTermQuotaAvailable(int used) {
        QuotaStatus status = termQuota(used);
        if (status.limitReached()) {
            queueNudge(status);
            throw new QuotaExceededException("Limite de termos do plano freemium atingido");
        }
        if (status.nearLimit()) {
            queueNudge(status);
        }
    }

    @Transactional
    public void queueNudge(QuotaStatus status) {
        boolean alreadyQueued = jdbcClient.sql("""
                        select count(*) from quota_nudges
                        where account_id = :accountId
                          and resource = :resource
                          and sent = false
                        """)
                .param("accountId", DEFAULT_ACCOUNT_ID)
                .param("resource", status.resource().name())
                .query(Integer.class)
                .single() > 0;

        if (!alreadyQueued) {
            jdbcClient.sql("""
                            insert into quota_nudges (account_id, resource, usage_percent, message)
                            values (:accountId, :resource, :usagePercent, :message)
                            """)
                    .param("accountId", DEFAULT_ACCOUNT_ID)
                    .param("resource", status.resource().name())
                    .param("usagePercent", status.usagePercent())
                    .param("message", messageFor(status.resource()))
                    .update();
        }
    }

    private String messageFor(QuotaResource resource) {
        if (resource == QuotaResource.TERMS) {
            return "Voce esta perto do limite do plano freemium. Faca upgrade para monitorar mais palavras-chave e hashtags.";
        }
        return "Voce esta perto do limite do plano freemium. Faca upgrade para monitorar mais perfis.";
    }

    private int limitFor(QuotaResource resource) {
        return jdbcClient.sql("""
                        select q.limit_value
                        from account_subscriptions s
                        join plan_quotas q on q.plan_code = s.plan_code
                        where s.account_id = :accountId
                          and q.resource = :resource
                        """)
                .param("accountId", DEFAULT_ACCOUNT_ID)
                .param("resource", resource.name())
                .query(Integer.class)
                .single();
    }

    private QuotaStatus buildStatus(QuotaResource resource, int used, int limit) {
        int usagePercent = limit == 0 ? 100 : Math.min(100, (int) Math.ceil((used * 100.0) / limit));
        return new QuotaStatus(
                resource,
                used,
                limit,
                usagePercent,
                usagePercent >= 80,
                used >= limit,
                "/checkout?plan=pro&source=quota_" + resource.name().toLowerCase()
        );
    }
}
