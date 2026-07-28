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
    <%@ include file="/WEB-INF/views/fragments/auth-nav.jsp" %>
    <section class="page-heading">
        <p class="eyebrow">Benchmarking</p>
        <h1>Engajamento por formato</h1>
        <p class="summary">Compare taxa media de engajamento por formato entre concorrentes monitorados e sua conta conectada.</p>
    </section>

    <section class="settings-panel" aria-label="Conta própria">
        <p>Vincule sua conta profissional do Instagram pela autorização oficial da Meta. O token não é exibido nem informado manualmente.</p>
        <c:choose>
            <c:when test="${instagramConfigured}">
                <div class="actions">
                    <a class="button button-primary" href="/instagram/connect">Vincular conta Instagram</a>
                    <button class="button" id="sync-instagram" type="button">Sincronizar agora</button>
                </div>
            </c:when>
            <c:otherwise>
                <p class="empty-state">Configure INSTAGRAM_APP_ID, INSTAGRAM_APP_SECRET e INSTAGRAM_TOKEN_ENCRYPTION_KEY para habilitar o vínculo.</p>
            </c:otherwise>
        </c:choose>
        <c:if test="${param.instagram == 'connected'}"><p class="tag">Conta conectada e sincronização inicial concluída. Confira abaixo os posts e métricas importados.</p></c:if>
        <c:if test="${param.instagram == 'cancelled'}"><p class="empty-state">A autorização do Instagram foi cancelada.</p></c:if>
        <c:if test="${param.instagram == 'error'}"><p class="empty-state">Não foi possível concluir o vínculo. Inicie novamente pelo mesmo endereço HTTPS configurado na Meta.</p></c:if>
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
    document.getElementById('sync-instagram')?.addEventListener('click', async () => {
        const response = await fetch('/api/benchmarks/formats/sync', {
            method: 'POST',
        });
        if (!response.ok) {
            alert('Não foi possível sincronizar a conta Instagram. Consulte o log do servidor.');
            return;
        }
        const result = await response.json();
        if (result.failedProfiles?.length) {
            alert(`Sincronização concluída com falha em: ${result.failedProfiles.join(', ')}.`);
        } else {
            alert(`Sincronização concluída: ${result.publications} posts e ${result.stories} stories importados.`);
        }
        window.location.reload();
    });
</script>
</body>
</html>
