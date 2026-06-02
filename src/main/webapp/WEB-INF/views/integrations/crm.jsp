<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>CRM - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Integracoes</p>
        <h1>HubSpot e Pipedrive</h1>
        <p class="summary">Conecte CRMs, associe perfis monitorados a contatos, empresas ou deals e envie sinais como atividades de timeline.</p>
    </section>

    <section class="settings-panel" aria-label="Conectar CRM">
        <form class="form-grid" id="crm-form">
            <label>
                Provedor
                <select name="provider">
                    <c:forEach items="${providers}" var="provider">
                        <option value="${provider}"><c:out value="${provider}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label>
                Nome
                <input name="name" required placeholder="HubSpot Vendas">
            </label>
            <label>
                Access token
                <input name="accessToken" required>
            </label>
            <label>
                API base URL
                <input name="apiBaseUrl" placeholder="padrao do provedor">
            </label>
            <button class="button button-primary" type="submit">Salvar CRM</button>
        </form>
    </section>

    <section class="settings-panel" aria-label="Mapear perfil">
        <form class="form-grid" id="mapping-form">
            <label>
                Perfil monitorado
                <select name="profileId" required>
                    <c:forEach items="${profiles}" var="profile">
                        <option value="${profile.id()}">@<c:out value="${profile.handle()}"/> · <c:out value="${profile.network()}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label>
                CRM
                <select name="provider">
                    <c:forEach items="${providers}" var="provider">
                        <option value="${provider}"><c:out value="${provider}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label>
                Objeto
                <select name="objectType">
                    <c:forEach items="${objectTypes}" var="objectType">
                        <option value="${objectType}"><c:out value="${objectType}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label>
                ID externo
                <input name="externalObjectId" required>
            </label>
            <label>
                Nome no CRM
                <input name="externalObjectName" required>
            </label>
            <button class="button button-primary" type="submit">Salvar mapeamento</button>
        </form>
    </section>

    <section class="feed" aria-label="CRMs conectados">
        <c:forEach items="${integrations}" var="integration">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${integration.provider()}"/></span>
                    <h2><c:out value="${integration.name()}"/></h2>
                    <p><c:out value="${integration.apiBaseUrl()}"/> · ativo: <c:out value="${integration.active()}"/></p>
                </div>
                <time><c:out value="${integration.createdAt()}"/></time>
            </article>
        </c:forEach>
    </section>

    <section class="feed" aria-label="Mapeamentos">
        <c:forEach items="${mappings}" var="mapping">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${mapping.provider()}"/> · <c:out value="${mapping.objectType()}"/></span>
                    <h2><c:out value="${mapping.externalObjectName()}"/></h2>
                    <p>Perfil #<c:out value="${mapping.profileId()}"/> · objeto <c:out value="${mapping.externalObjectId()}"/></p>
                </div>
                <button class="button" type="button" data-push-profile="${mapping.profileId()}">Enviar teste</button>
            </article>
        </c:forEach>
    </section>

    <section class="feed" aria-label="Atividades sincronizadas">
        <c:forEach items="${activities}" var="activity">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${activity.status()}"/> · <c:out value="${activity.provider()}"/></span>
                    <h2><c:out value="${activity.title()}"/></h2>
                    <p><c:out value="${activity.body()}"/></p>
                </div>
                <time><c:out value="${activity.syncedAt()}"/></time>
            </article>
        </c:forEach>
    </section>
</main>
<script>
    const submitJson = (formId, url) => {
        document.getElementById(formId).addEventListener('submit', async (event) => {
            event.preventDefault();
            const data = Object.fromEntries(new FormData(event.currentTarget).entries());
            if (data.profileId) data.profileId = Number(data.profileId);
            await fetch(url, {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify(data)
            });
            window.location.reload();
        });
    };

    submitJson('crm-form', '/api/integrations/crm');
    submitJson('mapping-form', '/api/integrations/crm/mappings');

    document.querySelectorAll('[data-push-profile]').forEach((button) => {
        button.addEventListener('click', async () => {
            await fetch('/api/integrations/crm/push', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({
                    profileId: Number(button.dataset.pushProfile),
                    eventType: 'MANUAL_TEST',
                    title: 'Teste RadarSocial',
                    body: 'Atividade manual enviada para validar o mapeamento CRM.'
                })
            });
            window.location.reload();
        });
    });
</script>
</body>
</html>
