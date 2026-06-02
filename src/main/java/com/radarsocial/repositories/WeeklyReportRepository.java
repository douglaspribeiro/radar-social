package com.radarsocial.repositories;

import com.radarsocial.models.WeeklyReport;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;

@Repository
public class WeeklyReportRepository {

    private final JdbcClient jdbcClient;

    public WeeklyReportRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public WeeklyReport save(WeeklyReport report) {
        jdbcClient.sql("""
                        insert into weekly_reports (
                            account_id, period_start, period_end, subject, html_body,
                            publication_count, alert_count
                        )
                        values (
                            :accountId, :periodStart, :periodEnd, :subject, :htmlBody,
                            :publicationCount, :alertCount
                        )
                        """)
                .param("accountId", report.accountId())
                .param("periodStart", report.periodStart())
                .param("periodEnd", report.periodEnd())
                .param("subject", report.subject())
                .param("htmlBody", report.htmlBody())
                .param("publicationCount", report.publicationCount())
                .param("alertCount", report.alertCount())
                .update();

        return jdbcClient.sql("""
                        select * from weekly_reports
                        where account_id = :accountId
                        order by id desc
                        limit 1
                        """)
                .param("accountId", report.accountId())
                .query(this::map)
                .single();
    }

    public List<WeeklyReport> findRecent(int limit) {
        return jdbcClient.sql("select * from weekly_reports order by created_at desc limit :limit")
                .param("limit", limit)
                .query(this::map)
                .list();
    }

    private WeeklyReport map(ResultSet rs, int rowNum) throws SQLException {
        return new WeeklyReport(
                rs.getLong("id"),
                rs.getLong("account_id"),
                rs.getObject("period_start", OffsetDateTime.class),
                rs.getObject("period_end", OffsetDateTime.class),
                rs.getString("subject"),
                rs.getString("html_body"),
                rs.getInt("publication_count"),
                rs.getInt("alert_count")
        );
    }
}

