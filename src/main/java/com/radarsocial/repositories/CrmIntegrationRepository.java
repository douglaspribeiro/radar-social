package com.radarsocial.repositories;

import com.radarsocial.models.CrmIntegration;
import com.radarsocial.models.CrmObjectMapping;
import com.radarsocial.models.CrmObjectType;
import com.radarsocial.models.CrmProvider;
import com.radarsocial.models.CrmTimelineActivity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class CrmIntegrationRepository {

    private final JdbcClient jdbcClient;

    public CrmIntegrationRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public CrmIntegration saveIntegration(CrmIntegration integration) {
        jdbcClient.sql("""
                        insert into crm_integrations (
                            account_id, provider, name, access_token, api_base_url, active
                        )
                        values (
                            :accountId, :provider, :name, :accessToken, :apiBaseUrl, :active
                        )
                        """)
                .param("accountId", integration.accountId())
                .param("provider", integration.provider().name())
                .param("name", integration.name())
                .param("accessToken", integration.accessToken())
                .param("apiBaseUrl", integration.apiBaseUrl())
                .param("active", integration.active())
                .update();
        return jdbcClient.sql("""
                        select * from crm_integrations
                        where account_id = :accountId and provider = :provider
                        order by id desc
                        limit 1
                        """)
                .param("accountId", integration.accountId())
                .param("provider", integration.provider().name())
                .query(this::mapIntegration)
                .single();
    }

    public List<CrmIntegration> integrations(long accountId) {
        return jdbcClient.sql("""
                        select * from crm_integrations
                        where account_id = :accountId
                        order by created_at desc
                        """)
                .param("accountId", accountId)
                .query(this::mapIntegration)
                .list();
    }

    public Optional<CrmIntegration> activeIntegration(long accountId, CrmProvider provider) {
        return jdbcClient.sql("""
                        select * from crm_integrations
                        where account_id = :accountId and provider = :provider and active = true
                        order by id desc
                        limit 1
                        """)
                .param("accountId", accountId)
                .param("provider", provider.name())
                .query(this::mapIntegration)
                .optional();
    }

    public CrmObjectMapping saveMapping(CrmObjectMapping mapping) {
        jdbcClient.sql("""
                        insert into crm_object_mappings (
                            account_id, profile_id, provider, object_type, external_object_id, external_object_name
                        )
                        values (
                            :accountId, :profileId, :provider, :objectType, :externalObjectId, :externalObjectName
                        )
                        """)
                .param("accountId", mapping.accountId())
                .param("profileId", mapping.profileId())
                .param("provider", mapping.provider().name())
                .param("objectType", mapping.objectType().name())
                .param("externalObjectId", mapping.externalObjectId())
                .param("externalObjectName", mapping.externalObjectName())
                .update();
        return jdbcClient.sql("""
                        select * from crm_object_mappings
                        where account_id = :accountId and profile_id = :profileId
                        order by id desc
                        limit 1
                        """)
                .param("accountId", mapping.accountId())
                .param("profileId", mapping.profileId())
                .query(this::mapMapping)
                .single();
    }

    public List<CrmObjectMapping> mappings(long accountId) {
        return jdbcClient.sql("""
                        select * from crm_object_mappings
                        where account_id = :accountId
                        order by created_at desc
                        """)
                .param("accountId", accountId)
                .query(this::mapMapping)
                .list();
    }

    public List<CrmObjectMapping> mappingsForProfile(long accountId, long profileId) {
        return jdbcClient.sql("""
                        select * from crm_object_mappings
                        where account_id = :accountId and profile_id = :profileId
                        order by created_at desc
                        """)
                .param("accountId", accountId)
                .param("profileId", profileId)
                .query(this::mapMapping)
                .list();
    }

    public CrmTimelineActivity saveActivity(CrmTimelineActivity activity) {
        jdbcClient.sql("""
                        insert into crm_timeline_activities (
                            integration_id, mapping_id, profile_id, publication_id, provider, event_type,
                            title, body, payload, status, external_activity_id, response_body
                        )
                        values (
                            :integrationId, :mappingId, :profileId, :publicationId, :provider, :eventType,
                            :title, :body, :payload, :status, :externalActivityId, :responseBody
                        )
                        """)
                .param("integrationId", activity.integrationId())
                .param("mappingId", activity.mappingId())
                .param("profileId", activity.profileId())
                .param("publicationId", activity.publicationId())
                .param("provider", activity.provider().name())
                .param("eventType", activity.eventType())
                .param("title", activity.title())
                .param("body", activity.body())
                .param("payload", activity.payload())
                .param("status", activity.status())
                .param("externalActivityId", activity.externalActivityId())
                .param("responseBody", truncate(activity.responseBody()))
                .update();
        return jdbcClient.sql("""
                        select * from crm_timeline_activities
                        where integration_id = :integrationId
                        order by id desc
                        limit 1
                        """)
                .param("integrationId", activity.integrationId())
                .query(this::mapActivity)
                .single();
    }

    public List<CrmTimelineActivity> recentActivities(long accountId, int limit) {
        return jdbcClient.sql("""
                        select a.* from crm_timeline_activities a
                        join crm_integrations i on i.id = a.integration_id
                        where i.account_id = :accountId
                        order by a.synced_at desc
                        limit :limit
                        """)
                .param("accountId", accountId)
                .param("limit", limit)
                .query(this::mapActivity)
                .list();
    }

    private String truncate(String value) {
        if (value == null || value.length() <= 1000) {
            return value;
        }
        return value.substring(0, 1000);
    }

    private CrmIntegration mapIntegration(ResultSet rs, int rowNum) throws SQLException {
        return new CrmIntegration(
                rs.getLong("id"),
                rs.getLong("account_id"),
                CrmProvider.valueOf(rs.getString("provider")),
                rs.getString("name"),
                rs.getString("access_token"),
                rs.getString("api_base_url"),
                rs.getBoolean("active"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }

    private CrmObjectMapping mapMapping(ResultSet rs, int rowNum) throws SQLException {
        return new CrmObjectMapping(
                rs.getLong("id"),
                rs.getLong("account_id"),
                rs.getLong("profile_id"),
                CrmProvider.valueOf(rs.getString("provider")),
                CrmObjectType.valueOf(rs.getString("object_type")),
                rs.getString("external_object_id"),
                rs.getString("external_object_name"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }

    private CrmTimelineActivity mapActivity(ResultSet rs, int rowNum) throws SQLException {
        return new CrmTimelineActivity(
                rs.getLong("id"),
                rs.getLong("integration_id"),
                rs.getLong("mapping_id"),
                rs.getLong("profile_id"),
                (Long) rs.getObject("publication_id"),
                CrmProvider.valueOf(rs.getString("provider")),
                rs.getString("event_type"),
                rs.getString("title"),
                rs.getString("body"),
                rs.getString("payload"),
                rs.getString("status"),
                rs.getString("external_activity_id"),
                rs.getString("response_body"),
                rs.getObject("synced_at", OffsetDateTime.class)
        );
    }
}
