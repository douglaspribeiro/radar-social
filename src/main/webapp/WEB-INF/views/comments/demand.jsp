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
        <p class="summary">Classificacao de comentarios por demanda, sentimento, idioma e temas negativos recorrentes.</p>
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
        <c:forEach items="${sentimentDistribution}" var="item">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${item.sentiment()}"/></span>
                    <h2>@<c:out value="${item.profileHandle()}"/></h2>
                    <p><c:out value="${item.total()}"/> comentarios nos ultimos 30 dias.</p>
                </div>
            </article>
        </c:forEach>
    </section>

    <section class="feed">
        <c:forEach items="${negativeThemes}" var="theme">
            <article class="feed-item">
                <div>
                    <span class="tag">NEGATIVE</span>
                    <h2><c:out value="${theme.theme()}"/> em @<c:out value="${theme.profileHandle()}"/></h2>
                    <p><c:out value="${theme.mentions()}"/> mencoes. Exemplo: <c:out value="${theme.example()}"/></p>
                </div>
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
                    <dl class="compact-stats">
                        <div>
                            <dt>Sentimento</dt>
                            <dd><c:out value="${comment.sentiment()}"/> (<c:out value="${comment.sentimentScore()}"/>)</dd>
                        </div>
                        <div>
                            <dt>Idioma</dt>
                            <dd><c:out value="${comment.sentimentLanguage()}"/></dd>
                        </div>
                        <div>
                            <dt>Tema negativo</dt>
                            <dd><c:out value="${comment.negativeTheme()}"/></dd>
                        </div>
                    </dl>
                </div>
            </article>
        </c:forEach>
    </section>
</main>
</body>
</html>
