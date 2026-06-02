package com.radarsocial.repositories;

import com.radarsocial.models.WebhookDelivery;
import com.radarsocial.models.WebhookEventType;
import com.radarsocial.models.WebhookSubscription;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class WebhookRepository {

    private final JdbcClient jdbcClient;

    public WebhookRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public WebhookSubscription save(WebhookSubscription subscription) {
        jdbcClient.sql("""
                        insert into webhook_subscriptions (
                            account_id, name, target_url, secret, enabled_events, active
                        )
                        values (
                            :accountId, :name, :targetUrl, :secret, :enabledEvents, :active
                        )
                        """)
                .param("accountId", subscription.accountId())
                .param("name", subscription.name())
                .param("targetUrl", subscription.targetUrl())
                .param("secret", subscription.secret())
                .param("enabledEvents", subscription.enabledEvents())
                .param("active", subscription.active())
                .update();
        return jdbcClient.sql("""
                        select * from webhook_subscriptions
                        where account_id = :accountId
                        order by id desc
                        limit 1
                        """)
                .param("accountId", subscription.accountId())
                .query(this::mapSubscription)
                .single();
    }

    public Optional<WebhookSubscription> findById(long id) {
        return jdbcClient.sql("select * from webhook_subscriptions where id = :id")
                .param("id", id)
                .query(this::mapSubscription)
                .optional();
    }

    public List<WebhookSubscription> findActiveForEvent(long accountId, WebhookEventType eventType) {
        return jdbcClient.sql("""
                        select * from webhook_subscriptions
                        where account_id = :accountId
                          and active = true
                          and (enabled_events like '%ALL%' or enabled_events like :eventToken)
                        order by created_at desc
                        """)
                .param("accountId", accountId)
                .param("eventToken", "%" + eventType.name() + "%")
                .query(this::mapSubscription)
                .list();
    }

    public List<WebhookSubscription> findAll(long accountId) {
        return jdbcClient.sql("""
                        select * from webhook_subscriptions
                        where account_id = :accountId
                        order by created_at desc
                        """)
                .param("accountId", accountId)
                .query(this::mapSubscription)
                .list();
    }

    public WebhookDelivery saveDelivery(WebhookSubscription subscription, WebhookEventType eventType, String payload,
                                        String signature, String status, Integer responseStatus, String responseBody,
                                        int attemptCount, OffsetDateTime nextRetryAt) {
        jdbcClient.sql("""
                        insert into webhook_deliveries (
                            subscription_id, event_type, payload, signature, status, response_status,
                            response_body, attempt_count, next_retry_at
                        )
                        values (
                            :subscriptionId, :eventType, :payload, :signature, :status, :responseStatus,
                            :responseBody, :attemptCount, :nextRetryAt
                        )
                        """)
                .param("subscriptionId", subscription.id())
                .param("eventType", eventType.name())
                .param("payload", payload)
                .param("signature", signature)
                .param("status", status)
                .param("responseStatus", responseStatus)
                .param("responseBody", truncate(responseBody))
                .param("attemptCount", attemptCount)
                .param("nextRetryAt", nextRetryAt)
                .update();
        return jdbcClient.sql("""
                        select * from webhook_deliveries
                        where subscription_id = :subscriptionId
                        order by id desc
                        limit 1
                        """)
                .param("subscriptionId", subscription.id())
                .query(this::mapDelivery)
                .single();
    }

    public List<WebhookDelivery> recentDeliveries(int limit) {
        return jdbcClient.sql("""
                        select * from webhook_deliveries
                        order by created_at desc
                        limit :limit
                        """)
                .param("limit", limit)
                .query(this::mapDelivery)
                .list();
    }

    private String truncate(String value) {
        if (value == null || value.length() <= 1000) {
            return value;
        }
        return value.substring(0, 1000);
    }

    private WebhookSubscription mapSubscription(ResultSet rs, int rowNum) throws SQLException {
        return new WebhookSubscription(
                rs.getLong("id"),
                rs.getLong("account_id"),
                rs.getString("name"),
                rs.getString("target_url"),
                rs.getString("secret"),
                rs.getString("enabled_events"),
                rs.getBoolean("active"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }

    private WebhookDelivery mapDelivery(ResultSet rs, int rowNum) throws SQLException {
        return new WebhookDelivery(
                rs.getLong("id"),
                rs.getLong("subscription_id"),
                WebhookEventType.valueOf(rs.getString("event_type")),
                rs.getString("payload"),
                rs.getString("signature"),
                rs.getString("status"),
                (Integer) rs.getObject("response_status"),
                rs.getString("response_body"),
                rs.getInt("attempt_count"),
                rs.getObject("next_retry_at", OffsetDateTime.class),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }
}
