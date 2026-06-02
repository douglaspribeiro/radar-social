<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Onboarding - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Setup inicial</p>
        <h1>Onboarding guiado</h1>
        <p class="summary">Etapa atual: <c:out value="${progress.step()}"/>. O progresso fica salvo para retomar o setup.</p>
    </section>

    <section class="wizard" aria-label="Wizard de ativacao">
        <ol class="steps">
            <li>Nicho</li>
            <li>Produto</li>
            <li>Sugestoes</li>
            <li>Monitoramento</li>
            <li>Insight</li>
        </ol>

        <div class="settings-panel">
            <dl>
                <div>
                    <dt>Nicho</dt>
                    <dd><c:out value="${empty progress.niche() ? 'Ainda nao informado' : progress.niche()}"/></dd>
                </div>
                <div>
                    <dt>Produto principal</dt>
                    <dd><c:out value="${empty progress.primaryProduct() ? 'Ainda nao informado' : progress.primaryProduct()}"/></dd>
                </div>
                <div>
                    <dt>Status</dt>
                    <dd><c:out value="${progress.completed() ? 'Completo' : 'Em andamento'}"/></dd>
                </div>
            </dl>
        </div>
    </section>

    <section class="feed" aria-label="Concorrentes sugeridos">
        <c:forEach items="${suggestions}" var="suggestion">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${suggestion.network()}"/></span>
                    <h2><c:out value="${suggestion.displayName()}"/></h2>
                    <p>@<c:out value="${suggestion.handle()}"/> - <c:out value="${suggestion.reason()}"/></p>
                </div>
            </article>
        </c:forEach>
    </section>
</main>
</body>
</html>

