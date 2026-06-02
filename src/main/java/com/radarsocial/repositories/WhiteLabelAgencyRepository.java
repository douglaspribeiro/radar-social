package com.radarsocial.repositories;

import com.radarsocial.models.AgencyOrganization;
import com.radarsocial.models.WhiteLabelClientAccount;
import com.radarsocial.models.WhiteLabelClientMember;
import com.radarsocial.models.WhiteLabelPermissionLevel;
import com.radarsocial.models.WhiteLabelUsageReportItem;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class WhiteLabelAgencyRepository {

    private final JdbcClient jdbcClient;

    public WhiteLabelAgencyRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public Optional<AgencyOrganization> findAgencyByAccount(long accountId) {
        return jdbcClient.sql("select * from agency_organizations where account_id = :accountId")
                .param("accountId", accountId)
                .query(this::mapAgency)
                .optional();
    }

    public AgencyOrganization upsertAgency(long accountId, String agencyName, String slug, String logoUrl, String primaryColor, String cnameDomain) {
        Optional<AgencyOrganization> existing = findAgencyByAccount(accountId);
        if (existing.isPresent()) {
            jdbcClient.sql("""
                            update agency_organizations
                            set agency_name = :agencyName, slug = :slug, logo_url = :logoUrl,
                                primary_color = :primaryColor, cname_domain = :cnameDomain,
                                updated_at = current_timestamp
                            where account_id = :accountId
                            """)
                    .param("agencyName", agencyName)
                    .param("slug", slug)
                    .param("logoUrl", logoUrl)
                    .param("primaryColor", primaryColor)
                    .param("cnameDomain", cnameDomain)
                    .param("accountId", accountId)
                    .update();
        } else {
            jdbcClient.sql("""
                            insert into agency_organizations (
                                account_id, agency_name, slug, logo_url, primary_color, cname_domain
                            )
                            values (
                                :accountId, :agencyName, :slug, :logoUrl, :primaryColor, :cnameDomain
                            )
                            """)
                    .param("accountId", accountId)
                    .param("agencyName", agencyName)
                    .param("slug", slug)
                    .param("logoUrl", logoUrl)
                    .param("primaryColor", primaryColor)
                    .param("cnameDomain", cnameDomain)
                    .update();
        }
        return findAgencyByAccount(accountId).orElseThrow();
    }

    public WhiteLabelClientAccount createClient(long agencyId, long accountId, String clientName, String contactEmail,
                                                WhiteLabelPermissionLevel permissionLevel, long monthlyFeeCents) {
        jdbcClient.sql("""
                        insert into white_label_client_accounts (
                            agency_id, account_id, client_name, contact_email, permission_level, monthly_fee_cents
                        )
                        values (
                            :agencyId, :accountId, :clientName, :contactEmail, :permissionLevel, :monthlyFeeCents
                        )
                        """)
                .param("agencyId", agencyId)
                .param("accountId", accountId)
                .param("clientName", clientName)
                .param("contactEmail", contactEmail)
                .param("permissionLevel", permissionLevel.name())
                .param("monthlyFeeCents", monthlyFeeCents)
                .update();
        return jdbcClient.sql("select * from white_label_client_accounts where account_id = :accountId")
                .param("accountId", accountId)
                .query(this::mapClient)
                .single();
    }

    public List<WhiteLabelClientAccount> clients(long agencyId) {
        return jdbcClient.sql("""
                        select * from white_label_client_accounts
                        where agency_id = :agencyId
                        order by created_at desc
                        """)
                .param("agencyId", agencyId)
                .query(this::mapClient)
                .list();
    }

    public Optional<WhiteLabelClientAccount> findClient(long clientAccountId) {
        return jdbcClient.sql("select * from white_label_client_accounts where id = :id")
                .param("id", clientAccountId)
                .query(this::mapClient)
                .optional();
    }

    public long nextClientAccountId() {
        Long maxAccountId = jdbcClient.sql("select max(account_id) from white_label_client_accounts")
                .query(Long.class)
                .optional()
                .orElse(999L);
        return Math.max(1000L, maxAccountId + 1L);
    }

    public WhiteLabelClientMember addMember(long clientAccountId, String email, String displayName,
                                            WhiteLabelPermissionLevel permissionLevel, boolean canManageProfiles,
                                            boolean canExportReports) {
        jdbcClient.sql("""
                        insert into white_label_client_members (
                            client_account_id, email, display_name, permission_level, can_manage_profiles, can_export_reports
                        )
                        values (
                            :clientAccountId, :email, :displayName, :permissionLevel, :canManageProfiles, :canExportReports
                        )
                        """)
                .param("clientAccountId", clientAccountId)
                .param("email", email)
                .param("displayName", displayName)
                .param("permissionLevel", permissionLevel.name())
                .param("canManageProfiles", canManageProfiles)
                .param("canExportReports", canExportReports)
                .update();
        return jdbcClient.sql("select * from white_label_client_members where client_account_id = :clientAccountId order by id desc limit 1")
                .param("clientAccountId", clientAccountId)
                .query(this::mapMember)
                .single();
    }

    public List<WhiteLabelClientMember> members(long agencyId) {
        return jdbcClient.sql("""
                        select m.* from white_label_client_members m
                        join white_label_client_accounts c on c.id = m.client_account_id
                        where c.agency_id = :agencyId
                        order by m.created_at desc
                        """)
                .param("agencyId", agencyId)
                .query(this::mapMember)
                .list();
    }

    public List<WhiteLabelUsageReportItem> usageReport(long agencyId) {
        return clients(agencyId).stream()
                .map(client -> new WhiteLabelUsageReportItem(
                        client,
                        count("select count(*) from monitored_profiles where account_id = :accountId and active = true", client.accountId()),
                        count("""
                                select count(*) from social_publications p
                                join monitored_profiles mp on mp.id = p.profile_id
                                where mp.account_id = :accountId
                                """, client.accountId()),
                        count("""
                                select count(*) from publication_alerts a
                                join social_publications p on p.id = a.publication_id
                                join monitored_profiles mp on mp.id = p.profile_id
                                where mp.account_id = :accountId
                                """, client.accountId()),
                        count("select count(*) from pdf_exports where account_id = :accountId", client.accountId()),
                        count("""
                                select count(*) from crm_timeline_activities a
                                join crm_integrations i on i.id = a.integration_id
                                where i.account_id = :accountId
                                """, client.accountId()),
                        client.monthlyFeeCents()
                ))
                .toList();
    }

    private int count(String sql, long accountId) {
        return jdbcClient.sql(sql)
                .param("accountId", accountId)
                .query(Integer.class)
                .single();
    }

    private AgencyOrganization mapAgency(ResultSet rs, int rowNum) throws SQLException {
        return new AgencyOrganization(
                rs.getLong("id"),
                rs.getLong("account_id"),
                rs.getString("agency_name"),
                rs.getString("slug"),
                rs.getString("logo_url"),
                rs.getString("primary_color"),
                rs.getString("cname_domain"),
                rs.getBoolean("active"),
                rs.getObject("created_at", OffsetDateTime.class),
                rs.getObject("updated_at", OffsetDateTime.class)
        );
    }

    private WhiteLabelClientAccount mapClient(ResultSet rs, int rowNum) throws SQLException {
        return new WhiteLabelClientAccount(
                rs.getLong("id"),
                rs.getLong("agency_id"),
                rs.getLong("account_id"),
                rs.getString("client_name"),
                rs.getString("contact_email"),
                WhiteLabelPermissionLevel.valueOf(rs.getString("permission_level")),
                rs.getLong("monthly_fee_cents"),
                rs.getBoolean("active"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }

    private WhiteLabelClientMember mapMember(ResultSet rs, int rowNum) throws SQLException {
        return new WhiteLabelClientMember(
                rs.getLong("id"),
                rs.getLong("client_account_id"),
                rs.getString("email"),
                rs.getString("display_name"),
                WhiteLabelPermissionLevel.valueOf(rs.getString("permission_level")),
                rs.getBoolean("can_manage_profiles"),
                rs.getBoolean("can_export_reports"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }
}
