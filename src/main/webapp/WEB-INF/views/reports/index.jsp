<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Relatorios - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Relatorio semanal</p>
        <h1>Digest executivo por e-mail</h1>
        <p class="summary">Envio configurado para <c:out value="${preference.sendDay()}"/> as <c:out value="${preference.sendTime()}"/>.</p>
    </section>

    <section class="settings-panel" aria-label="Preferencias atuais">
        <dl>
            <div>
                <dt>E-mail</dt>
                <dd><c:out value="${preference.email()}"/></dd>
            </div>
            <div>
                <dt>Fuso</dt>
                <dd><c:out value="${preference.timezone()}"/></dd>
            </div>
            <div>
                <dt>Status</dt>
                <dd><c:out value="${preference.subscribed() ? 'Ativo' : 'Cancelado'}"/></dd>
            </div>
        </dl>
    </section>
</main>
</body>
</html>

