package com.radarsocial.repositories;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class EmailDeliveryRepository {

    private final JdbcClient jdbcClient;

    public EmailDeliveryRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public void save(long reportId, String provider, String recipient, String status, String providerMessageId) {
        jdbcClient.sql("""
                        insert into email_deliveries (report_id, provider, recipient, status, provider_message_id)
                        values (:reportId, :provider, :recipient, :status, :providerMessageId)
                        """)
                .param("reportId", reportId)
                .param("provider", provider)
                .param("recipient", recipient)
                .param("status", status)
                .param("providerMessageId", providerMessageId)
                .update();
    }
}

