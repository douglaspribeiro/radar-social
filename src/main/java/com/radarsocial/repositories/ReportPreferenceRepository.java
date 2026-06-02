package com.radarsocial.repositories;

import com.radarsocial.models.ReportPreference;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Optional;

@Repository
public class ReportPreferenceRepository {

    private final JdbcClient jdbcClient;

    public ReportPreferenceRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public ReportPreference defaultPreference(long accountId) {
        return new ReportPreference(
                accountId,
                "owner@radarsocial.local",
                DayOfWeek.MONDAY,
                LocalTime.of(8, 0),
                "America/Sao_Paulo",
                true,
                "default-" + accountId
        );
    }

    public ReportPreference findOrDefault(long accountId) {
        return findByAccountId(accountId).orElseGet(() -> defaultPreference(accountId));
    }

    public Optional<ReportPreference> findByAccountId(long accountId) {
        return jdbcClient.sql("select * from report_preferences where account_id = :accountId")
                .param("accountId", accountId)
                .query(this::map)
                .optional();
    }

    public Optional<ReportPreference> findByUnsubscribeToken(String token) {
        return jdbcClient.sql("select * from report_preferences where unsubscribe_token = :token")
                .param("token", token)
                .query(this::map)
                .optional();
    }

    public ReportPreference save(ReportPreference preference) {
        jdbcClient.sql("""
                        merge into report_preferences (
                            account_id, email, send_day, send_time, timezone, subscribed, unsubscribe_token
                        )
                        key(account_id)
                        values (:accountId, :email, :sendDay, :sendTime, :timezone, :subscribed, :unsubscribeToken)
                        """)
                .param("accountId", preference.accountId())
                .param("email", preference.email())
                .param("sendDay", preference.sendDay().name())
                .param("sendTime", preference.sendTime())
                .param("timezone", preference.timezone())
                .param("subscribed", preference.subscribed())
                .param("unsubscribeToken", preference.unsubscribeToken())
                .update();
        return findByAccountId(preference.accountId())
                .orElseThrow(() -> new IllegalStateException("Saved report preference was not found"));
    }

    public void unsubscribe(String token) {
        jdbcClient.sql("update report_preferences set subscribed = false where unsubscribe_token = :token")
                .param("token", token)
                .update();
    }

    private ReportPreference map(ResultSet rs, int rowNum) throws SQLException {
        return new ReportPreference(
                rs.getLong("account_id"),
                rs.getString("email"),
                DayOfWeek.valueOf(rs.getString("send_day")),
                rs.getObject("send_time", LocalTime.class),
                rs.getString("timezone"),
                rs.getBoolean("subscribed"),
                rs.getString("unsubscribe_token")
        );
    }
}

