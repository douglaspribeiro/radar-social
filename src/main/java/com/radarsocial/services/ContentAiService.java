package com.radarsocial.services;

import com.radarsocial.models.ProfileBriefingRequest;
import com.radarsocial.repositories.ContentAiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import com.radarsocial.models.AiGenerationRequest;
import com.radarsocial.models.ManualGenerationResultRequest;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

@Service
public class ContentAiService {
    private static final Logger log = LoggerFactory.getLogger(ContentAiService.class);
    @Value("${radarsocial.ai.daily-credit-limit}") private int dailyCreditLimit;
    private final ContentAiRepository repository;
    private final ObjectMapper objectMapper;
    public ContentAiService(ContentAiRepository repository, ObjectMapper objectMapper) { this.repository = repository; this.objectMapper = objectMapper; }
    @Transactional public void saveBriefing(long accountId, ProfileBriefingRequest request) { repository.saveBriefing(accountId, request); log.info("AI briefing saved: accountId={}", accountId); }
    public int balance(long accountId) { return repository.balance(accountId); }
    public Map<String,Object> briefing(long accountId) { return repository.briefing(accountId); }
    @Transactional public Map<String,Object> prepare(long accountId, AiGenerationRequest request) {
        Map<String,Object> b=briefing(accountId); int cost=request.type().credits();
        if (repository.creditsUsedToday(accountId) + cost > dailyCreditLimit) throw new ResponseStatusException(org.springframework.http.HttpStatus.TOO_MANY_REQUESTS,"Limite diário de créditos atingido");
        if (repository.debit(accountId,cost)!=1) throw new ResponseStatusException(org.springframework.http.HttpStatus.PAYMENT_REQUIRED,"Créditos insuficientes");
        var instagram=repository.instagramContext(accountId);
        String shape=switch(request.type()){case DIAGNOSIS->"Retorne JSON com strengths, opportunities, priorities e evidence.";case IDEA->"Retorne JSON com title, angle, format, rationale e cta.";case SCRIPT->"Retorne JSON com hook, scenes, caption e cta.";case CAPTION->"Retorne JSON com caption, cta e hashtags.";case CTA->"Retorne JSON com cta e rationale.";case HASHTAGS->"Retorne JSON com hashtags e rationale.";default->"Retorne JSON com idea, script, caption, cta, hashtags e rationale.";};
        String prompt="Você é um estrategista de conteúdo Instagram. Use obrigatoriamente este briefing: Nicho: "+b.get("niche")+"; Meta: "+b.get("primary_goal")+"; Oferta/destino: "+b.get("offer_destination")+"; Público: "+b.get("audience")+"; Tom: "+b.get("voice_positioning")+"; Pilares: "+b.get("editorial_pillars")+"; Restrições: "+b.get("restrictions")+". Dados reais do Instagram (não invente dados ausentes): "+instagram+". Solicitação: "+request.instruction()+". "+shape+" Em português, com texto editável e evidências dos dados.";
        long id=repository.createPending(accountId,request.idempotencyKey(),request.type().name(),cost,prompt); repository.ledger(accountId,id,-cost,"GENERATION_RESERVED");
        log.info("AI generation prepared: accountId={} generationId={} type={} credits={}", accountId, id, request.type(), cost);
        return Map.of("generationId",id,"prompt",prompt,"cost",cost,"balance",repository.balance(accountId));
    }
    @Transactional public void completeManual(long accountId, ManualGenerationResultRequest request) { repository.complete(accountId,request.generationId(),request.resultText()); log.info("AI manual result completed: accountId={} generationId={}", accountId, request.generationId()); }
    public List<Map<String,Object>> history(long accountId) {
        List<Map<String,Object>> formatted = new ArrayList<>();
        for (Map<String,Object> item : repository.history(accountId)) {
            Map<String,Object> copy = new LinkedHashMap<>(item);
            copy.put("result_html", renderResult(String.valueOf(item.getOrDefault("result_text", ""))));
            formatted.add(copy);
        }
        return formatted;
    }
    public java.util.List<java.util.Map<String,Object>> instagramContext(long accountId) { return repository.instagramContext(accountId); }

    private String renderResult(String result) {
        if (result == null || result.isBlank() || "null".equals(result)) return "";
        try {
            return renderNode(objectMapper.readTree(result), "Resultado");
        } catch (JsonProcessingException ignored) {
            return "<section class=\"settings-panel\"><h2>Resultado</h2><textarea rows=\"8\" style=\"width:100%\">"
                    + escapeHtml(result) + "</textarea></section>";
        }
    }

    private String renderNode(JsonNode node, String label) {
        if (node.isObject()) {
            StringBuilder html = new StringBuilder("<section class=\"settings-panel ai-result-group\"><h2>")
                    .append(escapeHtml(labelFor(label))).append("</h2>");
            node.fields().forEachRemaining(field -> html.append(renderNode(field.getValue(), field.getKey())));
            return html.append("</section>").toString();
        }
        if (node.isArray()) {
            StringBuilder html = new StringBuilder("<section class=\"settings-panel ai-result-group\"><h2>")
                    .append(escapeHtml(labelFor(label))).append("</h2>");
            for (JsonNode item : node) html.append(renderNode(item, "Item"));
            return html.append("</section>").toString();
        }
        String value = node.isNull() ? "" : node.asText();
        return "<div class=\"ai-result-field\"><label>" + escapeHtml(labelFor(label))
                + "<textarea rows=\"4\" style=\"width:100%\">" + escapeHtml(value) + "</textarea></label></div>";
    }

    private String labelFor(String key) {
        return switch (key) {
            case "strengths" -> "Pontos fortes";
            case "strength" -> "Ponto forte";
            case "opportunities" -> "Oportunidades";
            case "opportunity" -> "Oportunidade";
            case "priorities" -> "Prioridades";
            case "evidence" -> "Evidências";
            case "observed_data" -> "Dados observados";
            case "data_interpretation" -> "Interpretação dos dados";
            case "main_diagnosis" -> "Diagnóstico principal";
            case "next_step" -> "Próximo passo";
            case "description" -> "Descrição";
            case "recommended_action" -> "Ação recomendada";
            case "commercial_impact" -> "Impacto comercial";
            case "how_to_use_for_sales" -> "Como usar para vendas";
            case "success_metrics" -> "Métricas de sucesso";
            case "execution" -> "Execução";
            case "content_mix" -> "Mix de conteúdo";
            case "idea" -> "Ideia";
            case "script" -> "Roteiro";
            case "caption" -> "Legenda";
            case "cta" -> "CTA";
            case "hashtags" -> "Hashtags";
            case "rationale" -> "Justificativa";
            default -> key.replace('_', ' ');
        };
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
