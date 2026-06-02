<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Benchmark por Nicho - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Benchmark competitivo</p>
        <h1>Comparação por nicho</h1>
        <p class="summary">Métricas lado a lado para todos os perfis monitorados, com líder automático, temas dominantes e exportação PDF.</p>
    </section>

    <section class="settings-panel" aria-label="Filtros">
        <form class="form-grid" method="get" action="/benchmarks/niches">
            <label>
                Nicho
                <input name="nicheCategory" value="${report.nicheCategory()}" placeholder="ex: fintech">
            </label>
            <label>
                Período
                <select name="periodDays">
                    <option value="7" ${report.periodDays() == 7 ? 'selected' : ''}>7 dias</option>
                    <option value="30" ${report.periodDays() == 30 ? 'selected' : ''}>30 dias</option>
                    <option value="90" ${report.periodDays() == 90 ? 'selected' : ''}>90 dias</option>
                </select>
            </label>
            <button class="button button-primary" type="submit">Aplicar filtros</button>
            <a class="button" href="/benchmarks/niches/export.pdf?nicheCategory=${report.nicheCategory()}&periodDays=${report.periodDays()}">Exportar PDF</a>
        </form>
    </section>

    <section class="settings-panel" aria-label="Categoria de perfil">
        <form id="category-form" class="form-grid">
            <label>Perfil <input name="profileHandle" required placeholder="@perfil"></label>
            <label>
                Rede
                <select name="network">
                    <c:forEach items="${networks}" var="network">
                        <option value="${network}"><c:out value="${network}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label>Nicho <input name="nicheCategory" required value="${report.nicheCategory()}"></label>
            <button class="button button-primary" type="submit">Salvar categoria</button>
        </form>
    </section>

    <section class="metrics" aria-label="Resumo do nicho">
        <article class="metric">
            <strong>@<c:out value="${report.leaderHandle()}"/></strong>
            <span>líder do nicho</span>
        </article>
        <article class="metric">
            <strong><c:out value="${report.profiles().size()}"/></strong>
            <span>perfis comparados</span>
        </article>
    </section>

    <section class="feed" aria-label="Ranking comparativo">
        <c:forEach items="${report.profiles()}" var="item">
            <article class="feed-item">
                <div>
                    <span class="tag">${item.leader() ? 'Líder' : item.network()}</span>
                    <h2>@<c:out value="${item.profileHandle()}"/> · <c:out value="${item.aggregateScore()}"/></h2>
                    <p>
                        <c:out value="${item.postCount()}"/> posts ·
                        <c:out value="${item.postsPerWeek()}"/> posts/semana ·
                        engajamento <c:out value="${item.averageEngagementRate()}"/> ·
                        tema <c:out value="${item.dominantTheme()}"/>
                    </p>
                    <div class="benchmark-bars">
                        <label>Atividade <span style="width:${item.activityScore()}%"></span></label>
                        <label>Engajamento <span style="width:${item.engagementScore()}%"></span></label>
                        <label>Temas <span style="width:${item.themeScore()}%"></span></label>
                    </div>
                </div>
                <strong><c:out value="${item.nicheCategory()}"/></strong>
            </article>
        </c:forEach>
        <c:if test="${empty report.profiles()}">
            <p class="empty-state">Nenhum perfil monitorado neste nicho.</p>
        </c:if>
    </section>

    <section class="feed" aria-label="Radar de comparação">
        <article class="feed-item">
            <div>
                <span class="tag">Radar</span>
                <h2>Frequência, engajamento e temas por perfil</h2>
                <div class="radar-grid">
                    <c:forEach items="${report.profiles()}" var="item">
                        <div class="radar-row">
                            <strong>@<c:out value="${item.profileHandle()}"/></strong>
                            <span style="--a:${item.activityScore()}%;--e:${item.engagementScore()}%;--t:${item.themeScore()}%"></span>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </article>
    </section>

    <section class="feed" aria-label="Temas do mercado">
        <c:forEach items="${report.marketThemes()}" var="theme">
            <article class="feed-item">
                <div>
                    <span class="tag">Tema</span>
                    <h2><c:out value="${theme.theme()}"/></h2>
                    <p><c:out value="${theme.mentions()}"/> ocorrências no nicho.</p>
                </div>
            </article>
        </c:forEach>
    </section>
</main>
<script>
document.getElementById('category-form').addEventListener('submit', async (event) => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    await fetch('/api/benchmarks/niches/profile-category', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(Object.fromEntries(form.entries()))
    });
    window.location.reload();
});
</script>
</body>
</html>
