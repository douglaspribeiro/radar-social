package com.radarsocial.repositories;

import com.radarsocial.models.PdfExportJob;
import com.radarsocial.models.PdfExportStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;

@Repository
public class PdfExportRepository {

    private final JdbcClient jdbcClient;

    public PdfExportRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public PdfExportJob create(long accountId, String title, String logoUrl) {
        jdbcClient.sql("""
                        insert into pdf_exports (account_id, title, logo_url, status)
                        values (:accountId, :title, :logoUrl, :status)
                        """)
                .param("accountId", accountId)
                .param("title", title)
                .param("logoUrl", logoUrl)
                .param("status", PdfExportStatus.QUEUED.name())
                .update();
        return jdbcClient.sql("select * from pdf_exports where account_id = :accountId order by id desc limit 1")
                .param("accountId", accountId)
                .query(this::map)
                .single();
    }

    public void markReady(long id, String filePath) {
        jdbcClient.sql("update pdf_exports set status = :status, file_path = :filePath where id = :id")
                .param("status", PdfExportStatus.READY.name())
                .param("filePath", filePath)
                .param("id", id)
                .update();
    }

    public void markFailed(long id) {
        jdbcClient.sql("update pdf_exports set status = :status where id = :id")
                .param("status", PdfExportStatus.FAILED.name())
                .param("id", id)
                .update();
    }

    public List<PdfExportJob> recent(long accountId) {
        return jdbcClient.sql("select * from pdf_exports where account_id = :accountId order by created_at desc")
                .param("accountId", accountId)
                .query(this::map)
                .list();
    }

    private PdfExportJob map(ResultSet rs, int rowNum) throws SQLException {
        return new PdfExportJob(
                rs.getLong("id"),
                rs.getLong("account_id"),
                rs.getString("title"),
                rs.getString("logo_url"),
                PdfExportStatus.valueOf(rs.getString("status")),
                rs.getString("file_path"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }
}

