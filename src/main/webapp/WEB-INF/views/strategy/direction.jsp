<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Direção do negócio - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading" aria-labelledby="page-title">
        <p class="eyebrow">Estratégia</p>
        <h1 id="page-title">Leitura de intenção e direção</h1>
        <p class="summary"><c:out value="${summary.periodNarrative()}"/></p>
    </section>

    <section class="metrics" aria-label="Resumo estrategico">
        <article class="metric">
            <strong><c:out value="${summary.signals().size()}"/></strong>
            <span>sinais no período</span>
        </article>
        <article class="metric">
            <strong><c:out value="${signals.size()}"/></strong>
            <span>sinais recentes</span>
        </article>
    </section>

    <section class="upsell-banner" aria-label="Mudança de foco">
        <div>
            <strong>Comparação semanal</strong>
            <p><c:out value="${summary.focusShift()}"/></p>
        </div>
    </section>

    <section class="feed" aria-label="Sinais de direção">
        <c:choose>
            <c:when test="${empty signals}">
                <p class="empty-state">Nenhum sinal estratégico capturado ainda.</p>
            </c:when>
            <c:otherwise>
                <c:forEach items="${signals}" var="signal">
                    <article class="feed-item">
                        <div>
                            <span class="tag"><c:out value="${signal.intentTag()}"/></span>
                            <h2><c:out value="${signal.focusArea()}"/> | <c:out value="${signal.tone()}"/></h2>
                            <p><c:out value="${signal.narrative()}"/></p>
                        </div>
                        <time><c:out value="${signal.weekStart()}"/></time>
                    </article>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
