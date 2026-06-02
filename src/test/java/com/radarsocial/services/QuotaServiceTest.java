package com.radarsocial.services;

import com.radarsocial.models.MonitoredProfileRequest;
import com.radarsocial.models.SocialNetwork;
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
class QuotaServiceTest {

    @Autowired
    private PublicationMonitoringService monitoringService;

    @Autowired
    private QuotaService quotaService;

    @Test
    void blocksProfileCreationAfterFreemiumLimit() {
        monitoringService.connectProfile(new MonitoredProfileRequest("Marca A", "marca-a", SocialNetwork.INSTAGRAM));
        monitoringService.connectProfile(new MonitoredProfileRequest("Marca B", "marca-b", SocialNetwork.INSTAGRAM));

        var quota = quotaService.profileQuota();

        assertThat(quota.limit()).isEqualTo(2);
        assertThat(quota.limitReached()).isTrue();
        assertThat(quota.checkoutUrl()).contains("plan=pro");
        assertThatThrownBy(() -> monitoringService.connectProfile(new MonitoredProfileRequest(
                "Marca C",
                "marca-c",
                SocialNetwork.INSTAGRAM
        ))).isInstanceOf(QuotaExceededException.class);
    }
}
