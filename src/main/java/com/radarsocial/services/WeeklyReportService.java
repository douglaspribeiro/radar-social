package com.radarsocial.services;

import com.radarsocial.models.ReportPreference;
import com.radarsocial.models.WeeklyReport;
import com.radarsocial.repositories.EmailDeliveryRepository;
import com.radarsocial.repositories.PublicationAlertRepository;
import com.radarsocial.repositories.ReportPreferenceRepository;
import com.radarsocial.repositories.SocialPublicationRepository;
import com.radarsocial.repositories.WeeklyReportRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

import static com.radarsocial.services.QuotaService.DEFAULT_ACCOUNT_ID;

@Service
public class WeeklyReportService {

    private final ReportPreferenceRepository preferenceRepository;
    private final SocialPublicationRepository publicationRepository;
    private final PublicationAlertRepository alertRepository;
    private final WeeklyReportRepository weeklyReportRepository;
    private final EmailDeliveryRepository emailDeliveryRepository;
    private final WeeklyReportTemplate template;
    private final EmailProvider emailProvider;

    public WeeklyReportService(
            ReportPreferenceRepository preferenceRepository,
            SocialPublicationRepository publicationRepository,
            PublicationAlertRepository alertRepository,
            WeeklyReportRepository weeklyReportRepository,
            EmailDeliveryRepository emailDeliveryRepository,
            WeeklyReportTemplate template,
            EmailProvider emailProvider
    ) {
        this.preferenceRepository = preferenceRepository;
        this.publicationRepository = publicationRepository;
        this.alertRepository = alertRepository;
        this.weeklyReportRepository = weeklyReportRepository;
        this.emailDeliveryRepository = emailDeliveryRepository;
        this.template = template;
        this.emailProvider = emailProvider;
    }

    @Scheduled(cron = "${radarsocial.reports.weekly-cron:0 0 * * * *}")
    public void runScheduledDigest() {
        ReportPreference preference = preferenceRepository.findOrDefault(DEFAULT_ACCOUNT_ID);
        if (preference.subscribed() && shouldSendNow(preference)) {
            generateAndSend(DEFAULT_ACCOUNT_ID);
        }
    }

    @Transactional
    public WeeklyReport generateAndSend(long accountId) {
        ReportPreference preference = preferenceRepository.findOrDefault(accountId);
        if (!preference.subscribed()) {
            throw new IllegalStateException("Report preference is unsubscribed");
        }

        var publications = publicationRepository.findRecent(50);
        var alerts = alertRepository.findRecent(50);
        int alertedPublications = (int) alerts.stream()
                .mapToLong(com.radarsocial.models.PublicationAlert::publicationId)
                .distinct()
                .count();
        OffsetDateTime periodEnd = OffsetDateTime.now();
        OffsetDateTime periodStart = periodEnd.minusDays(7);
        String subject = "RadarSocial: resumo executivo semanal";
        String html = template.render(preference, publications, alertedPublications);

        WeeklyReport report = weeklyReportRepository.save(new WeeklyReport(
                0,
                accountId,
                periodStart,
                periodEnd,
                subject,
                html,
                publications.size(),
                alertedPublications
        ));

        EmailSendResult result = emailProvider.send(new EmailMessage(preference.email(), subject, html));
        emailDeliveryRepository.save(report.id(), result.provider(), preference.email(), result.status(), result.providerMessageId());
        return report;
    }

    public ReportPreference preference(long accountId) {
        return preferenceRepository.findOrDefault(accountId);
    }

    public ReportPreference savePreference(ReportPreference preference) {
        return preferenceRepository.save(preference);
    }

    public void unsubscribe(String token) {
        preferenceRepository.unsubscribe(token);
    }

    private boolean shouldSendNow(ReportPreference preference) {
        var now = java.time.ZonedDateTime.now(java.time.ZoneId.of(preference.timezone()));
        return now.getDayOfWeek() == preference.sendDay()
                && now.toLocalTime().getHour() == preference.sendTime().getHour();
    }
}
