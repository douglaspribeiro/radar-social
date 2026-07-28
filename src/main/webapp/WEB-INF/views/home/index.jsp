<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <%@ include file="/WEB-INF/views/fragments/auth-nav.jsp" %>
    <section class="hero" aria-labelledby="page-title">
        <p class="eyebrow">Inteligencia social competitiva</p>
        <h1 id="page-title"><c:out value="${status.headline()}"/></h1>
        <p class="summary"><c:out value="${status.summary()}"/></p>
        <div class="actions">
            <a class="button button-primary" href="/health">Ver health</a>
            <a class="button button-secondary" href="/monitoring" aria-disabled="true">Configurar monitoramento</a>
        </div>
    </section>

    <section class="metrics" aria-label="Resumo inicial">
        <article class="metric">
            <strong><c:out value="${status.monitoredProfiles()}"/></strong>
            <span>perfis monitorados</span>
        </article>
        <article class="metric">
            <strong><c:out value="${status.signalsToday()}"/></strong>
            <span>sinais hoje</span>
        </article>
    </section>
</main>
</body>
</html>
