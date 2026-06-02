<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Demanda - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Comentarios</p>
        <h1>Analise de demanda</h1>
        <p class="summary">Classificacao de comentarios por demanda, elogio, reclamacao, duvida e compra.</p>
    </section>

    <section class="metrics">
        <c:forEach items="${ranking}" var="item">
            <article class="metric">
                <strong><c:out value="${item.mentions()}"/></strong>
                <span><c:out value="${item.demandTerm()}"/></span>
            </article>
        </c:forEach>
    </section>

    <section class="feed">
        <c:forEach items="${comments}" var="comment">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${comment.category()}"/></span>
                    <h2>@<c:out value="${comment.authorHandle()}"/></h2>
                    <p><c:out value="${comment.text()}"/></p>
                </div>
            </article>
        </c:forEach>
    </section>
</main>
</body>
</html>

