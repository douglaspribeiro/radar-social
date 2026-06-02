<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Benchmark por Formato - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Benchmarking</p>
        <h1>Engajamento por formato</h1>
        <p class="summary">Compare taxa media de engajamento por formato entre concorrentes monitorados e sua conta conectada.</p>
    </section>

    <section class="settings-panel" aria-label="Conta própria">
        <form id="own-account-form" class="form-grid">
            <label>
                Rede
                <select name="network">
                    <c:forEach items="${networks}" var="network">
                        <option value="${network}"><c:out value="${network}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label>
                Handle
                <input name="profileHandle" required>
            </label>
            <label>
                OAuth access token
                <input name="accessToken" required>
            </label>
            <button class="button button-primary" type="submit">Conectar conta</button>
        </form>
    </section>

    <section class="feed" aria-label="Comparativo por formato">
        <c:forEach items="${report.formatItems()}" var="item">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${item.format()}"/></span>
                    <h2>Concorrentes: <c:out value="${item.competitorAverageRate()}"/></h2>
                    <p>Sua conta: <c:out value="${item.ownAverageRate()}"/> · posts concorrentes: <c:out value="${item.competitorPosts()}"/> · posts próprios: <c:out value="${item.ownPosts()}"/></p>
                </div>
                <strong><c:out value="${item.competitorPosts() + item.ownPosts()}"/> posts</strong>
            </article>
        </c:forEach>
        <c:if test="${empty report.formatItems()}">
            <p class="empty-state">Nenhuma publicação com metadata de engajamento no período.</p>
        </c:if>
    </section>

    <section class="feed" aria-label="Benchmark por perfil">
        <c:forEach items="${report.profileItems()}" var="profile">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${profile.network()}"/> · <c:out value="${profile.format()}"/></span>
                    <h2>@<c:out value="${profile.profileHandle()}"/></h2>
                    <p>Taxa media: <c:out value="${profile.averageEngagementRate()}"/> · posts: <c:out value="${profile.posts()}"/></p>
                </div>
            </article>
        </c:forEach>
    </section>

    <section class="feed" aria-label="Contas conectadas">
        <c:forEach items="${report.ownAccounts()}" var="account">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${account.network()}"/></span>
                    <h2>@<c:out value="${account.profileHandle()}"/></h2>
                    <p>Ativa: <c:out value="${account.active()}"/></p>
                </div>
                <time><c:out value="${account.connectedAt()}"/></time>
            </article>
        </c:forEach>
    </section>
</main>
<script>
    document.getElementById('own-account-form').addEventListener('submit', async (event) => {
        event.preventDefault();
        const data = Object.fromEntries(new FormData(event.currentTarget).entries());
        await fetch('/api/benchmarks/formats/own-account', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(data)
        });
        window.location.reload();
    });
</script>
</body>
</html>
