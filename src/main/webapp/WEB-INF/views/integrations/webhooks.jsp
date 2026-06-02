<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Webhooks - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Integracoes</p>
        <h1>Webhooks e Zapier</h1>
        <p class="summary">Configure endpoints por evento com assinatura HMAC, teste manual e historico de entregas.</p>
    </section>

    <section class="settings-panel" aria-label="Criar webhook">
        <form class="form-grid" id="webhook-form">
            <label>
                Nome
                <input name="name" required>
            </label>
            <label>
                URL
                <input name="targetUrl" type="url" required>
            </label>
            <label>
                Segredo HMAC
                <input name="secret" placeholder="gerado automaticamente se vazio">
            </label>
            <label>
                Eventos
                <input name="enabledEvents" value="POST,STORY,ALERT,KEYWORD_ALERT,COMPETITOR_MOVE">
            </label>
            <button class="button button-primary" type="submit">Salvar webhook</button>
        </form>
    </section>

    <section class="feed" aria-label="Webhooks configurados">
        <c:forEach items="${subscriptions}" var="subscription">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${subscription.enabledEvents()}"/></span>
                    <h2><c:out value="${subscription.name()}"/></h2>
                    <p><c:out value="${subscription.targetUrl()}"/></p>
                </div>
                <button class="button" type="button" data-test-webhook="${subscription.id()}">Testar</button>
            </article>
        </c:forEach>
    </section>

    <section class="feed" aria-label="Entregas recentes">
        <c:forEach items="${deliveries}" var="delivery">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${delivery.status()}"/></span>
                    <h2><c:out value="${delivery.eventType()}"/></h2>
                    <p>Tentativas: <c:out value="${delivery.attemptCount()}"/> · Assinatura: <c:out value="${delivery.signature()}"/></p>
                </div>
                <time><c:out value="${delivery.createdAt()}"/></time>
            </article>
        </c:forEach>
    </section>
</main>
<script>
    document.querySelector('#webhook-form').addEventListener('submit', async (event) => {
        event.preventDefault();
        const data = Object.fromEntries(new FormData(event.currentTarget).entries());
        await fetch('/api/webhooks', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(data)
        });
        window.location.reload();
    });

    document.querySelectorAll('[data-test-webhook]').forEach((button) => {
        button.addEventListener('click', async () => {
            await fetch('/api/webhooks/test', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({subscriptionId: Number(button.dataset.testWebhook), eventType: 'ALERT'})
            });
            window.location.reload();
        });
    });
</script>
</body>
</html>
