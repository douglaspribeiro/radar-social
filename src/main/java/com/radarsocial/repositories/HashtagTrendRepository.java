package com.radarsocial.repositories;

import com.radarsocial.models.HashtagObservation;
import com.radarsocial.models.SocialNetwork;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@Repository
public class HashtagTrendRepository {

    private final JdbcClient jdbcClient;

    public HashtagTrendRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public void saveObservation(long profileId, long publicationId, SocialNetwork network, String hashtag,
                                LocalDate observedDate, int occurrences) {
        jdbcClient.sql("""
                        insert into hashtag_observations (
                            profile_id, publication_id, network, hashtag, observed_date, occurrences
                        )
                        values (
                            :profileId, :publicationId, :network, :hashtag, :observedDate, :occurrences
                        )
                        """)
                .param("profileId", profileId)
                .param("publicationId", publicationId)
                .param("network", network.name())
                .param("hashtag", hashtag)
                .param("observedDate", observedDate)
                .param("occurrences", occurrences)
                .update();
    }

    public List<HashtagObservation> observationsSince(LocalDate since, SocialNetwork network) {
        return jdbcClient.sql("""
                        select * from hashtag_observations
                        where observed_date >= :since
                          and (:network is null or network = :network)
                        order by observed_date desc
                        """)
                .param("since", since)
                .param("network", network == null ? null : network.name())
                .query(this::map)
                .list();
    }

    public List<HashtagObservation> recent(int limit) {
        return jdbcClient.sql("""
                        select * from hashtag_observations
                        order by created_at desc
                        limit :limit
                        """)
                .param("limit", limit)
                .query(this::map)
                .list();
    }

    private HashtagObservation map(ResultSet rs, int rowNum) throws SQLException {
        return new HashtagObservation(
                rs.getLong("id"),
                rs.getLong("profile_id"),
                rs.getLong("publication_id"),
                SocialNetwork.valueOf(rs.getString("network")),
                rs.getString("hashtag"),
                rs.getObject("observed_date", LocalDate.class),
                rs.getInt("occurrences")
        );
    }
}
