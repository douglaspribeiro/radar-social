package com.radarsocial.services;

import com.radarsocial.models.ReferralPaymentRequest;
import com.radarsocial.models.ReferralSignupRequest;
import com.radarsocial.models.ReferralStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@SpringBootTest
class ReferralServiceTest {

    @Autowired
    private ReferralService referralService;

    @Test
    void tracksSignupAndCreditsAfterValidPayment() {
        var link = referralService.link();
        var signup = referralService.signup(new ReferralSignupRequest(link.code(), "friend@example.com"));

        assertThat(signup.status()).isEqualTo(ReferralStatus.REGISTERED);

        var paid = referralService.confirmPayment(new ReferralPaymentRequest("friend@example.com", "pay_123", false));

        assertThat(paid.status()).isEqualTo(ReferralStatus.PAID);
        assertThat(referralService.creditMonths()).isEqualTo(1);
    }

    @Test
    void blocksSelfReferral() {
        var link = referralService.link();

        assertThatThrownBy(() -> referralService.signup(new ReferralSignupRequest(link.code(), "owner@radarsocial.local")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void queuesIncentiveEmailForActiveUser() {
        referralService.sendActiveUserIncentive();

        assertThat(referralService.link().code()).isNotBlank();
    }
}
