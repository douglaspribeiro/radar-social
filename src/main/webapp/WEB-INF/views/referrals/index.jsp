<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Indicacoes - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell">
    <section class="page-heading">
        <p class="eyebrow">Indicacoes</p>
        <h1>Programa de referral</h1>
        <p class="summary">Link unico: <strong><c:out value="${link.url()}"/></strong></p>
    </section>

    <section class="metrics">
        <article class="metric">
            <strong><c:out value="${creditMonths}"/></strong>
            <span>meses de credito</span>
        </article>
        <article class="metric">
            <strong><c:out value="${records.size()}"/></strong>
            <span>indicados rastreados</span>
        </article>
    </section>

    <section class="feed">
        <c:forEach items="${records}" var="record">
            <article class="feed-item">
                <div>
                    <span class="tag"><c:out value="${record.status()}"/></span>
                    <h2><c:out value="${record.referredEmail()}"/></h2>
                    <p>Pagamento: <c:out value="${empty record.paymentId() ? 'pendente' : record.paymentId()}"/></p>
                </div>
            </article>
        </c:forEach>
    </section>
</main>
</body>
</html>

