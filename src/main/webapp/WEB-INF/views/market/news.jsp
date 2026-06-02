<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Notícias de Mercado - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Mercado</p>
        <h1>Feed de notícias por IA</h1>
        <p class="summary">Notícias filtradas por nicho com score de relevância, categoria estratégica e resumo em bullets.</p>
    </section>

    <section class="settings-panel" aria-label="Fonte RSS">
        <form id="source-form" class="form-grid">
            <label>Nome <input name="name" required></label>
            <label>RSS/API URL <input name="sourceUrl" required></label>
            <label>Keywords do nicho <input name="keywords" required></label>
            <button class="button button-primary" type="submit">Adicionar fonte</button>
        </form>
    </section>

    <section class="settings-panel" aria-label="Filtro">
        <form class="form-grid" method="get" action="/market/news">
            <label>
                Categoria
                <select name="eventType">
                    <option value="">Todas</option>
                    <c:forEach items="${eventTypes}" var="eventType">
                        <option value="${eventType}" ${selectedEventType == eventType.name() ? 'selected' : ''}><c:out value="${eventType}"/></option>
                    </c:forEach>
                </select>
            </label>
            <button class="button button-primary" type="submit">Filtrar</button>
        </form>
    </section>

    <section class="feed" aria-label="Notícias">
        <c:forEach items="${items}" var="item">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${item.eventType()}"/> · <c:out value="${item.relevanceScore()}"/></span>
                    <h2><c:out value="${item.title()}"/></h2>
                    <p><c:out value="${item.summaryBullets()}"/></p>
                    <p><a href="${item.url()}"><c:out value="${item.sourceName()}"/></a></p>
                </div>
                <time><c:out value="${item.publishedAt()}"/></time>
            </article>
        </c:forEach>
    </section>

    <section class="feed" aria-label="Fontes">
        <c:forEach items="${sources}" var="source">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${source.keywords()}"/></span>
                    <h2><c:out value="${source.name()}"/></h2>
                    <p><c:out value="${source.sourceUrl()}"/></p>
                </div>
                <button class="button" type="button" data-sync-source="${source.id()}">Sincronizar</button>
            </article>
        </c:forEach>
    </section>
</main>
<script>
    document.getElementById('source-form').addEventListener('submit', async (event) => {
        event.preventDefault();
        const data = Object.fromEntries(new FormData(event.currentTarget).entries());
        await fetch('/api/market/news/sources', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(data)
        });
        window.location.reload();
    });
    document.querySelectorAll('[data-sync-source]').forEach((button) => {
        button.addEventListener('click', async () => {
            await fetch('/api/market/news/sync?sourceId=' + button.dataset.syncSource, {method: 'POST'});
            window.location.reload();
        });
    });
</script>
</body>
</html>
