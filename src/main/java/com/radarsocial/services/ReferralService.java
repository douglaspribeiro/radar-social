package com.radarsocial.services;

import com.radarsocial.models.ReferralLink;
import com.radarsocial.models.ReferralPaymentRequest;
import com.radarsocial.models.ReferralRecord;
import com.radarsocial.models.ReferralSignupRequest;
import com.radarsocial.models.ReferralStatus;
import com.radarsocial.repositories.ReferralRepository;
import com.radarsocial.repositories.ReportPreferenceRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.radarsocial.services.QuotaService.DEFAULT_ACCOUNT_ID;

@Service
public class ReferralService {

    private final ReferralRepository referralRepository;
    private final ReportPreferenceRepository preferenceRepository;
    private final EmailProvider emailProvider;

    public ReferralService(
            ReferralRepository referralRepository,
            ReportPreferenceRepository preferenceRepository,
            EmailProvider emailProvider
    ) {
        this.referralRepository = referralRepository;
        this.preferenceRepository = preferenceRepository;
        this.emailProvider = emailProvider;
    }

    public ReferralLink link() {
        return referralRepository.linkFor(DEFAULT_ACCOUNT_ID);
    }

    public List<ReferralRecord> records() {
        return referralRepository.recordsFor(DEFAULT_ACCOUNT_ID);
    }

    public int creditMonths() {
        return referralRepository.creditsFor(DEFAULT_ACCOUNT_ID).stream()
                .filter(credit -> !credit.redeemed())
                .mapToInt(credit -> credit.months())
                .sum();
    }

    @Transactional
    public ReferralRecord signup(ReferralSignupRequest request) {
        ReferralLink link = referralRepository.findLink(request.referralCode())
                .orElseThrow(() -> new IllegalArgumentException("Invalid referral code"));

        String ownerEmail = preferenceRepository.findOrDefault(link.accountId()).email();
        if (ownerEmail.equalsIgnoreCase(request.referredEmail())) {
            ReferralRecord rejected = referralRepository.createSignup(link.accountId(), link.code(), request.referredEmail());
            referralRepository.reject(rejected.id());
            throw new IllegalArgumentException("Self referral is not allowed");
        }

        return referralRepository.createSignup(link.accountId(), link.code(), request.referredEmail());
    }

    @Transactional
    public ReferralRecord confirmPayment(ReferralPaymentRequest request) {
        ReferralRecord record = referralRepository.findByEmail(request.referredEmail())
                .orElseThrow(() -> new IllegalArgumentException("Referral not found"));
        if (request.refunded() || request.paymentId().isBlank()) {
            referralRepository.reject(record.id());
            throw new IllegalArgumentException("Payment is invalid");
        }
        if (record.createdAt().isBefore(java.time.OffsetDateTime.now().minusDays(30))) {
            referralRepository.reject(record.id());
            throw new IllegalArgumentException("Referral attribution window expired");
        }
        if (record.status() == ReferralStatus.PAID) {
            return record;
        }
        ReferralRecord paid = referralRepository.markPaid(record.id(), request.paymentId());
        referralRepository.grantCredit(paid.referrerAccountId(), paid.id(), 1);
        return paid;
    }

    @Scheduled(cron = "${radarsocial.referrals.incentive-cron:0 30 9 * * *}")
    public void sendActiveUserIncentive() {
        var preference = preferenceRepository.findOrDefault(DEFAULT_ACCOUNT_ID);
        emailProvider.send(new EmailMessage(
                preference.email(),
                "Indique o RadarSocial e ganhe creditos",
                "<p>Compartilhe seu link de indicacao e ganhe desconto quando o indicado virar pagante.</p>"
        ));
        referralRepository.recordIncentiveEmail(DEFAULT_ACCOUNT_ID, preference.email());
    }
}
