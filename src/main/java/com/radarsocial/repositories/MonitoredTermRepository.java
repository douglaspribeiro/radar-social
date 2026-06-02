package com.radarsocial.repositories;

import com.radarsocial.models.MonitoredTerm;
import com.radarsocial.models.SocialNetwork;
import com.radarsocial.models.TermSignal;
import com.radarsocial.models.TermSignalFeedItem;
import com.radarsocial.models.TermSpikeAlert;
import com.radarsocial.models.TermType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class MonitoredTermRepository {

    private final JdbcClient jdbcClient;

    public MonitoredTermRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public MonitoredTerm save(MonitoredTerm term) {
        jdbcClient.sql("""
                        insert into monitored_terms (
                            account_id, term, normalized_term, term_type, active, spike_threshold
                        )
                        values (
                            :accountId, :term, :normalizedTerm, :termType, :active, :spikeThreshold
                        )
                        """)
                .param("accountId", term.accountId())
                .param("term", term.term())
                .param("normalizedTerm", term.normalizedTerm())
                .param("termType", term.termType().name())
                .param("active", term.active())
                .param("spikeThreshold", term.spikeThreshold())
                .update();

        return findByNormalized(term.accountId(), term.normalizedTerm(), term.termType())
                .orElseThrow(() -> new IllegalStateException("Saved monitored term was not found"));
    }

    public Optional<MonitoredTerm> findByNormalized(long accountId, String normalizedTerm, TermType type) {
        return jdbcClient.sql("""
                        select * from monitored_terms
                        where account_id = :accountId
                          and normalized_term = :normalizedTerm
                          and term_type = :termType
                        """)
                .param("accountId", accountId)
                .param("normalizedTerm", normalizedTerm)
                .param("termType", type.name())
                .query(this::mapTerm)
                .optional();
    }

    public List<MonitoredTerm> findActive(long accountId) {
        return jdbcClient.sql("""
                        select * from monitored_terms
                        where account_id = :accountId and active = true
                        order by created_at desc
                        """)
                .param("accountId", accountId)
                .query(this::mapTerm)
                .list();
    }

    public int countActive(long accountId) {
        return jdbcClient.sql("""
                        select count(*) from monitored_terms
                        where account_id = :accountId and active = true
                        """)
                .param("accountId", accountId)
                .query(Integer.class)
                .single();
    }

    public TermSignal saveSignal(MonitoredTerm term, String externalId, String originHandle, SocialNetwork network,
                                 String text, String sourceUrl, OffsetDateTime publishedAt) {
        jdbcClient.sql("""
                        insert into term_signals (
                            term_id, external_id, origin_handle, network, text, source_url, published_at
                        )
                        values (
                            :termId, :externalId, :originHandle, :network, :text, :sourceUrl, :publishedAt
                        )
                        """)
                .param("termId", term.id())
                .param("externalId", externalId)
                .param("originHandle", originHandle)
                .param("network", network.name())
                .param("text", text)
                .param("sourceUrl", sourceUrl)
                .param("publishedAt", publishedAt)
                .update();

        return jdbcClient.sql("""
                        select * from term_signals
                        where term_id = :termId and external_id = :externalId
                        """)
                .param("termId", term.id())
                .param("externalId", externalId)
                .query(this::mapSignal)
                .single();
    }

    public Optional<TermSignal> findSignal(long termId, String externalId) {
        return jdbcClient.sql("""
                        select * from term_signals
                        where term_id = :termId and external_id = :externalId
                        """)
                .param("termId", termId)
                .param("externalId", externalId)
                .query(this::mapSignal)
                .optional();
    }

    public int countSignalsSince(long termId, OffsetDateTime since) {
        return jdbcClient.sql("""
                        select count(*) from term_signals
                        where term_id = :termId and published_at >= :since
                        """)
                .param("termId", termId)
                .param("since", since)
                .query(Integer.class)
                .single();
    }

    public boolean hasSpikeAlertSince(long termId, OffsetDateTime since) {
        return jdbcClient.sql("""
                        select count(*) from term_spike_alerts
                        where term_id = :termId and created_at >= :since
                        """)
                .param("termId", termId)
                .param("since", since)
                .query(Integer.class)
                .single() > 0;
    }

    public TermSpikeAlert saveSpikeAlert(MonitoredTerm term, int volume, OffsetDateTime periodStart,
                                         OffsetDateTime periodEnd, String title, String message, boolean emailed) {
        jdbcClient.sql("""
                        insert into term_spike_alerts (
                            term_id, volume, period_start, period_end, title, message, emailed
                        )
                        values (
                            :termId, :volume, :periodStart, :periodEnd, :title, :message, :emailed
                        )
                        """)
                .param("termId", term.id())
                .param("volume", volume)
                .param("periodStart", periodStart)
                .param("periodEnd", periodEnd)
                .param("title", title)
                .param("message", message)
                .param("emailed", emailed)
                .update();

        return jdbcClient.sql("""
                        select * from term_spike_alerts
                        where term_id = :termId
                        order by id desc
                        limit 1
                        """)
                .param("termId", term.id())
                .query(this::mapSpikeAlert)
                .single();
    }

    public List<TermSpikeAlert> recentSpikeAlerts(int limit) {
        return jdbcClient.sql("""
                        select * from term_spike_alerts
                        order by created_at desc
                        limit :limit
                        """)
                .param("limit", limit)
                .query(this::mapSpikeAlert)
                .list();
    }

    public List<TermSignalFeedItem> feed(long accountId, OffsetDateTime since, int limit) {
        return jdbcClient.sql("""
                        select mt.term,
                               mt.term_type,
                               count(ts.id) as volume,
                               min(ts.published_at) as period_start,
                               max(ts.published_at) as period_end,
                               (
                                   select ts2.origin_handle
                                   from term_signals ts2
                                   where ts2.term_id = mt.id
                                     and ts2.published_at >= :since
                                   group by ts2.origin_handle
                                   order by count(*) desc, ts2.origin_handle
                                   limit 1
                               ) as top_origin
                        from monitored_terms mt
                        join term_signals ts on ts.term_id = mt.id
                        where mt.account_id = :accountId
                          and ts.published_at >= :since
                        group by mt.id, mt.term, mt.term_type
                        order by volume desc, period_end desc
                        limit :limit
                        """)
                .param("accountId", accountId)
                .param("since", since)
                .param("limit", limit)
                .query(this::mapFeedItem)
                .list();
    }

    private MonitoredTerm mapTerm(ResultSet rs, int rowNum) throws SQLException {
        return new MonitoredTerm(
                rs.getLong("id"),
                rs.getLong("account_id"),
                rs.getString("term"),
                rs.getString("normalized_term"),
                TermType.valueOf(rs.getString("term_type")),
                rs.getBoolean("active"),
                rs.getInt("spike_threshold"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }

    private TermSignal mapSignal(ResultSet rs, int rowNum) throws SQLException {
        return new TermSignal(
                rs.getLong("id"),
                rs.getLong("term_id"),
                rs.getString("external_id"),
                rs.getString("origin_handle"),
                SocialNetwork.valueOf(rs.getString("network")),
                rs.getString("text"),
                rs.getString("source_url"),
                rs.getObject("published_at", OffsetDateTime.class),
                rs.getObject("captured_at", OffsetDateTime.class)
        );
    }

    private TermSpikeAlert mapSpikeAlert(ResultSet rs, int rowNum) throws SQLException {
        return new TermSpikeAlert(
                rs.getLong("id"),
                rs.getLong("term_id"),
                rs.getInt("volume"),
                rs.getObject("period_start", OffsetDateTime.class),
                rs.getObject("period_end", OffsetDateTime.class),
                rs.getString("title"),
                rs.getString("message"),
                rs.getBoolean("emailed"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }

    private TermSignalFeedItem mapFeedItem(ResultSet rs, int rowNum) throws SQLException {
        return new TermSignalFeedItem(
                rs.getString("term"),
                TermType.valueOf(rs.getString("term_type")),
                rs.getLong("volume"),
                rs.getString("top_origin"),
                rs.getObject("period_start", OffsetDateTime.class),
                rs.getObject("period_end", OffsetDateTime.class)
        );
    }
}
