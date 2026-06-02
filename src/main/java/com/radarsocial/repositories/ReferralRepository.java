package com.radarsocial.repositories;

import com.radarsocial.models.ReferralCredit;
import com.radarsocial.models.ReferralLink;
import com.radarsocial.models.ReferralRecord;
import com.radarsocial.models.ReferralStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ReferralRepository {

    private final JdbcClient jdbcClient;

    public ReferralRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public ReferralLink linkFor(long accountId) {
        Optional<ReferralLink> existing = jdbcClient.sql("select * from referral_links where account_id = :accountId")
                .param("accountId", accountId)
                .query(this::mapLink)
                .optional();

        return existing.orElseGet(() -> {
            String code = "rs-" + accountId + "-" + Long.toString(System.nanoTime(), 36);
            jdbcClient.sql("insert into referral_links (account_id, code) values (:accountId, :code)")
                    .param("accountId", accountId)
                    .param("code", code)
                    .update();
            return linkFor(accountId);
        });
    }

    public Optional<ReferralLink> findLink(String code) {
        return jdbcClient.sql("select * from referral_links where code = :code")
                .param("code", code)
                .query(this::mapLink)
                .optional();
    }

    public ReferralRecord createSignup(long referrerAccountId, String code, String referredEmail) {
        jdbcClient.sql("""
                        insert into referrals (referrer_account_id, referral_code, referred_email, status)
                        values (:referrerAccountId, :code, :referredEmail, :status)
                        """)
                .param("referrerAccountId", referrerAccountId)
                .param("code", code)
                .param("referredEmail", referredEmail.toLowerCase())
                .param("status", ReferralStatus.REGISTERED.name())
                .update();
        return findByEmail(referredEmail).orElseThrow();
    }

    public Optional<ReferralRecord> findByEmail(String referredEmail) {
        return jdbcClient.sql("select * from referrals where referred_email = :email order by id desc limit 1")
                .param("email", referredEmail.toLowerCase())
                .query(this::mapRecord)
                .optional();
    }

    public ReferralRecord markPaid(long referralId, String paymentId) {
        jdbcClient.sql("update referrals set status = :status, payment_id = :paymentId where id = :id")
                .param("status", ReferralStatus.PAID.name())
                .param("paymentId", paymentId)
                .param("id", referralId)
                .update();
        return jdbcClient.sql("select * from referrals where id = :id")
                .param("id", referralId)
                .query(this::mapRecord)
                .single();
    }

    public boolean isWithinAttributionWindow(long referralId, int days) {
        return jdbcClient.sql("""
                        select count(*) from referrals
                        where id = :referralId
                          and created_at >= dateadd('day', -:days, current_timestamp)
                        """)
                .param("referralId", referralId)
                .param("days", days)
                .query(Integer.class)
                .single() > 0;
    }

    public void recordIncentiveEmail(long accountId, String recipient) {
        boolean exists = jdbcClient.sql("""
                        select count(*) from referral_incentive_emails
                        where account_id = :accountId
                        """)
                .param("accountId", accountId)
                .query(Integer.class)
                .single() > 0;
        if (!exists) {
            jdbcClient.sql("""
                            insert into referral_incentive_emails (account_id, recipient, status)
                            values (:accountId, :recipient, 'queued')
                            """)
                    .param("accountId", accountId)
                    .param("recipient", recipient)
                    .update();
        }
    }

    public void reject(long referralId) {
        jdbcClient.sql("update referrals set status = :status where id = :id")
                .param("status", ReferralStatus.REJECTED.name())
                .param("id", referralId)
                .update();
    }

    public void grantCredit(long accountId, long referralId, int months) {
        boolean exists = jdbcClient.sql("select count(*) from referral_credits where referral_id = :referralId")
                .param("referralId", referralId)
                .query(Integer.class)
                .single() > 0;
        if (!exists) {
            jdbcClient.sql("""
                            insert into referral_credits (account_id, referral_id, months)
                            values (:accountId, :referralId, :months)
                            """)
                    .param("accountId", accountId)
                    .param("referralId", referralId)
                    .param("months", months)
                    .update();
        }
    }

    public List<ReferralRecord> recordsFor(long accountId) {
        return jdbcClient.sql("""
                        select * from referrals
                        where referrer_account_id = :accountId
                        order by created_at desc
                        """)
                .param("accountId", accountId)
                .query(this::mapRecord)
                .list();
    }

    public List<ReferralCredit> creditsFor(long accountId) {
        return jdbcClient.sql("""
                        select * from referral_credits
                        where account_id = :accountId
                        order by created_at desc
                        """)
                .param("accountId", accountId)
                .query(this::mapCredit)
                .list();
    }

    private ReferralLink mapLink(ResultSet rs, int rowNum) throws SQLException {
        String code = rs.getString("code");
        return new ReferralLink(rs.getLong("account_id"), code, "/r/" + code);
    }

    private ReferralRecord mapRecord(ResultSet rs, int rowNum) throws SQLException {
        return new ReferralRecord(
                rs.getLong("id"),
                rs.getLong("referrer_account_id"),
                rs.getString("referral_code"),
                rs.getString("referred_email"),
                ReferralStatus.valueOf(rs.getString("status")),
                rs.getString("payment_id"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }

    private ReferralCredit mapCredit(ResultSet rs, int rowNum) throws SQLException {
        return new ReferralCredit(
                rs.getLong("id"),
                rs.getLong("account_id"),
                rs.getLong("referral_id"),
                rs.getInt("months"),
                rs.getBoolean("redeemed"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }
}
