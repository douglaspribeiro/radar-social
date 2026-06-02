package com.radarsocial.services;

import com.radarsocial.models.AgencyBrandingRequest;
import com.radarsocial.models.AgencyOrganization;
import com.radarsocial.models.MonitoredProfile;
import com.radarsocial.models.WhiteLabelClientAccount;
import com.radarsocial.models.WhiteLabelClientAccountRequest;
import com.radarsocial.models.WhiteLabelClientMember;
import com.radarsocial.models.WhiteLabelClientMemberRequest;
import com.radarsocial.models.WhiteLabelClientProfileRequest;
import com.radarsocial.models.WhiteLabelPermissionLevel;
import com.radarsocial.models.WhiteLabelUsageReportItem;
import com.radarsocial.repositories.MonitoredProfileRepository;
import com.radarsocial.repositories.WhiteLabelAgencyRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class WhiteLabelAgencyService {

    private static final long DEFAULT_AGENCY_ACCOUNT_ID = QuotaService.DEFAULT_ACCOUNT_ID;

    private final WhiteLabelAgencyRepository repository;
    private final MonitoredProfileRepository profileRepository;

    public WhiteLabelAgencyService(WhiteLabelAgencyRepository repository, MonitoredProfileRepository profileRepository) {
        this.repository = repository;
        this.profileRepository = profileRepository;
    }

    public AgencyOrganization saveBranding(AgencyBrandingRequest request) {
        return repository.upsertAgency(
                DEFAULT_AGENCY_ACCOUNT_ID,
                request.agencyName().trim(),
                normalizeSlug(request.slug()),
                blankToNull(request.logoUrl()),
                normalizeColor(request.primaryColor()),
                blankToNull(request.cnameDomain())
        );
    }

    public AgencyDashboard dashboard() {
        AgencyOrganization agency = ensureAgency();
        List<WhiteLabelUsageReportItem> usage = repository.usageReport(agency.id());
        long totalMonthlyFeeCents = usage.stream()
                .mapToLong(WhiteLabelUsageReportItem::monthlyFeeCents)
                .sum();
        return new AgencyDashboard(
                agency,
                repository.clients(agency.id()),
                repository.members(agency.id()),
                usage,
                totalMonthlyFeeCents
        );
    }

    public WhiteLabelClientAccount createClient(WhiteLabelClientAccountRequest request) {
        AgencyOrganization agency = ensureAgency();
        return repository.createClient(
                agency.id(),
                repository.nextClientAccountId(),
                request.clientName().trim(),
                request.contactEmail().trim().toLowerCase(Locale.ROOT),
                request.permissionLevel(),
                request.monthlyFeeCents()
        );
    }

    public WhiteLabelClientMember addMember(WhiteLabelClientMemberRequest request) {
        WhiteLabelClientAccount client = requireClient(request.clientAccountId());
        return repository.addMember(
                client.id(),
                request.email().trim().toLowerCase(Locale.ROOT),
                request.displayName().trim(),
                request.permissionLevel(),
                request.canManageProfiles(),
                request.canExportReports()
        );
    }

    public MonitoredProfile connectClientProfile(WhiteLabelClientProfileRequest request) {
        WhiteLabelClientAccount client = requireClient(request.clientAccountId());
        return profileRepository.saveForAccount(
                client.accountId(),
                request.displayName().trim(),
                request.handle().trim(),
                request.network()
        );
    }

    public AgencyOrganization ensureAgency() {
        return repository.findAgencyByAccount(DEFAULT_AGENCY_ACCOUNT_ID)
                .orElseGet(() -> repository.upsertAgency(
                        DEFAULT_AGENCY_ACCOUNT_ID,
                        "RadarSocial Agency",
                        "radarsocial-agency",
                        null,
                        "#176b5b",
                        null
                ));
    }

    private WhiteLabelClientAccount requireClient(long clientAccountId) {
        AgencyOrganization agency = ensureAgency();
        WhiteLabelClientAccount client = repository.findClient(clientAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Subconta white-label nao encontrada"));
        if (client.agencyId() != agency.id()) {
            throw new IllegalArgumentException("Subconta nao pertence a agencia atual");
        }
        return client;
    }

    private String normalizeSlug(String slug) {
        return slug.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9-]+", "-")
                .replaceAll("(^-+|-+$)", "");
    }

    private String normalizeColor(String color) {
        String normalized = color.trim();
        if (!normalized.matches("^#[0-9a-fA-F]{6}$")) {
            throw new IllegalArgumentException("Cor primaria deve estar no formato #RRGGBB");
        }
        return normalized.toLowerCase(Locale.ROOT);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public record AgencyDashboard(
            AgencyOrganization agency,
            List<WhiteLabelClientAccount> clients,
            List<WhiteLabelClientMember> members,
            List<WhiteLabelUsageReportItem> usage,
            long totalMonthlyFeeCents
    ) {
    }
}
