<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>PDF - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Exportacao</p>
        <h1>Relatorios em PDF</h1>
        <p class="summary">Gere arquivos assincronos com branding proprio, filtros de periodo e secoes configuraveis.</p>
    </section>

    <section class="settings-panel" aria-label="Novo PDF white-label">
        <form id="pdf-form" class="form-grid">
            <label>
                <span>Título</span>
                <input name="title" required value="Relatório competitivo">
            </label>
            <label>
                <span>Marca</span>
                <input name="brandName" value="RadarSocial">
            </label>
            <label>
                <span>Logo URL</span>
                <input name="logoUrl" type="url">
            </label>
            <label>
                <span>Cor principal</span>
                <input name="primaryColor" type="color" value="#176b5b">
            </label>
            <label>
                <span>Início</span>
                <input name="periodStart" type="datetime-local">
            </label>
            <label>
                <span>Fim</span>
                <input name="periodEnd" type="datetime-local">
            </label>
            <label>
                <span>Perfil</span>
                <input name="profileHandle" placeholder="handle opcional">
            </label>
            <label>
                <span>Tipo</span>
                <select name="contentType">
                    <option value="">Todos</option>
                    <option value="POST">Post</option>
                    <option value="STORY">Story</option>
                    <option value="REEL">Reel</option>
                </select>
            </label>
            <label class="check-row">
                <input name="includeSummary" type="checkbox" checked>
                <span>Resumo</span>
            </label>
            <label class="check-row">
                <input name="includeInsights" type="checkbox" checked>
                <span>Insights</span>
            </label>
            <label class="check-row">
                <input name="includeAlerts" type="checkbox" checked>
                <span>Alertas</span>
            </label>
            <button class="button button-primary" type="submit">Gerar PDF</button>
        </form>
    </section>

    <section class="feed">
        <c:forEach items="${jobs}" var="job">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${job.status()}"/></span>
                    <h2><c:out value="${job.title()}"/></h2>
                    <p><c:out value="${empty job.filePath() ? 'Aguardando geracao' : job.filePath()}"/></p>
                    <p><c:out value="${job.brandName()}"/> | <c:out value="${job.profileHandle()}"/> | <c:out value="${job.contentType()}"/></p>
                </div>
            </article>
        </c:forEach>
    </section>
</main>
<script>
    const asIso = (value) => value ? new Date(value).toISOString() : null;
    document.getElementById('pdf-form').addEventListener('submit', async (event) => {
        event.preventDefault();
        const form = new FormData(event.currentTarget);
        const response = await fetch('/api/exports/pdf', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({
                title: form.get('title'),
                brandName: form.get('brandName'),
                logoUrl: form.get('logoUrl'),
                primaryColor: form.get('primaryColor'),
                periodStart: asIso(form.get('periodStart')),
                periodEnd: asIso(form.get('periodEnd')),
                profileHandle: form.get('profileHandle'),
                contentType: form.get('contentType'),
                includeSummary: form.has('includeSummary'),
                includeInsights: form.has('includeInsights'),
                includeAlerts: form.has('includeAlerts')
            })
        });
        if (response.ok) {
            location.reload();
        }
    });
</script>
</body>
</html>
