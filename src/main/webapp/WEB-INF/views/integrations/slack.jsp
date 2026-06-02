<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Slack - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Integracao</p>
        <h1>Slack para notificacoes de equipe</h1>
        <p class="summary">Instale o app e envie alertas ricos para o canal escolhido sem exigir login adicional do time.</p>
        <div class="actions">
            <a class="button button-primary" href="${oauthUrl}">Instalar Slack App</a>
        </div>
    </section>

    <section class="settings-panel">
        <dl>
            <div>
                <dt>Workspace</dt>
                <dd><c:out value="${empty installation ? 'Nao instalado' : installation.workspaceName()}"/></dd>
            </div>
            <div>
                <dt>Canal</dt>
                <dd><c:out value="${empty installation ? 'Nao configurado' : installation.channelName()}"/></dd>
            </div>
        </dl>
    </section>
</main>
</body>
</html>

