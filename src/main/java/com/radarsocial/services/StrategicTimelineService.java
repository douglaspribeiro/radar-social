package com.radarsocial.services;

import com.radarsocial.models.StrategicComparisonItem;
import com.radarsocial.models.StrategicPeriodComparison;
import com.radarsocial.models.StrategicTimelineExport;
import com.radarsocial.models.StrategicTimelineItem;
import com.radarsocial.models.StrategicTimelineMonth;
import com.radarsocial.models.StrategicTimelineReport;
import com.radarsocial.models.StrategicTimelineSourceEvent;
import com.radarsocial.models.StrategySignalType;
import com.radarsocial.repositories.StrategicTimelineRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StrategicTimelineService {

    private final StrategicTimelineRepository repository;

    public StrategicTimelineService(StrategicTimelineRepository repository) {
        this.repository = repository;
    }

    public StrategicTimelineReport report(String profileHandle, String signalType, Integer periodDays,
                                          LocalDate firstStart, LocalDate firstEnd,
                                          LocalDate secondStart, LocalDate secondEnd) {
        int retentionDays = repository.retentionDays();
        int normalizedPeriod = normalizePeriod(periodDays, retentionDays);
        LocalDate periodEnd = LocalDate.now();
        LocalDate periodStart = periodEnd.minusDays(normalizedPeriod - 1L);
        List<StrategicTimelineItem> items = timelineItems(periodStart, periodEnd, profileHandle, signalType);
        List<StrategicTimelineMonth> months = months(items);
        return new StrategicTimelineReport(
                clean(profileHandle),
                clean(signalType),
                normalizedPeriod,
                retentionDays,
                periodStart,
                periodEnd,
                months,
                highlights(items, months),
                comparison(profileHandle, signalType, firstStart, firstEnd, secondStart, secondEnd, normalizedPeriod, retentionDays)
        );
    }

    public StrategicTimelineExport export(String profileHandle, String signalType, Integer periodDays) {
        StrategicTimelineReport report = report(profileHandle, signalType, periodDays, null, null, null, null);
        String title = "Evolucao estrategica" + (report.profileHandle().isBlank() ? "" : " de @" + report.profileHandle());
        String html = renderHtml(report, title);
        return repository.saveExport(
                report.profileHandle(),
                report.signalType(),
                startOfDay(report.periodStart()),
                endOfDay(report.periodEnd()),
                title,
                html
        );
    }

    public List<StrategicTimelineExport> recentExports() {
        return repository.recentExports(10);
    }

    public StrategicTimelineExport exportById(long id) {
        return repository.findExport(id)
                .orElseThrow(() -> new IllegalArgumentException("Export not found"));
    }

    private List<StrategicTimelineItem> timelineItems(LocalDate start, LocalDate end, String profileHandle, String signalType) {
        OffsetDateTime since = startOfDay(start);
        OffsetDateTime until = endOfDay(end);
        StrategySignalType selectedType = parseType(signalType);
        return repository.collectedEvents(since, until, profileHandle).stream()
                .map(this::toItem)
                .filter(item -> selectedType == null || item.signalType() == selectedType)
                .sorted(Comparator.comparing(StrategicTimelineItem::occurredAt).reversed())
                .toList();
    }

    private StrategicTimelineItem toItem(StrategicTimelineSourceEvent event) {
        StrategySignalType type = classify(event);
        String title = title(type, event);
        String description = abbreviate(event.text(), 220);
        return new StrategicTimelineItem(
                event.profileHandle(),
                type,
                title,
                description,
                event.sourceType(),
                event.sourceId(),
                event.occurredAt(),
                significant(type, event.text())
        );
    }

    private StrategySignalType classify(StrategicTimelineSourceEvent event) {
        if ("PROFILE_DIFF".equals(event.sourceType())) {
            return switch (event.primaryType()) {
                case "BIO" -> StrategySignalType.POSITIONING;
                case "ENGAGEMENT" -> StrategySignalType.ENGAGEMENT;
                case "POST_COUNT" -> StrategySignalType.CADENCE;
                default -> StrategySignalType.PROFILE_CHANGE;
            };
        }
        String text = (event.text() == null ? "" : event.text()).toLowerCase(Locale.ROOT);
        if (containsAny(text, "lancamento", "lançamento", "launch", "novo produto", "beta", "pre-venda")) {
            return StrategySignalType.LAUNCH;
        }
        if (containsAny(text, "crise", "reclamacao", "reclamação", "instabilidade", "cancelamento", "problema")) {
            return StrategySignalType.CRISIS;
        }
        if (containsAny(text, "parceria", "collab", "creator", "influencer", "embaixador") || text.contains("@")) {
            return StrategySignalType.PARTNERSHIP;
        }
        if (containsAny(text, "campanha", "cupom", "desconto", "oferta", "black friday", "promo")) {
            return StrategySignalType.CAMPAIGN;
        }
        if (containsAny(text, "posicionamento", "manifesto", "reposicionamento", "categoria", "narrativa")) {
            return StrategySignalType.POSITIONING;
        }
        return StrategySignalType.OTHER;
    }

    private List<StrategicTimelineMonth> months(List<StrategicTimelineItem> items) {
        Map<String, List<StrategicTimelineItem>> grouped = items.stream()
                .collect(Collectors.groupingBy(item -> monthKey(item.occurredAt()), LinkedHashMap::new, Collectors.toList()));
        double average = grouped.values().stream().mapToInt(List::size).average().orElse(0);
        int peakThreshold = Math.max(3, (int) Math.ceil(average * 1.5));
        List<StrategicTimelineMonth> months = new ArrayList<>();
        grouped.forEach((month, monthItems) -> months.add(new StrategicTimelineMonth(
                month,
                monthItems.size(),
                monthItems.size() >= peakThreshold,
                monthItems
        )));
        return months;
    }

    private List<StrategicTimelineItem> highlights(List<StrategicTimelineItem> items, List<StrategicTimelineMonth> months) {
        List<String> peakMonths = months.stream()
                .filter(StrategicTimelineMonth::activityPeak)
                .map(StrategicTimelineMonth::month)
                .toList();
        return items.stream()
                .filter(item -> item.significant() || peakMonths.contains(monthKey(item.occurredAt())))
                .limit(12)
                .toList();
    }

    private StrategicPeriodComparison comparison(String profileHandle, String signalType,
                                                 LocalDate firstStart, LocalDate firstEnd,
                                                 LocalDate secondStart, LocalDate secondEnd,
                                                 int normalizedPeriod, int retentionDays) {
        LocalDate today = LocalDate.now();
        if (firstStart == null || firstEnd == null || secondStart == null || secondEnd == null) {
            firstEnd = today;
            firstStart = today.minusDays(normalizedPeriod - 1L);
            secondEnd = firstStart.minusDays(1);
            secondStart = secondEnd.minusDays(normalizedPeriod - 1L);
        }
        LocalDate retentionStart = today.minusDays(retentionDays - 1L);
        firstStart = firstStart.isBefore(retentionStart) ? retentionStart : firstStart;
        secondStart = secondStart.isBefore(retentionStart) ? retentionStart : secondStart;
        List<StrategicTimelineItem> first = timelineItems(firstStart, firstEnd, profileHandle, signalType);
        List<StrategicTimelineItem> second = timelineItems(secondStart, secondEnd, profileHandle, signalType);
        Map<StrategySignalType, Integer> firstCounts = counts(first);
        Map<StrategySignalType, Integer> secondCounts = counts(second);
        List<StrategicComparisonItem> comparisonItems = new ArrayList<>();
        for (StrategySignalType type : StrategySignalType.values()) {
            int firstCount = firstCounts.getOrDefault(type, 0);
            int secondCount = secondCounts.getOrDefault(type, 0);
            if (firstCount > 0 || secondCount > 0) {
                comparisonItems.add(new StrategicComparisonItem(type, firstCount, secondCount, firstCount - secondCount));
            }
        }
        return new StrategicPeriodComparison(firstStart, firstEnd, secondStart, secondEnd, first.size(), second.size(), comparisonItems);
    }

    private Map<StrategySignalType, Integer> counts(List<StrategicTimelineItem> items) {
        Map<StrategySignalType, Integer> counts = new EnumMap<>(StrategySignalType.class);
        for (StrategicTimelineItem item : items) {
            counts.merge(item.signalType(), 1, Integer::sum);
        }
        return counts;
    }

    private String renderHtml(StrategicTimelineReport report, String title) {
        StringBuilder html = new StringBuilder("""
                <!doctype html><html><head><meta charset="UTF-8"><title>%s</title></head><body>
                """.formatted(escape(title)));
        html.append("<h1>").append(escape(title)).append("</h1>");
        html.append("<p>Periodo: ").append(report.periodStart()).append(" a ").append(report.periodEnd()).append("</p>");
        for (StrategicTimelineMonth month : report.months()) {
            html.append("<h2>").append(escape(month.month())).append(" - ").append(month.totalEvents()).append(" eventos</h2><ul>");
            for (StrategicTimelineItem item : month.items()) {
                html.append("<li><strong>").append(escape(item.signalType().name())).append("</strong> ")
                        .append(escape(item.title())).append(" - ").append(escape(item.description())).append("</li>");
            }
            html.append("</ul>");
        }
        html.append("</body></html>");
        return html.toString();
    }

    private boolean significant(StrategySignalType type, String text) {
        String normalized = text == null ? "" : text.toLowerCase(Locale.ROOT);
        return type == StrategySignalType.LAUNCH
                || type == StrategySignalType.CRISIS
                || containsAny(normalized, "recorde", "viral", "maior", "urgente", "exclusivo");
    }

    private String title(StrategySignalType type, StrategicTimelineSourceEvent event) {
        return switch (type) {
            case LAUNCH -> "Lancamento ou novo produto";
            case CRISIS -> "Sinal de crise ou friccao";
            case CAMPAIGN -> "Campanha ou promocao";
            case PARTNERSHIP -> "Parceria ou creator associado";
            case POSITIONING -> "Mudanca de posicionamento";
            case ENGAGEMENT -> "Mudanca de engajamento";
            case CADENCE -> "Mudanca de cadencia";
            case PROFILE_CHANGE -> "Alteracao de perfil";
            case OTHER -> "Sinal estrategico";
        } + " em @" + event.profileHandle();
    }

    private StrategySignalType parseType(String signalType) {
        if (signalType == null || signalType.isBlank()) {
            return null;
        }
        try {
            return StrategySignalType.valueOf(signalType.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private int normalizePeriod(Integer periodDays, int retentionDays) {
        int requested = periodDays == null ? Math.min(180, retentionDays) : periodDays;
        return Math.max(7, Math.min(retentionDays, requested));
    }

    private String monthKey(OffsetDateTime occurredAt) {
        return occurredAt.getMonth().getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("pt-BR"))
                + "/" + occurredAt.getYear();
    }

    private boolean containsAny(String text, String... terms) {
        for (String term : terms) {
            if (text.contains(term)) {
                return true;
            }
        }
        return false;
    }

    private String abbreviate(String text, int limit) {
        if (text == null) {
            return "";
        }
        String compact = text.replaceAll("\\s+", " ").trim();
        return compact.length() <= limit ? compact : compact.substring(0, limit - 1) + "...";
    }

    private String clean(String value) {
        return value == null ? "" : value.trim().replaceFirst("^@", "");
    }

    private String escape(String value) {
        return value == null ? "" : value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private OffsetDateTime startOfDay(LocalDate date) {
        return date.atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime();
    }

    private OffsetDateTime endOfDay(LocalDate date) {
        return date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).minusNanos(1).toOffsetDateTime();
    }
}
