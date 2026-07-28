package com.radarsocial.repositories;

import com.radarsocial.models.BenchmarkPublication;
import com.radarsocial.models.OwnSocialAccount;
import com.radarsocial.models.PublicationType;
import com.radarsocial.models.SocialNetwork;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ContentBenchmarkRepository {

    private final JdbcClient jdbcClient;

    public ContentBenchmarkRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public OwnSocialAccount upsertOwnAccount(long accountId, SocialNetwork network, String profileHandle, String accessToken) {
        Optional<OwnSocialAccount> existing = findOwnAccount(accountId, network, profileHandle);
        if (existing.isPresent()) {
            jdbcClient.sql("""
                            update own_social_accounts
                            set access_token = :accessToken, active = true
                            where id = :id
                            """)
                    .param("accessToken", accessToken)
                    .param("id", existing.get().id())
                    .update();
            return findOwnAccount(accountId, network, profileHandle).orElseThrow();
        }
        jdbcClient.sql("""
                        insert into own_social_accounts (account_id, network, profile_handle, access_token)
                        values (:accountId, :network, :profileHandle, :accessToken)
                        """)
                .param("accountId", accountId)
                .param("network", network.name())
                .param("profileHandle", normalizeHandle(profileHandle))
                .param("accessToken", accessToken)
                .update();
        return findOwnAccount(accountId, network, profileHandle).orElseThrow();
    }

    public Optional<OwnSocialAccount> findOwnAccount(long accountId, SocialNetwork network, String profileHandle) {
        return jdbcClient.sql("""
                        select * from own_social_accounts
                        where account_id = :accountId and network = :network and profile_handle = :profileHandle
                        """)
                .param("accountId", accountId)
                .param("network", network.name())
                .param("profileHandle", normalizeHandle(profileHandle))
                .query(this::mapOwnAccount)
                .optional();
    }

    public List<OwnSocialAccount> ownAccounts(long accountId) {
        return jdbcClient.sql("""
                        select * from own_social_accounts
                        where account_id = :accountId
                        order by connected_at desc
                        """)
                .param("accountId", accountId)
                .query(this::mapOwnAccount)
                .list();
    }

    public void saveOwnPublication(long ownAccountId, String externalId, PublicationType type, String text,
                                   String metadataJson, OffsetDateTime publishedAt) {
        jdbcClient.sql("""
                        insert into own_social_publications (
                            own_account_id, external_id, publication_type, text, metadata_json, published_at
                        )
                        values (
                            :ownAccountId, :externalId, :type, :text, :metadataJson, :publishedAt
                        )
                        on duplicate key update
                            publication_type = values(publication_type),
                            text = values(text),
                            metadata_json = values(metadata_json),
                            published_at = values(published_at),
                            captured_at = current_timestamp
                        """)
                .param("ownAccountId", ownAccountId)
                .param("externalId", externalId)
                .param("type", type.name())
                .param("text", text)
                .param("metadataJson", metadataJson)
                .param("publishedAt", publishedAt)
                .update();
    }

    public void updateInstagramSync(long ownAccountId, String instagramUserId, String error) {
        jdbcClient.sql("""
                        update own_social_accounts
                        set instagram_user_id = coalesce(:instagramUserId, instagram_user_id),
                            last_synced_at = current_timestamp,
                            sync_error = :error
                        where id = :id
                        """)
                .param("instagramUserId", instagramUserId)
                .param("error", error)
                .param("id", ownAccountId)
                .update();
    }

    public List<BenchmarkPublication> competitorPublications(OffsetDateTime since) {
        return jdbcClient.sql("""
                        select mp.handle, mp.network, p.publication_type, p.metadata_json, p.published_at
                        from social_publications p
                        join monitored_profiles mp on mp.id = p.profile_id
                        where p.published_at >= :since
                        order by p.published_at desc
                        """)
                .param("since", since)
                .query((rs, rowNum) -> mapBenchmark(rs, false))
                .list();
    }

    public List<BenchmarkPublication> ownPublications(long accountId, OffsetDateTime since) {
        return jdbcClient.sql("""
                        select a.profile_handle as handle, a.network, p.publication_type, p.metadata_json, p.published_at
                        from own_social_publications p
                        join own_social_accounts a on a.id = p.own_account_id
                        where a.account_id = :accountId and p.published_at >= :since
                        order by p.published_at desc
                        """)
                .param("accountId", accountId)
                .param("since", since)
                .query((rs, rowNum) -> mapBenchmark(rs, true))
                .list();
    }

    private BenchmarkPublication mapBenchmark(ResultSet rs, boolean ownAccount) throws SQLException {
        return new BenchmarkPublication(
                rs.getString("handle"),
                SocialNetwork.valueOf(rs.getString("network")),
                PublicationType.valueOf(rs.getString("publication_type")),
                rs.getString("metadata_json"),
                rs.getObject("published_at", OffsetDateTime.class),
                ownAccount
        );
    }

    private OwnSocialAccount mapOwnAccount(ResultSet rs, int rowNum) throws SQLException {
        return new OwnSocialAccount(
                rs.getLong("id"),
                rs.getLong("account_id"),
                SocialNetwork.valueOf(rs.getString("network")),
                rs.getString("profile_handle"),
                rs.getString("access_token"),
                rs.getString("instagram_user_id"),
                rs.getBoolean("active"),
                rs.getObject("connected_at", OffsetDateTime.class)
        );
    }

    private String normalizeHandle(String handle) {
        return handle.trim().replaceFirst("^@", "").toLowerCase();
    }
}
