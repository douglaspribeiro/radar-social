<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Acesso protegido - RadarSocial</title>
    <link rel="stylesheet" href="/assets/css/app.css">
</head>
<body>
<main class="shell narrow">
    <section class="page-heading" aria-labelledby="page-title">
        <p class="eyebrow">RadarSocial</p>
        <h1 id="page-title">Painel protegido</h1>
        <p class="summary">Informe a senha recebida para abrir o painel público em modo somente leitura.</p>
    </section>
    <section class="settings-panel">
        <form class="form-grid" method="get" action="/public/p/${token}">
            <label>
                <span>Senha</span>
                <input name="password" type="password" required autofocus>
            </label>
            <button class="button button-primary" type="submit">Acessar painel</button>
        </form>
    </section>
</main>
</body>
</html>
