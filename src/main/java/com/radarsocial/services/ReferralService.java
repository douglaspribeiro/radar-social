package com.radarsocial.services;

import com.radarsocial.models.ReferralLink;
import com.radarsocial.models.ReferralPaymentRequest;
import com.radarsocial.models.ReferralRecord;
import com.radarsocial.models.ReferralSignupRequest;
import com.radarsocial.models.ReferralStatus;
import com.radarsocial.repositories.ReferralRepository;
import com.radarsocial.repositories.ReportPreferenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.radarsocial.services.QuotaService.DEFAULT_ACCOUNT_ID;

@Service
public class ReferralService {

    private final ReferralRepository referralRepository;
    private final ReportPreferenceRepository preferenceRepository;

    public ReferralService(ReferralRepository referralRepository, ReportPreferenceRepository preferenceRepository) {
        this.referralRepository = referralRepository;
        this.preferenceRepository = preferenceRepository;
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
        if (record.status() == ReferralStatus.PAID) {
            return record;
        }
        ReferralRecord paid = referralRepository.markPaid(record.id(), request.paymentId());
        referralRepository.grantCredit(paid.referrerAccountId(), paid.id(), 1);
        return paid;
    }
}

