<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Links públicos - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading" aria-labelledby="page-title">
        <p class="eyebrow">Compartilhamento</p>
        <h1 id="page-title">Painéis por link público</h1>
        <p class="summary">Crie URLs somente leitura para clientes e times externos acompanharem o monitoramento em tempo real.</p>
    </section>

    <section class="settings-panel" aria-label="Criar link público">
        <form id="share-form" class="form-grid">
            <label>
                <span>Título</span>
                <input name="title" required maxlength="180" value="Painel competitivo RadarSocial">
            </label>
            <label>
                <span>Painel</span>
                <select name="panel" required>
                    <option value="monitoring">Monitoramento</option>
                    <option value="launches">Lançamentos</option>
                    <option value="comments">Comentários e demanda</option>
                </select>
            </label>
            <label>
                <span>Senha opcional</span>
                <input name="password" type="password" autocomplete="new-password">
            </label>
            <label>
                <span>Expira em</span>
                <input name="expiresAt" type="datetime-local">
            </label>
            <button class="button button-primary" type="submit">Gerar link</button>
        </form>
    </section>

    <section class="feed" aria-label="Links criados">
        <c:choose>
            <c:when test="${empty links}">
                <p class="empty-state">Nenhum link público criado ainda.</p>
            </c:when>
            <c:otherwise>
                <c:forEach items="${links}" var="link">
                    <article class="feed-item">
                        <div>
                            <span class="tag"><c:out value="${link.panel()}"/></span>
                            <h2><c:out value="${link.title()}"/></h2>
                            <p>/public/p/<c:out value="${link.token()}"/></p>
                        </div>
                        <dl class="compact-stats">
                            <div><dt>Visualizações</dt><dd><c:out value="${link.views()}"/></dd></div>
                            <div><dt>Conversões</dt><dd><c:out value="${link.conversions()}"/></dd></div>
                            <div><dt>Expiração</dt><dd><c:out value="${link.expiresAt()}"/></dd></div>
                        </dl>
                    </article>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </section>
</main>
<script>
    document.getElementById('share-form').addEventListener('submit', async (event) => {
        event.preventDefault();
        const form = new FormData(event.currentTarget);
        const expiresAt = form.get('expiresAt');
        const response = await fetch('/api/shares', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({
                title: form.get('title'),
                panel: form.get('panel'),
                password: form.get('password'),
                expiresAt: expiresAt ? new Date(expiresAt).toISOString() : null
            })
        });
        if (response.ok) {
            location.reload();
        }
    });
</script>
</body>
</html>
