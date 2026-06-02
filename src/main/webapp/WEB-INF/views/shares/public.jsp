<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${snapshot.link().title()}"/> - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell public-shell">
    <section class="page-heading" aria-labelledby="page-title">
        <p class="eyebrow">RadarSocial</p>
        <h1 id="page-title"><c:out value="${snapshot.link().title()}"/></h1>
        <p class="summary">Painel público somente leitura com os sinais competitivos mais recentes.</p>
        <div class="actions">
            <a class="button button-primary" href="/?source=public-share" data-conversion="true">Criar minha conta</a>
        </div>
    </section>

    <section class="metrics" aria-label="Resumo público">
        <article class="metric">
            <strong><c:out value="${snapshot.publications().size()}"/></strong>
            <span>publicações recentes</span>
        </article>
        <article class="metric">
            <strong><c:out value="${snapshot.alerts().size()}"/></strong>
            <span>alertas em destaque</span>
        </article>
        <article class="metric">
            <strong><c:out value="${snapshot.link().views()}"/></strong>
            <span>visualizações do link</span>
        </article>
    </section>

    <section class="feed" aria-label="Publicações">
        <c:choose>
            <c:when test="${empty snapshot.publications()}">
                <p class="empty-state">Nenhuma publicação capturada para este painel.</p>
            </c:when>
            <c:otherwise>
                <c:forEach items="${snapshot.publications()}" var="publication">
                    <article class="feed-item">
                        <div>
                            <span class="tag"><c:out value="${publication.intentTag()}"/></span>
                            <h2><c:out value="${publication.type()}"/> analisado</h2>
                            <p><c:out value="${publication.summary()}"/></p>
                        </div>
                        <time><c:out value="${publication.publishedAt()}"/></time>
                    </article>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="feed" aria-label="Alertas">
        <c:forEach items="${snapshot.alerts()}" var="alert">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${alert.channel()}"/></span>
                    <h2><c:out value="${alert.title()}"/></h2>
                    <p><c:out value="${alert.message()}"/></p>
                </div>
                <time><c:out value="${alert.createdAt()}"/></time>
            </article>
        </c:forEach>
    </section>
</main>
<script>
    document.querySelector('[data-conversion="true"]').addEventListener('click', () => {
        navigator.sendBeacon('/api/public/p/${snapshot.link().token()}/conversion');
    });
</script>
</body>
</html>
