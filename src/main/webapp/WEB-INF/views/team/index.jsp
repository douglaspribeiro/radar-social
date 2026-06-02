<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Time - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading" aria-labelledby="page-title">
        <p class="eyebrow">Colaboração</p>
        <h1 id="page-title">Workspace do time</h1>
        <p class="summary">Convide membros, discuta alertas ou posts e acompanhe itens atribuídos em um único feed.</p>
    </section>

    <section class="metrics" aria-label="Resumo do workspace">
        <article class="metric">
            <strong><c:out value="${dashboard.members().size()}"/></strong>
            <span>membros</span>
        </article>
        <article class="metric">
            <strong><c:out value="${dashboard.comments().size()}"/></strong>
            <span>comentários</span>
        </article>
        <article class="metric">
            <strong><c:out value="${dashboard.workItems().size()}"/></strong>
            <span>itens</span>
        </article>
    </section>

    <section class="settings-panel" aria-label="Convidar membro">
        <form id="invite-form" class="form-grid">
            <input type="hidden" name="actorMemberId" value="${dashboard.members().get(0).id()}">
            <label>
                <span>Nome</span>
                <input name="displayName" required>
            </label>
            <label>
                <span>E-mail</span>
                <input name="email" type="email" required>
            </label>
            <label>
                <span>Papel</span>
                <select name="role">
                    <option value="MEMBER">Membro</option>
                    <option value="ADMIN">Admin</option>
                </select>
            </label>
            <button class="button button-primary" type="submit">Convidar</button>
        </form>
    </section>

    <section class="feed" aria-label="Membros">
        <c:forEach items="${dashboard.members()}" var="member">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${member.role()}"/></span>
                    <h2><c:out value="${member.displayName()}"/></h2>
                    <p><c:out value="${member.email()}"/></p>
                </div>
            </article>
        </c:forEach>
    </section>

    <section class="settings-panel" aria-label="Criar comentário">
        <form id="comment-form" class="form-grid">
            <input type="hidden" name="authorMemberId" value="${dashboard.members().get(0).id()}">
            <label>
                <span>Âncora</span>
                <select name="anchorType">
                    <option value="ALERT">Alerta</option>
                    <option value="POST">Post</option>
                </select>
            </label>
            <label>
                <span>ID</span>
                <input name="anchorId" type="number" min="1" value="1" required>
            </label>
            <label>
                <span>Thread</span>
                <input name="parentCommentId" type="number" min="1" placeholder="opcional">
            </label>
            <label>
                <span>Comentário</span>
                <input name="body" maxlength="1000" required>
            </label>
            <button class="button button-primary" type="submit">Comentar</button>
        </form>
    </section>

    <section class="settings-panel" aria-label="Criar item">
        <form id="item-form" class="form-grid">
            <input type="hidden" name="actorMemberId" value="${dashboard.members().get(0).id()}">
            <label>
                <span>Âncora</span>
                <select name="anchorType">
                    <option value="ALERT">Alerta</option>
                    <option value="POST">Post</option>
                </select>
            </label>
            <label>
                <span>ID</span>
                <input name="anchorId" type="number" min="1" value="1" required>
            </label>
            <label>
                <span>Responsável</span>
                <select name="assigneeMemberId">
                    <c:forEach items="${dashboard.members()}" var="member">
                        <option value="${member.id()}"><c:out value="${member.displayName()}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label>
                <span>Título</span>
                <input name="title" maxlength="220" required>
            </label>
            <button class="button button-primary" type="submit">Atribuir</button>
        </form>
    </section>

    <section class="feed" aria-label="Itens atribuídos">
        <c:forEach items="${dashboard.workItems()}" var="item">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${item.status()}"/></span>
                    <h2><c:out value="${item.title()}"/></h2>
                    <p><c:out value="${item.anchorType()}"/> #<c:out value="${item.anchorId()}"/> | membro #<c:out value="${item.assigneeMemberId()}"/></p>
                </div>
            </article>
        </c:forEach>
    </section>

    <section class="feed" aria-label="Comentários">
        <c:forEach items="${dashboard.comments()}" var="comment">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${comment.anchorType()}"/></span>
                    <h2>Comentário em #<c:out value="${comment.anchorId()}"/></h2>
                    <p><c:out value="${comment.body()}"/></p>
                </div>
                <time><c:out value="${comment.createdAt()}"/></time>
            </article>
        </c:forEach>
    </section>

    <section class="feed" aria-label="Atividade">
        <c:forEach items="${dashboard.activity()}" var="activity">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${activity.eventType()}"/></span>
                    <h2><c:out value="${activity.description()}"/></h2>
                </div>
                <time><c:out value="${activity.createdAt()}"/></time>
            </article>
        </c:forEach>
    </section>
</main>
<script>
    const jsonForm = (form) => Object.fromEntries(new FormData(form).entries());
    const maybeNumber = (value) => value ? Number(value) : null;
    document.getElementById('invite-form').addEventListener('submit', async (event) => {
        event.preventDefault();
        const data = jsonForm(event.currentTarget);
        const response = await fetch('/api/team/members?actorMemberId=' + data.actorMemberId, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({email: data.email, displayName: data.displayName, role: data.role})
        });
        if (response.ok) location.reload();
    });
    document.getElementById('comment-form').addEventListener('submit', async (event) => {
        event.preventDefault();
        const data = jsonForm(event.currentTarget);
        const response = await fetch('/api/team/comments', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({
                anchorType: data.anchorType,
                anchorId: maybeNumber(data.anchorId),
                parentCommentId: maybeNumber(data.parentCommentId),
                authorMemberId: maybeNumber(data.authorMemberId),
                body: data.body
            })
        });
        if (response.ok) location.reload();
    });
    document.getElementById('item-form').addEventListener('submit', async (event) => {
        event.preventDefault();
        const data = jsonForm(event.currentTarget);
        const response = await fetch('/api/team/items?actorMemberId=' + data.actorMemberId, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({
                anchorType: data.anchorType,
                anchorId: maybeNumber(data.anchorId),
                assigneeMemberId: maybeNumber(data.assigneeMemberId),
                title: data.title
            })
        });
        if (response.ok) location.reload();
    });
</script>
</body>
</html>
