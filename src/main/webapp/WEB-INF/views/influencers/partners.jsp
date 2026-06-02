<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Influenciadores Parceiros - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Creator intelligence</p>
        <h1>Influenciadores dos concorrentes</h1>
        <p class="summary">Mapa de creators citados, marcados ou associados aos perfis monitorados, com alcance estimado e engajamento médio.</p>
    </section>

    <section class="settings-panel" aria-label="Filtros">
        <form class="form-grid" method="get" action="/influencers/partners">
            <label>
                Concorrente
                <input name="competitorHandle" value="${competitorHandle}" placeholder="todos ou @concorrente">
            </label>
            <label>
                Período
                <select name="periodDays">
                    <option value="7" ${periodDays == 7 ? 'selected' : ''}>7 dias</option>
                    <option value="30" ${periodDays == 30 ? 'selected' : ''}>30 dias</option>
                    <option value="90" ${periodDays == 90 ? 'selected' : ''}>90 dias</option>
                </select>
            </label>
            <button class="button button-primary" type="submit">Aplicar filtros</button>
        </form>
    </section>

    <section class="feed" aria-label="Grafo de rede">
        <article class="feed-item">
            <div>
                <span class="tag">Grafo</span>
                <h2>Concorrente → influenciadores associados</h2>
                <div class="network-graph">
                    <c:forEach items="${report.edges()}" var="edge">
                        <div class="network-edge">
                            <span><c:out value="${edge.source().replace('competitor:', '@')}"/></span>
                            <strong><c:out value="${edge.mentions()}"/> sinais</strong>
                            <span><c:out value="${edge.target().replace('influencer:', '@')}"/></span>
                        </div>
                    </c:forEach>
                    <c:if test="${empty report.edges()}">
                        <p class="empty-state">Nenhuma associação detectada neste período.</p>
                    </c:if>
                </div>
            </div>
        </article>
    </section>

    <section class="feed" aria-label="Ranking de influenciadores">
        <c:forEach items="${report.items()}" var="item">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${item.network()}"/></span>
                    <h2>@<c:out value="${item.influencerHandle()}"/> ligado a @<c:out value="${item.competitorHandle()}"/></h2>
                    <p>
                        <c:out value="${item.mentions()}"/> menções ·
                        <c:out value="${item.taggedPosts()}"/> tags ·
                        alcance estimado <c:out value="${item.estimatedReach()}"/>
                    </p>
                    <dl class="compact-stats">
                        <div>
                            <dt>Seguidores</dt>
                            <dd><c:out value="${item.followerCount()}"/></dd>
                        </div>
                        <div>
                            <dt>Engajamento médio</dt>
                            <dd><c:out value="${item.averageEngagementRate()}"/></dd>
                        </div>
                        <div>
                            <dt>Score</dt>
                            <dd><c:out value="${item.partnerScore()}"/></dd>
                        </div>
                    </dl>
                </div>
            </article>
        </c:forEach>
        <c:if test="${empty report.items()}">
            <p class="empty-state">Nenhum influenciador parceiro encontrado para os filtros selecionados.</p>
        </c:if>
    </section>

    <section class="feed" aria-label="Menções recentes">
        <c:forEach items="${recentMentions}" var="mention">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${mention.mentionType()}"/></span>
                    <h2>@<c:out value="${mention.competitorHandle()}"/> → @<c:out value="${mention.influencerHandle()}"/></h2>
                    <p>Publicação #<c:out value="${mention.publicationId()}"/> · alcance <c:out value="${mention.estimatedReach()}"/> · engajamento <c:out value="${mention.engagementRate()}"/></p>
                </div>
                <time><c:out value="${mention.mentionedAt()}"/></time>
            </article>
        </c:forEach>
    </section>
</main>
</body>
</html>
