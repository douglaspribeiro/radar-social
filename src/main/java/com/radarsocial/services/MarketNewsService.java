package com.radarsocial.services;

import com.radarsocial.models.MarketNewsEventType;
import com.radarsocial.models.MarketNewsItem;
import com.radarsocial.models.MarketNewsItemRequest;
import com.radarsocial.models.MarketNewsSource;
import com.radarsocial.models.MarketNewsSourceRequest;
import com.radarsocial.repositories.MarketNewsRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.text.Normalizer;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MarketNewsService {

    private static final long DEFAULT_ACCOUNT_ID = QuotaService.DEFAULT_ACCOUNT_ID;

    private final MarketNewsRepository repository;
    private final RestClient restClient;

    public MarketNewsService(MarketNewsRepository repository, RestClient.Builder restClientBuilder) {
        this.repository = repository;
        this.restClient = restClientBuilder.build();
    }

    public MarketNewsSource addSource(MarketNewsSourceRequest request) {
        return repository.saveSource(new MarketNewsSource(
                0,
                DEFAULT_ACCOUNT_ID,
                request.name().trim(),
                request.sourceUrl().trim(),
                request.keywords().trim(),
                true,
                null
        ));
    }

    public MarketNewsItem ingest(MarketNewsItemRequest request) {
        return saveItem(
                null,
                request.title().trim(),
                request.url().trim(),
                request.sourceName().trim(),
                request.articleText().trim(),
                request.keywords().trim(),
                request.publishedAt() == null ? OffsetDateTime.now() : request.publishedAt()
        );
    }

    public List<MarketNewsItem> syncSource(long sourceId) {
        MarketNewsSource source = repository.sources(DEFAULT_ACCOUNT_ID).stream()
                .filter(item -> item.id() == sourceId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Fonte de noticias nao encontrada"));
        String xml = restClient.get().uri(source.sourceUrl()).retrieve().body(String.class);
        return parseRss(xml).stream()
                .map(entry -> saveItem(source.id(), entry.title(), entry.link(), source.name(), entry.description(), source.keywords(), OffsetDateTime.now()))
                .toList();
    }

    public List<MarketNewsItem> feed(MarketNewsEventType eventType) {
        return repository.feed(eventType, 40);
    }

    public List<MarketNewsSource> sources() {
        return repository.sources(DEFAULT_ACCOUNT_ID);
    }

    MarketNewsEventType classify(String text) {
        String normalized = normalize(text);
        if (containsAny(normalized, "funding", "rodada", "investimento", "series a", "serie a", "venture")) {
            return MarketNewsEventType.FUNDING;
        }
        if (containsAny(normalized, "parceria", "partnership", "integracao", "alliance")) {
            return MarketNewsEventType.PARTNERSHIP;
        }
        if (containsAny(normalized, "lanca", "lancamento", "launch", "novo produto", "new product")) {
            return MarketNewsEventType.LAUNCH;
        }
        if (containsAny(normalized, "aquisicao", "acquisition", "compra", "merge", "merger", "fusao")) {
            return MarketNewsEventType.ACQUISITION;
        }
        if (containsAny(normalized, "contrata", "hiring", "vaga", "expande time")) {
            return MarketNewsEventType.HIRING;
        }
        return MarketNewsEventType.MARKET_SIGNAL;
    }

    double relevance(String text, String keywords) {
        Set<String> articleTerms = terms(text);
        Set<String> keywordTerms = terms(keywords);
        if (keywordTerms.isEmpty()) {
            return 0;
        }
        long matches = keywordTerms.stream().filter(articleTerms::contains).count();
        double direct = matches / (double) keywordTerms.size();
        double density = articleTerms.isEmpty() ? 0 : matches / (double) articleTerms.size();
        return Math.min(1.0, direct * 0.8 + density * 2.0);
    }

    String summarize(String title, String articleText, MarketNewsEventType eventType) {
        String clean = articleText.replaceAll("\\s+", " ").trim();
        String first = clean.length() <= 150 ? clean : clean.substring(0, 150).trim() + "...";
        return "- " + title + "\n"
                + "- Evento classificado como " + eventType.name().toLowerCase(Locale.ROOT) + " para priorizar leitura.\n"
                + "- Contexto acionavel: " + first;
    }

    private MarketNewsItem saveItem(Long sourceId, String title, String url, String sourceName, String articleText,
                                    String keywords, OffsetDateTime publishedAt) {
        String externalId = Integer.toHexString((url + title).hashCode());
        return repository.findByExternalId(externalId)
                .orElseGet(() -> {
                    MarketNewsEventType eventType = classify(title + " " + articleText);
                    return repository.saveItem(new MarketNewsItem(
                            0,
                            sourceId,
                            externalId,
                            title,
                            url,
                            sourceName,
                            eventType,
                            relevance(title + " " + articleText, keywords),
                            summarize(title, articleText, eventType),
                            publishedAt,
                            null
                    ));
                });
    }

    private List<RssEntry> parseRss(String xml) {
        try {
            Document document = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(new InputSource(new StringReader(xml)));
            NodeList items = document.getElementsByTagName("item");
            return java.util.stream.IntStream.range(0, items.getLength())
                    .mapToObj(items::item)
                    .map(node -> new RssEntry(
                            text(node, "title"),
                            text(node, "link"),
                            text(node, "description")
                    ))
                    .filter(entry -> !entry.title().isBlank() && !entry.link().isBlank())
                    .toList();
        } catch (Exception exception) {
            throw new IllegalArgumentException("RSS invalido", exception);
        }
    }

    private String text(org.w3c.dom.Node node, String tag) {
        NodeList nodes = ((org.w3c.dom.Element) node).getElementsByTagName(tag);
        return nodes.getLength() == 0 ? "" : nodes.item(0).getTextContent();
    }

    private Set<String> terms(String value) {
        return Arrays.stream(normalize(value).split("[^a-z0-9]+"))
                .filter(term -> term.length() > 2)
                .collect(Collectors.toSet());
    }

    private boolean containsAny(String text, String... terms) {
        for (String term : terms) {
            if (text.contains(term)) {
                return true;
            }
        }
        return false;
    }

    private String normalize(String value) {
        return Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }

    private record RssEntry(String title, String link, String description) {
    }
}
