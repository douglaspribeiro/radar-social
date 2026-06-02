<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Alertas - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Integracoes</p>
        <h1>Alertas no Slack e WhatsApp</h1>
        <p class="summary">Configure canais, frequência e previews estruturados para receber sinais onde o time já trabalha.</p>
        <div class="actions">
            <a class="button button-primary" href="${oauthUrl}">Instalar Slack App</a>
        </div>
    </section>

    <section class="settings-panel" aria-label="Configurar Slack">
        <form id="slack-form" class="form-grid">
            <label>
                <span>Workspace ID</span>
                <input name="workspaceId" required value="${empty installation ? '' : installation.workspaceId()}">
            </label>
            <label>
                <span>Workspace</span>
                <input name="workspaceName" required value="${empty installation ? '' : installation.workspaceName()}">
            </label>
            <label>
                <span>Canal ID</span>
                <input name="channelId" required value="${empty installation ? '' : installation.channelId()}">
            </label>
            <label>
                <span>Canal</span>
                <input name="channelName" required value="${empty installation ? '' : installation.channelName()}">
            </label>
            <label>
                <span>Webhook</span>
                <input name="webhookUrl" required value="${empty installation ? '' : installation.webhookUrl()}">
            </label>
            <label>
                <span>Frequência</span>
                <select name="alertFrequency">
                    <option value="REALTIME">Tempo real</option>
                    <option value="DIGEST">Digest</option>
                </select>
            </label>
            <button class="button button-primary" type="submit">Salvar Slack</button>
        </form>
    </section>

    <section class="settings-panel" aria-label="Configurar WhatsApp">
        <form id="whatsapp-form" class="form-grid">
            <label>
                <span>Phone Number ID</span>
                <input name="phoneNumberId" required value="${empty whatsapp ? '' : whatsapp.phoneNumberId()}">
            </label>
            <label>
                <span>Telefone destino</span>
                <input name="recipientPhone" required value="${empty whatsapp ? '' : whatsapp.recipientPhone()}">
            </label>
            <label>
                <span>Access token</span>
                <input name="accessToken" required value="${empty whatsapp ? '' : whatsapp.accessToken()}">
            </label>
            <label>
                <span>Frequência</span>
                <select name="alertFrequency">
                    <option value="REALTIME">Tempo real</option>
                    <option value="DIGEST">Digest</option>
                </select>
            </label>
            <label>
                <span>Eventos</span>
                <input name="enabledEvents" value="${empty whatsapp ? 'ALL' : whatsapp.enabledEvents()}">
            </label>
            <label>
                <span>Hora inicial</span>
                <input name="allowedFromHour" type="number" min="0" max="23" value="${empty whatsapp ? '0' : whatsapp.allowedFromHour()}">
            </label>
            <label>
                <span>Hora final</span>
                <input name="allowedToHour" type="number" min="0" max="23" value="${empty whatsapp ? '23' : whatsapp.allowedToHour()}">
            </label>
            <button class="button button-primary" type="submit">Salvar WhatsApp</button>
        </form>
        <form id="whatsapp-verify-form" class="form-grid">
            <label>
                <span>Código de verificação</span>
                <input name="code" required value="${empty whatsapp ? '' : whatsapp.verificationCode()}">
            </label>
            <button class="button button-secondary" type="submit">Verificar número</button>
        </form>
    </section>

    <section class="settings-panel" aria-label="Estado das integrações">
        <dl>
            <div>
                <dt>Slack Workspace</dt>
                <dd><c:out value="${empty installation ? 'Nao instalado' : installation.workspaceName()}"/></dd>
            </div>
            <div>
                <dt>Slack Canal</dt>
                <dd><c:out value="${empty installation ? 'Nao configurado' : installation.channelName()}"/></dd>
            </div>
            <div>
                <dt>WhatsApp</dt>
                <dd><c:out value="${empty whatsapp ? 'Nao configurado' : whatsapp.recipientPhone()}"/> | <c:out value="${empty whatsapp ? '' : whatsapp.optedIn()}"/></dd>
            </div>
        </dl>
    </section>
</main>
<script>
    const submitJson = (formId, url) => {
        document.getElementById(formId).addEventListener('submit', async (event) => {
            event.preventDefault();
            const data = Object.fromEntries(new FormData(event.currentTarget).entries());
            const response = await fetch(url, {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify(data)
            });
            if (response.ok) location.reload();
        });
    };
    submitJson('slack-form', '/api/integrations/slack');
    submitJson('whatsapp-form', '/api/integrations/whatsapp');
    submitJson('whatsapp-verify-form', '/api/integrations/whatsapp/verify');
</script>
</body>
</html>
