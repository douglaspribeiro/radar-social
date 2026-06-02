<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>White-Label - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Agencias</p>
        <h1><c:out value="${agency.agencyName()}"/></h1>
        <p class="summary">Gerencie marca, subcontas de clientes, permissoes e faturamento consolidado por uso.</p>
    </section>

    <section class="settings-panel" aria-label="Marca white-label">
        <form id="branding-form" class="form-grid">
            <label>
                Nome da agência
                <input name="agencyName" required value="${agency.agencyName()}">
            </label>
            <label>
                Slug
                <input name="slug" required value="${agency.slug()}">
            </label>
            <label>
                Logo URL
                <input name="logoUrl" value="${agency.logoUrl()}">
            </label>
            <label>
                Cor primária
                <input name="primaryColor" required value="${agency.primaryColor()}">
            </label>
            <label>
                Domínio CNAME
                <input name="cnameDomain" value="${agency.cnameDomain()}">
            </label>
            <button class="button button-primary" type="submit">Salvar marca</button>
        </form>
    </section>

    <section class="settings-panel" aria-label="Criar subconta">
        <form id="client-form" class="form-grid">
            <label>
                Cliente
                <input name="clientName" required>
            </label>
            <label>
                E-mail financeiro
                <input name="contactEmail" type="email" required>
            </label>
            <label>
                Permissão padrão
                <select name="permissionLevel">
                    <c:forEach items="${permissions}" var="permission">
                        <option value="${permission}"><c:out value="${permission}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label>
                Mensalidade em centavos
                <input name="monthlyFeeCents" type="number" min="0" value="0">
            </label>
            <button class="button button-primary" type="submit">Criar subconta</button>
        </form>
    </section>

    <section class="settings-panel" aria-label="Permissões e perfis">
        <form id="member-form" class="form-grid">
            <label>
                Subconta
                <select name="clientAccountId" required>
                    <c:forEach items="${clients}" var="client">
                        <option value="${client.id()}"><c:out value="${client.clientName()}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label>
                Nome
                <input name="displayName" required>
            </label>
            <label>
                E-mail
                <input name="email" type="email" required>
            </label>
            <label>
                Permissão
                <select name="permissionLevel">
                    <c:forEach items="${permissions}" var="permission">
                        <option value="${permission}"><c:out value="${permission}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label class="check-row">
                <input name="canManageProfiles" type="checkbox" value="true">
                Pode gerenciar perfis
            </label>
            <label class="check-row">
                <input name="canExportReports" type="checkbox" value="true">
                Pode exportar relatórios
            </label>
            <button class="button button-primary" type="submit">Adicionar membro</button>
        </form>
        <form id="profile-form" class="form-grid">
            <label>
                Subconta
                <select name="clientAccountId" required>
                    <c:forEach items="${clients}" var="client">
                        <option value="${client.id()}"><c:out value="${client.clientName()}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label>
                Nome do perfil
                <input name="displayName" required>
            </label>
            <label>
                Handle
                <input name="handle" required>
            </label>
            <label>
                Rede
                <select name="network">
                    <c:forEach items="${networks}" var="network">
                        <option value="${network}"><c:out value="${network}"/></option>
                    </c:forEach>
                </select>
            </label>
            <button class="button button-primary" type="submit">Adicionar perfil isolado</button>
        </form>
    </section>

    <section class="metrics" aria-label="Resumo financeiro">
        <article class="metric">
            <strong><c:out value="${clients.size()}"/></strong>
            <span>subcontas ativas</span>
        </article>
        <article class="metric">
            <strong>R$ <c:out value="${totalMonthlyFeeCents / 100}"/></strong>
            <span>receita mensal consolidada</span>
        </article>
    </section>

    <section class="feed" aria-label="Relatório de uso">
        <c:forEach items="${usage}" var="item">
            <article class="feed-item">
                <div>
                    <span class="tag">account <c:out value="${item.client().accountId()}"/></span>
                    <h2><c:out value="${item.client().clientName()}"/></h2>
                    <p>
                        Perfis: <c:out value="${item.profileCount()}"/> ·
                        Posts: <c:out value="${item.publicationCount()}"/> ·
                        Alertas: <c:out value="${item.alertCount()}"/> ·
                        PDFs: <c:out value="${item.exportCount()}"/> ·
                        CRM: <c:out value="${item.crmActivityCount()}"/>
                    </p>
                </div>
                <strong>R$ <c:out value="${item.monthlyFeeCents() / 100}"/></strong>
            </article>
        </c:forEach>
    </section>

    <section class="feed" aria-label="Membros de clientes">
        <c:forEach items="${members}" var="member">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${member.permissionLevel()}"/></span>
                    <h2><c:out value="${member.displayName()}"/></h2>
                    <p><c:out value="${member.email()}"/> · perfis: <c:out value="${member.canManageProfiles()}"/> · exports: <c:out value="${member.canExportReports()}"/></p>
                </div>
                <time><c:out value="${member.createdAt()}"/></time>
            </article>
        </c:forEach>
    </section>
</main>
<script>
    const submitJson = (formId, url) => {
        document.getElementById(formId).addEventListener('submit', async (event) => {
            event.preventDefault();
            const data = Object.fromEntries(new FormData(event.currentTarget).entries());
            if (data.clientAccountId) data.clientAccountId = Number(data.clientAccountId);
            if (data.monthlyFeeCents) data.monthlyFeeCents = Number(data.monthlyFeeCents);
            data.canManageProfiles = data.canManageProfiles === 'true';
            data.canExportReports = data.canExportReports === 'true';
            await fetch(url, {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify(data)
            });
            window.location.reload();
        });
    };

    submitJson('branding-form', '/api/agency/white-label/branding');
    submitJson('client-form', '/api/agency/white-label/clients');
    submitJson('member-form', '/api/agency/white-label/members');
    submitJson('profile-form', '/api/agency/white-label/profiles');
</script>
</body>
</html>
