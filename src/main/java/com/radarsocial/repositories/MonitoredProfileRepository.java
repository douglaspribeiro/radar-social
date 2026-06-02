package com.radarsocial.repositories;

import com.radarsocial.models.MonitoredProfile;
import com.radarsocial.models.SocialNetwork;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class MonitoredProfileRepository {

    private final JdbcClient jdbcClient;

    public MonitoredProfileRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public MonitoredProfile save(String displayName, String handle, SocialNetwork network) {
        String normalizedHandle = normalizeHandle(handle);
        jdbcClient.sql("""
                        insert into monitored_profiles (display_name, handle, network)
                        values (:displayName, :handle, :network)
                        """)
                .param("displayName", displayName)
                .param("handle", normalizedHandle)
                .param("network", network.name())
                .update();

        return findByHandleAndNetwork(normalizedHandle, network)
                .orElseThrow(() -> new IllegalStateException("Saved profile was not found"));
    }

    public Optional<MonitoredProfile> findByHandleAndNetwork(String handle, SocialNetwork network) {
        return jdbcClient.sql("""
                        select * from monitored_profiles
                        where handle = :handle and network = :network
                        """)
                .param("handle", normalizeHandle(handle))
                .param("network", network.name())
                .query(this::map)
                .optional();
    }

    public Optional<MonitoredProfile> findById(long id) {
        return jdbcClient.sql("select * from monitored_profiles where id = :id")
                .param("id", id)
                .query(this::map)
                .optional();
    }

    public List<MonitoredProfile> findAllActive() {
        return jdbcClient.sql("""
                        select * from monitored_profiles
                        where active = true
                        order by created_at desc
                        """)
                .query(this::map)
                .list();
    }

    public int countActiveProfiles() {
        return jdbcClient.sql("select count(*) from monitored_profiles where active = true")
                .query(Integer.class)
                .single();
    }

    private MonitoredProfile map(ResultSet rs, int rowNum) throws SQLException {
        return new MonitoredProfile(
                rs.getLong("id"),
                rs.getString("display_name"),
                rs.getString("handle"),
                SocialNetwork.valueOf(rs.getString("network")),
                rs.getBoolean("active"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }

    private String normalizeHandle(String handle) {
        return handle.trim().replaceFirst("^@", "").toLowerCase();
    }
}
