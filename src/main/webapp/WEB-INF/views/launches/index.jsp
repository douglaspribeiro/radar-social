<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Lancamentos - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Tempo real</p>
        <h1>Lancamentos detectados</h1>
        <p class="summary">Timeline de sinais de alta urgencia com feedback para refinar deteccoes futuras.</p>
    </section>

    <section class="feed">
        <c:forEach items="${launches}" var="launch">
            <article class="feed-item">
                <div>
                    <span class="tag">urgencia <c:out value="${launch.urgencyScore()}"/></span>
                    <h2>Sinal: <c:out value="${launch.matchedSignal()}"/></h2>
                    <p>Publicacao #<c:out value="${launch.publicationId()}"/> - feedback: <c:out value="${empty launch.feedback() ? 'pendente' : launch.feedback()}"/></p>
                </div>
                <time><c:out value="${launch.detectedAt()}"/></time>
            </article>
        </c:forEach>
    </section>
</main>
</body>
</html>

