package com.radarsocial.services;

import com.radarsocial.models.BusinessDirectionSignal;
import com.radarsocial.models.BusinessDirectionSummary;
import com.radarsocial.models.IntentTag;
import com.radarsocial.models.SocialPublication;
import com.radarsocial.repositories.BusinessDirectionRepository;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BusinessDirectionService {

    private final BusinessDirectionRepository repository;

    public BusinessDirectionService(BusinessDirectionRepository repository) {
        this.repository = repository;
    }

    public void evaluate(SocialPublication publication) {
        if (repository.findByPublication(publication.id()).isPresent()) {
            return;
        }
        repository.save(
                publication.id(),
                publication.profileId(),
                publication.intentTag(),
                narrative(publication),
                tone(publication.text()),
                focusArea(publication.text(), publication.intentTag()),
                weekStart(publication.publishedAt().toLocalDate())
        );
    }

    public BusinessDirectionSummary summary() {
        LocalDate currentWeek = weekStart(LocalDate.now());
        LocalDate previousWeek = currentWeek.minusWeeks(1);
        List<BusinessDirectionSignal> currentSignals = repository.forWeek(currentWeek);
        if (currentSignals.isEmpty()) {
            currentSignals = repository.recent(20);
        }
        String narrative = currentSignals.isEmpty()
                ? "Nenhum sinal estrategico capturado ainda."
                : "Narrativa dominante: " + dominant(currentSignals, BusinessDirectionSignal::intentTag)
                + " com foco em " + dominant(currentSignals, BusinessDirectionSignal::focusArea) + ".";
        String previousFocus = dominant(repository.forWeek(previousWeek), BusinessDirectionSignal::focusArea);
        String currentFocus = dominant(currentSignals, BusinessDirectionSignal::focusArea);
        String focusShift = previousFocus.equals("sem dados")
                ? "Sem semana anterior suficiente para comparar tom e foco."
                : "Mudanca de foco: " + previousFocus + " para " + currentFocus + ".";
        return new BusinessDirectionSummary(narrative, focusShift, currentSignals);
    }

    public List<BusinessDirectionSignal> recent() {
        return repository.recent(30);
    }

    private String narrative(SocialPublication publication) {
        return switch (publication.intentTag()) {
            case LAUNCH -> "Concorrente sinaliza lancamento ou nova linha de produto.";
            case PROMOTION -> "Concorrente pressiona mercado com oferta comercial.";
            case CAMPAIGN -> "Concorrente intensifica campanha ou mensagem de marca.";
            case HIRING -> "Concorrente sugere crescimento operacional por contratacao.";
            case CRISIS -> "Concorrente comunica risco reputacional ou problema operacional.";
            case REPOSITIONING -> "Concorrente indica mudanca de posicionamento.";
            case EXPANSION -> "Concorrente sinaliza expansao geografica ou de mercado.";
            case PARTNERSHIP -> "Concorrente revela parceria estrategica.";
            case GENERAL -> "Movimento geral monitorado sem direcao dominante.";
        };
    }

    private String tone(String text) {
        String normalized = normalize(text);
        if (containsAny(normalized, "desculpas", "problema", "instabilidade", "reembolso", "crise")) {
            return "defensivo";
        }
        if (containsAny(normalized, "chegou", "novo", "expansao", "crescendo", "parceria")) {
            return "expansivo";
        }
        if (containsAny(normalized, "desconto", "oferta", "cupom", "promocao")) {
            return "comercial";
        }
        return "institucional";
    }

    private String focusArea(String text, IntentTag intentTag) {
        String normalized = normalize(text);
        if (containsAny(normalized, "preco", "oferta", "cupom", "desconto")) {
            return "preco e oferta";
        }
        if (containsAny(normalized, "produto", "checkout", "pre venda", "lancamento")) {
            return "produto";
        }
        if (containsAny(normalized, "vaga", "time", "contratando")) {
            return "time";
        }
        if (containsAny(normalized, "mercado", "unidade", "internacional", "expansao")) {
            return "expansao";
        }
        return intentTag.name().toLowerCase(Locale.ROOT);
    }

    private LocalDate weekStart(LocalDate date) {
        return date.with(DayOfWeek.MONDAY);
    }

    private <T> String dominant(List<BusinessDirectionSignal> signals, java.util.function.Function<BusinessDirectionSignal, T> extractor) {
        return signals.stream()
                .collect(Collectors.groupingBy(extractor, Collectors.counting()))
                .entrySet()
                .stream()
                .max(Comparator.comparingLong(Map.Entry::getValue))
                .map(entry -> String.valueOf(entry.getKey()).toLowerCase(Locale.ROOT))
                .orElse("sem dados");
    }

    private boolean containsAny(String text, String... terms) {
        for (String term : terms) {
            if (text.contains(term)) {
                return true;
            }
        }
        return false;
    }

    private String normalize(String text) {
        String withoutAccent = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return withoutAccent.toLowerCase(Locale.ROOT);
    }
}
