<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Tendências de Hashtags - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Tendencias</p>
        <h1>Hashtags por nicho</h1>
        <p class="summary">Ranking de hashtags dos perfis monitorados com volume, velocidade de crescimento e evolução diária.</p>
    </section>

    <section class="settings-panel" aria-label="Filtros">
        <form class="form-grid" method="get" action="/trends/hashtags">
            <label>
                Plataforma
                <select name="network">
                    <option value="">Todas</option>
                    <c:forEach items="${networks}" var="network">
                        <option value="${network}" ${selectedNetwork == network.name() ? 'selected' : ''}><c:out value="${network}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label>
                Período
                <select name="periodDays">
                    <option value="7" ${periodDays == 7 ? 'selected' : ''}>7 dias</option>
                    <option value="14" ${periodDays == 14 ? 'selected' : ''}>14 dias</option>
                    <option value="30" ${periodDays == 30 ? 'selected' : ''}>30 dias</option>
                </select>
            </label>
            <button class="button button-primary" type="submit">Aplicar filtros</button>
        </form>
    </section>

    <section class="feed" aria-label="Ranking de hashtags">
        <c:forEach items="${report.items()}" var="item">
            <article class="feed-item">
                <div>
                    <span class="tag">#<c:out value="${item.hashtag()}"/></span>
                    <h2><c:out value="${item.currentVolume()}"/> menções</h2>
                    <p>Período anterior: <c:out value="${item.previousVolume()}"/> · velocidade: <c:out value="${item.growthVelocity()}"/></p>
                    <span class="sparkline">
                        <c:forEach items="${item.sparkline()}" var="point">
                            <span style="height:${point * 8 + 3}px"></span>
                        </c:forEach>
                    </span>
                </div>
                <strong>+<c:out value="${item.currentVolume() - item.previousVolume()}"/></strong>
            </article>
        </c:forEach>
        <c:if test="${empty report.items()}">
            <p class="empty-state">Nenhuma hashtag indexada para este filtro.</p>
        </c:if>
    </section>

    <section class="feed" aria-label="Observações recentes">
        <c:forEach items="${observations}" var="observation">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${observation.network()}"/></span>
                    <h2>#<c:out value="${observation.hashtag()}"/></h2>
                    <p>Publicação #<c:out value="${observation.publicationId()}"/> · ocorrências: <c:out value="${observation.occurrences()}"/></p>
                </div>
                <time><c:out value="${observation.observedDate()}"/></time>
            </article>
        </c:forEach>
    </section>
</main>
</body>
</html>
