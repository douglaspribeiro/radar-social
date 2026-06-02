package com.radarsocial.repositories;

import com.radarsocial.models.SlackInstallation;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Repository
public class SlackIntegrationRepository {

    private final JdbcClient jdbcClient;

    public SlackIntegrationRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public Optional<SlackInstallation> find(long accountId) {
        return jdbcClient.sql("select * from slack_installations where account_id = :accountId")
                .param("accountId", accountId)
                .query(this::map)
                .optional();
    }

    public SlackInstallation save(SlackInstallation installation) {
        jdbcClient.sql("""
                        merge into slack_installations (
                            account_id, workspace_id, workspace_name, channel_id,
                            channel_name, webhook_url, enabled_events
                        )
                        key(account_id)
                        values (
                            :accountId, :workspaceId, :workspaceName, :channelId,
                            :channelName, :webhookUrl, :enabledEvents
                        )
                        """)
                .param("accountId", installation.accountId())
                .param("workspaceId", installation.workspaceId())
                .param("workspaceName", installation.workspaceName())
                .param("channelId", installation.channelId())
                .param("channelName", installation.channelName())
                .param("webhookUrl", installation.webhookUrl())
                .param("enabledEvents", installation.enabledEvents())
                .update();
        return find(installation.accountId()).orElseThrow();
    }

    public void recordDelivery(long accountId, long publicationId, String status) {
        jdbcClient.sql("""
                        insert into slack_deliveries (account_id, publication_id, status)
                        values (:accountId, :publicationId, :status)
                        """)
                .param("accountId", accountId)
                .param("publicationId", publicationId)
                .param("status", status)
                .update();
    }

    private SlackInstallation map(ResultSet rs, int rowNum) throws SQLException {
        return new SlackInstallation(
                rs.getLong("account_id"),
                rs.getString("workspace_id"),
                rs.getString("workspace_name"),
                rs.getString("channel_id"),
                rs.getString("channel_name"),
                rs.getString("webhook_url"),
                rs.getBoolean("enabled_events")
        );
    }
}

