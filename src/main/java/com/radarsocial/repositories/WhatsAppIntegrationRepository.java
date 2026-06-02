package com.radarsocial.repositories;

import com.radarsocial.models.AlertFrequency;
import com.radarsocial.models.WhatsAppConfiguration;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Repository
public class WhatsAppIntegrationRepository {

    private final JdbcClient jdbcClient;

    public WhatsAppIntegrationRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public Optional<WhatsAppConfiguration> find(long accountId) {
        return jdbcClient.sql("select * from whatsapp_configurations where account_id = :accountId")
                .param("accountId", accountId)
                .query(this::map)
                .optional();
    }

    public WhatsAppConfiguration save(WhatsAppConfiguration configuration) {
        jdbcClient.sql("""
                        merge into whatsapp_configurations (
                            account_id, phone_number_id, recipient_phone, access_token,
                            enabled, alert_frequency, opted_in, verification_code,
                            enabled_events, allowed_from_hour, allowed_to_hour
                        )
                        key(account_id)
                        values (
                            :accountId, :phoneNumberId, :recipientPhone, :accessToken,
                            :enabled, :alertFrequency, :optedIn, :verificationCode,
                            :enabledEvents, :allowedFromHour, :allowedToHour
                        )
                        """)
                .param("accountId", configuration.accountId())
                .param("phoneNumberId", configuration.phoneNumberId())
                .param("recipientPhone", configuration.recipientPhone())
                .param("accessToken", configuration.accessToken())
                .param("enabled", configuration.enabled())
                .param("alertFrequency", configuration.alertFrequency().name())
                .param("optedIn", configuration.optedIn())
                .param("verificationCode", configuration.verificationCode())
                .param("enabledEvents", configuration.enabledEvents())
                .param("allowedFromHour", configuration.allowedFromHour())
                .param("allowedToHour", configuration.allowedToHour())
                .update();
        return find(configuration.accountId()).orElseThrow();
    }

    public WhatsAppConfiguration markVerified(long accountId) {
        jdbcClient.sql("""
                        update whatsapp_configurations
                        set opted_in = true
                        where account_id = :accountId
                        """)
                .param("accountId", accountId)
                .update();
        return find(accountId).orElseThrow();
    }

    public void recordDelivery(long accountId, long publicationId, String status) {
        jdbcClient.sql("""
                        insert into whatsapp_deliveries (account_id, publication_id, status)
                        values (:accountId, :publicationId, :status)
                        """)
                .param("accountId", accountId)
                .param("publicationId", publicationId)
                .param("status", status)
                .update();
    }

    private WhatsAppConfiguration map(ResultSet rs, int rowNum) throws SQLException {
        return new WhatsAppConfiguration(
                rs.getLong("account_id"),
                rs.getString("phone_number_id"),
                rs.getString("recipient_phone"),
                rs.getString("access_token"),
                rs.getBoolean("enabled"),
                AlertFrequency.valueOf(rs.getString("alert_frequency")),
                rs.getBoolean("opted_in"),
                rs.getString("verification_code"),
                rs.getString("enabled_events"),
                rs.getInt("allowed_from_hour"),
                rs.getInt("allowed_to_hour")
        );
    }
}
