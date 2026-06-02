<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Score de ameaça - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading" aria-labelledby="page-title">
        <p class="eyebrow">Ameaça competitiva</p>
        <h1 id="page-title">Ranking por perfil</h1>
        <p class="summary">Score normalizado de 0 a 100 combinando volume, sinais estratégicos, lançamentos, hashtags e comentários.</p>
        <div class="actions">
            <button id="recalculate" class="button button-primary" type="button">Recalcular</button>
        </div>
    </section>

    <section class="feed" aria-label="Ranking de concorrentes">
        <c:choose>
            <c:when test="${empty scores}">
                <p class="empty-state">Nenhum perfil com score calculado ainda.</p>
            </c:when>
            <c:otherwise>
                <c:forEach items="${scores}" var="score">
                    <article class="feed-item">
                        <div>
                            <span class="tag"><c:out value="${score.riskLevel()}"/></span>
                            <h2>@<c:out value="${score.profileHandle()}"/>: <c:out value="${score.score()}"/>/100</h2>
                            <p><c:out value="${score.components()}"/></p>
                            <div class="sparkline" aria-label="Evolução do score">
                                <span style="height: ${score.previousScore()}%"></span>
                                <span style="height: ${score.score()}%"></span>
                            </div>
                        </div>
                        <time>Δ <c:out value="${score.delta()}"/></time>
                    </article>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </section>
</main>
<script>
    document.getElementById('recalculate').addEventListener('click', async () => {
        const response = await fetch('/api/threats/recalculate', {method: 'POST'});
        if (response.ok) location.reload();
    });
</script>
</body>
</html>
