<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Timeline Estratégica - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Estratégia competitiva</p>
        <h1>Linha do tempo do concorrente</h1>
        <p class="summary">Histórico mensal de movimentos estratégicos com comparação de períodos, picos de atividade e exportação de relatório.</p>
    </section>

    <section class="settings-panel" aria-label="Filtros da timeline">
        <form class="form-grid" method="get" action="/strategy/timeline">
            <label>
                Perfil
                <input name="profileHandle" value="${report.profileHandle()}" placeholder="todos ou @concorrente">
            </label>
            <label>
                Sinal
                <select name="signalType">
                    <option value="">Todos</option>
                    <c:forEach items="${signalTypes}" var="type">
                        <option value="${type}" ${selectedSignalType == type.name() ? 'selected' : ''}><c:out value="${type}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label>
                Histórico
                <select name="periodDays">
                    <option value="30" ${report.periodDays() == 30 ? 'selected' : ''}>30 dias</option>
                    <option value="90" ${report.periodDays() == 90 ? 'selected' : ''}>90 dias</option>
                    <option value="180" ${report.periodDays() == 180 ? 'selected' : ''}>180 dias</option>
                    <option value="365" ${report.periodDays() == 365 ? 'selected' : ''}>365 dias</option>
                </select>
            </label>
            <button class="button button-primary" type="submit">Aplicar filtros</button>
        </form>
        <p class="summary">Retenção disponível no plano atual: <c:out value="${report.retentionDays()}"/> dias.</p>
    </section>

    <section class="metrics" aria-label="Comparação de períodos">
        <article class="metric">
            <strong><c:out value="${report.comparison().firstTotal()}"/></strong>
            <span><c:out value="${report.comparison().firstStart()}"/> a <c:out value="${report.comparison().firstEnd()}"/></span>
        </article>
        <article class="metric">
            <strong><c:out value="${report.comparison().secondTotal()}"/></strong>
            <span><c:out value="${report.comparison().secondStart()}"/> a <c:out value="${report.comparison().secondEnd()}"/></span>
        </article>
    </section>

    <section class="feed" aria-label="Deltas por tipo de sinal">
        <c:forEach items="${report.comparison().items()}" var="item">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${item.signalType()}"/></span>
                    <h2>Delta <c:out value="${item.delta()}"/></h2>
                    <p>Período atual: <c:out value="${item.firstPeriodCount()}"/> · período anterior: <c:out value="${item.secondPeriodCount()}"/></p>
                </div>
            </article>
        </c:forEach>
    </section>

    <section class="feed" aria-label="Eventos significativos">
        <c:forEach items="${report.highlights()}" var="item">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${item.signalType()}"/></span>
                    <h2><c:out value="${item.title()}"/></h2>
                    <p><c:out value="${item.description()}"/></p>
                </div>
                <time><c:out value="${item.occurredAt()}"/></time>
            </article>
        </c:forEach>
        <c:if test="${empty report.highlights()}">
            <p class="empty-state">Nenhum pico ou evento significativo detectado neste filtro.</p>
        </c:if>
    </section>

    <section class="feed" aria-label="Timeline mensal">
        <c:forEach items="${report.months()}" var="month">
            <article class="feed-item">
                <div>
                    <span class="tag">${month.activityPeak() ? 'Pico' : 'Mês'}</span>
                    <h2><c:out value="${month.month()}"/> · <c:out value="${month.totalEvents()}"/> eventos</h2>
                    <div class="timeline-list">
                        <c:forEach items="${month.items()}" var="item">
                            <div class="timeline-entry">
                                <strong><c:out value="${item.signalType()}"/> · @<c:out value="${item.profileHandle()}"/></strong>
                                <span><c:out value="${item.title()}"/></span>
                                <p><c:out value="${item.description()}"/></p>
                            </div>
                        </c:forEach>
                    </div>
                </div>
            </article>
        </c:forEach>
        <c:if test="${empty report.months()}">
            <p class="empty-state">Nenhum evento estratégico encontrado para o filtro selecionado.</p>
        </c:if>
    </section>

    <section class="feed" aria-label="Exportações recentes">
        <article class="feed-item">
            <div>
                <span class="tag">Exportação</span>
                <h2>Relatórios de evolução estratégica</h2>
                <form method="post" action="/api/strategy/timeline/export" class="form-grid">
                    <input type="hidden" name="profileHandle" value="${report.profileHandle()}">
                    <input type="hidden" name="signalType" value="${report.signalType()}">
                    <input type="hidden" name="periodDays" value="${report.periodDays()}">
                    <button class="button button-primary" type="submit">Gerar relatório</button>
                </form>
            </div>
        </article>
        <c:forEach items="${exports}" var="export">
            <article class="feed-item">
                <div>
                    <h2><a href="/strategy/timeline/exports/${export.id()}"><c:out value="${export.title()}"/></a></h2>
                    <p><c:out value="${export.periodStart()}"/> a <c:out value="${export.periodEnd()}"/></p>
                </div>
                <time><c:out value="${export.createdAt()}"/></time>
            </article>
        </c:forEach>
    </section>
</main>
</body>
</html>
