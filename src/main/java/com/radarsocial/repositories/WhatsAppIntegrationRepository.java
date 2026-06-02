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
                            enabled, alert_frequency
                        )
                        key(account_id)
                        values (
                            :accountId, :phoneNumberId, :recipientPhone, :accessToken,
                            :enabled, :alertFrequency
                        )
                        """)
                .param("accountId", configuration.accountId())
                .param("phoneNumberId", configuration.phoneNumberId())
                .param("recipientPhone", configuration.recipientPhone())
                .param("accessToken", configuration.accessToken())
                .param("enabled", configuration.enabled())
                .param("alertFrequency", configuration.alertFrequency().name())
                .update();
        return find(configuration.accountId()).orElseThrow();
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
                AlertFrequency.valueOf(rs.getString("alert_frequency"))
        );
    }
}
