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

    <c:if test="${profileQuota.nearLimit()}">
        <section class="upsell-banner" aria-label="Limite do plano">
            <div>
                <strong>Plano freemium: <c:out value="${profileQuota.used()}"/> de <c:out value="${profileQuota.limit()}"/> perfis</strong>
                <p>Faca upgrade para continuar adicionando concorrentes e manter historico ampliado.</p>
            </div>
            <a class="button button-primary" href="${profileQuota.checkoutUrl()}">Upgrade</a>
        </section>
    </c:if>

    <section class="feed" aria-label="Timeline de historico de perfil">
        <c:forEach items="${timeline}" var="item">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${item.changeType()}"/></span>
                    <h2>@<c:out value="${item.profileHandle()}"/></h2>
                    <p><c:out value="${item.annotation()}"/>: <c:out value="${item.beforeValue()}"/> -> <c:out value="${item.afterValue()}"/></p>
                </div>
                <time><c:out value="${item.createdAt()}"/></time>
            </article>
        </c:forEach>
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
