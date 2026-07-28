<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Assistente IA</title>
  <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
  <%@ include file="/WEB-INF/views/fragments/auth-nav.jsp" %>

  <section class="page-heading">
    <p class="eyebrow">Perfil próprio</p>
    <h1>Assistente de Conteúdo por IA</h1>
    <p>Saldo: <strong>${balance} créditos</strong></p>
  </section>

  <section class="settings-panel">
    <h2>Briefing</h2>
    <form id="briefing" class="form-grid">
      <label>Nicho<input name="niche" required></label>
      <label>Meta<input name="primaryGoal" required></label>
      <label>Oferta/destino<input name="offerDestination" required></label>
      <label>Público<textarea name="audience" required></textarea></label>
      <label>Tom<textarea name="voicePositioning" required></textarea></label>
      <label>Pilares<textarea name="editorialPillars" required></textarea></label>
      <label>Restrições<textarea name="restrictions" required></textarea></label>
      <button class="button button-primary">Salvar briefing</button>
    </form>
  </section>

  <section class="settings-panel">
    <h2>Modo de teste</h2>
    <p>O RadarSocial escreve o prompt completo. Você só precisa enviá-lo ao ChatGPT e colar a resposta.</p>
    <form id="generation" class="form-grid">
      <label>Tipo
        <select name="type">
          <option value="DIAGNOSIS">Diagnóstico · 8</option>
          <option value="IDEA">Ideia · 2</option>
          <option value="SCRIPT">Roteiro · 3</option>
          <option value="CAPTION">Legenda · 2</option>
          <option value="CTA">CTA · 1</option>
          <option value="HASHTAGS">Hashtags · 1</option>
          <option value="COMPLETE_PACKAGE">Pacote · 8</option>
        </select>
      </label>
      <label>O que você quer?<textarea name="instruction" required></textarea></label>
      <button class="button button-primary">Preparar prompt</button>
    </form>
  </section>

  <section class="feed">
    <c:forEach items="${history}" var="item">
      <article class="feed-item ai-history-item">
        <div>
          <span class="tag">${item.generation_type} · ${item.cost_credits} créditos</span>
          <c:out value="${item.result_html}" escapeXml="false"/>
        </div>
      </article>
    </c:forEach>
  </section>
</main>

<dialog id="test-modal">
  <h2>Prompt pronto para enviar</h2>
  <p>Copie este texto inteiro, envie no ChatGPT Web e cole abaixo apenas a resposta recebida.</p>
  <textarea id="test-prompt" rows="14" style="width:100%" readonly></textarea>
  <button id="copy-prompt" type="button" class="button">Copiar prompt</button>
  <h3>Resultado da IA</h3>
  <textarea id="manual-result" rows="12" style="width:100%" placeholder="Cole aqui a resposta do ChatGPT"></textarea>
  <div class="actions">
    <button id="save-result" type="button" class="button button-primary">Salvar resultado</button>
    <button id="cancel-modal" type="button" class="button">Cancelar</button>
  </div>
</dialog>

<script>
const post = (url, body) => fetch(url, {
  method: 'POST',
  headers: {'Content-Type': 'application/json'},
  body: JSON.stringify(body)
});

const briefingForm = document.querySelector('#briefing');
const generationForm = document.querySelector('#generation');
const modal = document.querySelector('#test-modal');
const promptField = document.querySelector('#test-prompt');
const resultField = document.querySelector('#manual-result');
let currentGeneration;

fetch('/api/content-assistant/briefing')
  .then(response => response.json())
  .then(briefing => {
    const fields = {
      niche: 'niche', primaryGoal: 'primary_goal', offerDestination: 'offer_destination',
      audience: 'audience', voicePositioning: 'voice_positioning',
      editorialPillars: 'editorial_pillars', restrictions: 'restrictions'
    };
    Object.entries(fields).forEach(([input, key]) => {
      if (briefing[key] != null && briefingForm.elements[input]) {
        briefingForm.elements[input].value = briefing[key];
      }
    });
  });

briefingForm.addEventListener('submit', async event => {
  event.preventDefault();
  const response = await post('/api/content-assistant/briefing', Object.fromEntries(new FormData(briefingForm)));
  alert(response.ok ? 'Briefing salvo.' : 'Erro ao salvar o briefing.');
});

generationForm.addEventListener('submit', async event => {
  event.preventDefault();
  const data = Object.fromEntries(new FormData(generationForm));
  data.idempotencyKey = crypto.randomUUID();
  const response = await post('/api/content-assistant/prepare', data);
  if (!response.ok) {
    alert('Não foi possível preparar a solicitação. Verifique o briefing, os créditos e o limite de uso.');
    return;
  }
  currentGeneration = await response.json();
  promptField.value = currentGeneration.prompt;
  resultField.value = '';
  modal.showModal();
});

document.querySelector('#copy-prompt').addEventListener('click', () => navigator.clipboard.writeText(promptField.value));
document.querySelector('#cancel-modal').addEventListener('click', () => modal.close());
document.querySelector('#save-result').addEventListener('click', async () => {
  if (!resultField.value.trim()) {
    alert('Cole o resultado da IA antes de salvar.');
    return;
  }
  const response = await post('/api/content-assistant/manual-result', {
    generationId: currentGeneration.generationId,
    resultText: resultField.value
  });
  if (response.ok) {
    location.reload();
  } else {
    alert('Erro ao salvar o resultado.');
  }
});

</script>
</body>
</html>
