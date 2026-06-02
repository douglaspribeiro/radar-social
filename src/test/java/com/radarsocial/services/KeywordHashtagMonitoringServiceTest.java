package com.radarsocial.services;

import com.radarsocial.models.MonitoredTermRequest;
import com.radarsocial.models.SocialNetwork;
import com.radarsocial.models.TermSignalRequest;
import com.radarsocial.models.TermType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@SpringBootTest
class KeywordHashtagMonitoringServiceTest {

    @Autowired
    private KeywordHashtagMonitoringService service;

    @Test
    void createsTermsAndEnforcesFreemiumQuota() {
        service.createTerm(new MonitoredTermRequest("skincare", TermType.KEYWORD, 3));
        service.createTerm(new MonitoredTermRequest("#blackfriday", TermType.HASHTAG, 3));
        service.createTerm(new MonitoredTermRequest("cupom", TermType.KEYWORD, 3));

        var quota = service.termQuota();

        assertThat(quota.limit()).isEqualTo(3);
        assertThat(quota.limitReached()).isTrue();
        assertThatThrownBy(() -> service.createTerm(new MonitoredTermRequest("lancamento", TermType.KEYWORD, 3)))
                .isInstanceOf(QuotaExceededException.class);
    }

    @Test
    void ingestsPublicSignalsBuildsFeedAndCreatesSpikeAlert() {
        service.createTerm(new MonitoredTermRequest("skincare", TermType.KEYWORD, 2));
        service.createTerm(new MonitoredTermRequest("#blackfriday", TermType.HASHTAG, 2));

        var first = service.ingestSignal(new TermSignalRequest(
                "post-1",
                "creator-a",
                SocialNetwork.INSTAGRAM,
                "Rotina skincare com desconto #blackfriday",
                "https://example.com/1",
                OffsetDateTime.now().minusHours(1)
        ));
        var second = service.ingestSignal(new TermSignalRequest(
                "post-2",
                "creator-b",
                SocialNetwork.TIKTOK,
                "Nova trend de skincare no Brasil",
                "https://example.com/2",
                OffsetDateTime.now()
        ));

        assertThat(first.matchedTerms()).isEqualTo(2);
        assertThat(second.alerts()).hasSize(1);
        assertThat(service.feed())
                .anyMatch(item -> item.term().equals("skincare")
                        && item.volume() == 2
                        && item.topOrigin() != null);
        assertThat(service.recentAlerts())
                .anyMatch(alert -> alert.title().contains("skincare")
                        && alert.message().contains("2 mencoes"));
    }

    @Test
    void ignoresDuplicateExternalSignalForSameTerm() {
        service.createTerm(new MonitoredTermRequest("cupom", TermType.KEYWORD, 2));
        TermSignalRequest request = new TermSignalRequest(
                "post-dup",
                "creator-a",
                SocialNetwork.INSTAGRAM,
                "cupom exclusivo",
                null,
                null
        );

        assertThat(service.ingestSignal(request).matchedTerms()).isEqualTo(1);
        assertThat(service.ingestSignal(request).matchedTerms()).isZero();
    }
}
