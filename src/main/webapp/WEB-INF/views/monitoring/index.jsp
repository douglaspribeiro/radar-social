<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Monitoramento - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <%@ include file="/WEB-INF/views/fragments/auth-nav.jsp" %>
    <section class="page-heading" aria-labelledby="page-title">
        <p class="eyebrow">Monitoramento</p>
        <h1 id="page-title">Posts e stories capturados</h1>
        <p class="summary">Publicacoes novas geram resumo, tag de intencao e alerta interno para resposta rapida.</p>
    </section>

    <section class="metrics" aria-label="Resumo de monitoramento">
        <article class="metric">
            <strong><c:out value="${profiles.size()}"/></strong>
            <span>perfis conectados</span>
        </article>
        <article class="metric">
            <strong><c:out value="${alerts.size()}"/></strong>
            <span>alertas recentes</span>
        </article>
        <article class="metric">
            <strong><c:out value="${terms.size()}"/></strong>
            <span>termos monitorados</span>
        </article>
    </section>

    <c:if test="${profileQuota.nearLimit()}">
        <section class="upsell-banner" aria-label="Limite do plano">
            <div>
                <strong>Plano freemium: <c:out value="${profileQuota.used()}"/> de <c:out value="${profileQuota.limit()}"/> perfis</strong>
                <p>Faca upgrade para continuar adicionando concorrentes e manter historico ampliado.</p>
            </div>
            <a class="button button-primary" href="${profileQuota.checkoutUrl()}">Upgrade</a>
        </section>
    </c:if>

    <c:if test="${termQuota.nearLimit()}">
        <section class="upsell-banner" aria-label="Limite de termos">
            <div>
                <strong>Plano freemium: <c:out value="${termQuota.used()}"/> de <c:out value="${termQuota.limit()}"/> termos</strong>
                <p>Faca upgrade para rastrear mais palavras-chave e hashtags do seu nicho.</p>
            </div>
            <a class="button button-primary" href="${termQuota.checkoutUrl()}">Upgrade</a>
        </section>
    </c:if>

    <section class="settings-panel" aria-label="Palavras-chave e hashtags">
        <p class="eyebrow">Sinais tematicos</p>
        <h2>Termos monitorados</h2>

        <form class="form-grid" id="term-form">
            <label>
                Termo
                <input name="term" type="text" placeholder="palavra-chave ou #hashtag" required>
            </label>
            <label>
                Tipo
                <select name="termType">
                    <option value="KEYWORD">Palavra-chave</option>
                    <option value="HASHTAG">Hashtag</option>
                </select>
            </label>
            <label>
                Limiar de pico
                <input name="spikeThreshold" type="number" min="2" value="3">
            </label>
            <button class="button button-primary" type="submit">Adicionar</button>
        </form>

        <div class="actions" aria-label="Termos ativos">
            <c:choose>
                <c:when test="${empty terms}">
                    <span class="tag">Nenhum termo ativo</span>
                </c:when>
                <c:otherwise>
                    <c:forEach items="${terms}" var="term">
                        <span class="tag"><c:out value="${term.term()}"/> · pico <c:out value="${term.spikeThreshold()}"/></span>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </div>
    </section>

    <section class="feed" aria-label="Feed de sinais por termo">
        <c:choose>
            <c:when test="${empty termFeed}">
                <p class="empty-state">Nenhum sinal tematico capturado ainda.</p>
            </c:when>
            <c:otherwise>
                <c:forEach items="${termFeed}" var="item">
                    <article class="feed-item">
                        <div>
                            <span class="tag"><c:out value="${item.termType()}"/></span>
                            <h2><c:out value="${item.term()}"/> · <c:out value="${item.volume()}"/> mencoes</h2>
                            <p>Principal origem: <c:out value="${item.topOrigin()}"/>. Periodo: <c:out value="${item.periodStart()}"/> -> <c:out value="${item.periodEnd()}"/></p>
                        </div>
                    </article>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="feed" aria-label="Alertas de pico por termo">
        <c:forEach items="${termAlerts}" var="alert">
            <article class="feed-item">
                <div>
                    <span class="tag">Pico</span>
                    <h2><c:out value="${alert.title()}"/></h2>
                    <p><c:out value="${alert.message()}"/></p>
                </div>
                <time><c:out value="${alert.createdAt()}"/></time>
            </article>
        </c:forEach>
    </section>

    <section class="feed" aria-label="Timeline de historico de perfil">
        <c:forEach items="${timeline}" var="item">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${item.changeType()}"/></span>
                    <h2>@<c:out value="${item.profileHandle()}"/></h2>
                    <p><c:out value="${item.annotation()}"/>: <c:out value="${item.beforeValue()}"/> -> <c:out value="${item.afterValue()}"/></p>
                </div>
                <time><c:out value="${item.createdAt()}"/></time>
            </article>
        </c:forEach>
    </section>

    <section class="feed" aria-label="Publicacoes recentes">
        <c:choose>
            <c:when test="${empty publications}">
                <p class="empty-state">Nenhuma publicacao capturada ainda.</p>
            </c:when>
            <c:otherwise>
                <c:forEach items="${publications}" var="publication">
                    <article class="feed-item">
                        <div>
                            <span class="tag"><c:out value="${publication.intentTag()}"/></span>
                            <h2><c:out value="${publication.type()}"/> capturado</h2>
                            <p><c:out value="${publication.summary()}"/></p>
                        </div>
                        <time><c:out value="${publication.publishedAt()}"/></time>
                    </article>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </section>
</main>
<script>
    const termForm = document.querySelector('#term-form');
    if (termForm) {
        termForm.addEventListener('submit', async (event) => {
            event.preventDefault();
            const formData = new FormData(termForm);
            await fetch('/api/terms', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({
                    term: formData.get('term'),
                    termType: formData.get('termType'),
                    spikeThreshold: Number(formData.get('spikeThreshold') || 3)
                })
            });
            window.location.reload();
        });
    }
</script>
</body>
</html>
