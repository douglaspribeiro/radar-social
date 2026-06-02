<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Anuncios pagos - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Paid media</p>
        <h1>Anuncios pagos de concorrentes</h1>
        <p class="summary">Criativos ativos capturados de Meta Ads Library e Google Ads Transparency Center.</p>
    </section>

    <section class="settings-panel" aria-label="Sincronizar anuncio">
        <form class="form-grid" id="ad-form">
            <label>
                Perfil
                <input name="profileHandle" required>
            </label>
            <label>
                Fonte
                <select name="source">
                    <option value="META">Meta</option>
                    <option value="GOOGLE">Google</option>
                </select>
            </label>
            <label>
                ID externo
                <input name="externalId" required>
            </label>
            <label>
                Titulo
                <input name="headline" required>
            </label>
            <label>
                Texto
                <input name="body" required>
            </label>
            <label>
                Formato
                <select name="format">
                    <option value="IMAGE">Imagem</option>
                    <option value="VIDEO">Video</option>
                    <option value="CAROUSEL">Carrossel</option>
                    <option value="SEARCH">Busca</option>
                </select>
            </label>
            <button class="button button-primary" type="submit">Adicionar anuncio</button>
        </form>
    </section>

    <section class="feed" aria-label="Alertas de anuncios">
        <c:forEach items="${alerts}" var="alert">
            <article class="feed-item">
                <div>
                    <span class="tag">ALERTA</span>
                    <h2><c:out value="${alert.title()}"/></h2>
                    <p><c:out value="${alert.message()}"/></p>
                </div>
                <time><c:out value="${alert.createdAt()}"/></time>
            </article>
        </c:forEach>
    </section>

    <section class="feed" aria-label="Galeria de criativos">
        <c:forEach items="${ads}" var="ad">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${ad.source()}"/> · <c:out value="${ad.format()}"/></span>
                    <h2><c:out value="${ad.headline()}"/></h2>
                    <p><c:out value="${ad.body()}"/></p>
                    <dl class="compact-stats">
                        <div>
                            <dt>CTA</dt>
                            <dd><c:out value="${ad.callToAction()}"/></dd>
                        </div>
                        <div>
                            <dt>Oferta</dt>
                            <dd><c:out value="${ad.offer()}"/></dd>
                        </div>
                        <div>
                            <dt>Segmentacao</dt>
                            <dd><c:out value="${ad.visibleTargeting()}"/></dd>
                        </div>
                    </dl>
                </div>
                <time><c:out value="${ad.firstSeenAt()}"/></time>
            </article>
        </c:forEach>
    </section>
</main>
<script>
    document.querySelector('#ad-form').addEventListener('submit', async (event) => {
        event.preventDefault();
        const form = Object.fromEntries(new FormData(event.currentTarget).entries());
        await fetch('/api/ads', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({
                ...form,
                network: form.source === 'GOOGLE' ? 'GOOGLE' : 'FACEBOOK',
                callToAction: 'Saiba mais',
                visibleTargeting: 'Segmentacao visivel na biblioteca'
            })
        });
        window.location.reload();
    });
</script>
</body>
</html>
