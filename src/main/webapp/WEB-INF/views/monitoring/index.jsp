<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Monitoramento - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading" aria-labelledby="page-title">
        <p class="eyebrow">Monitoramento</p>
        <h1 id="page-title">Posts e stories capturados</h1>
        <p class="summary">Publicacoes novas geram resumo, tag de intencao e alerta interno para resposta rapida.</p>
    </section>

    <section class="metrics" aria-label="Resumo de monitoramento">
        <article class="metric">
            <strong><c:out value="${profiles.size()}"/></strong>
            <span>perfis conectados</span>
        </article>
        <article class="metric">
            <strong><c:out value="${alerts.size()}"/></strong>
            <span>alertas recentes</span>
        </article>
    </section>

    <section class="feed" aria-label="Publicacoes recentes">
        <c:choose>
            <c:when test="${empty publications}">
                <p class="empty-state">Nenhuma publicacao capturada ainda.</p>
            </c:when>
            <c:otherwise>
                <c:forEach items="${publications}" var="publication">
                    <article class="feed-item">
                        <div>
                            <span class="tag"><c:out value="${publication.intentTag()}"/></span>
                            <h2><c:out value="${publication.type()}"/> capturado</h2>
                            <p><c:out value="${publication.summary()}"/></p>
                        </div>
                        <time><c:out value="${publication.publishedAt()}"/></time>
                    </article>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>

