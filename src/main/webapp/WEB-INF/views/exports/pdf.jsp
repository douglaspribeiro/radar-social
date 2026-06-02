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
        <p class="summary">Gere arquivos assincronos com sumario, grafico textual e insights prontos para apresentacao.</p>
    </section>

    <section class="feed">
        <c:forEach items="${jobs}" var="job">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${job.status()}"/></span>
                    <h2><c:out value="${job.title()}"/></h2>
                    <p><c:out value="${empty job.filePath() ? 'Aguardando geracao' : job.filePath()}"/></p>
                </div>
            </article>
        </c:forEach>
    </section>
</main>
</body>
</html>

