# RadarSocial

RadarSocial is a social monitoring and competitive intelligence SaaS focused on competitor profiles, posts, audience signals, and market movements.

## Mobile-First Contract

Every page, dashboard, form, report, and shared view created for RadarSocial must be designed and validated with a mobile-first baseline before it can be considered complete.

Minimum requirements:

- Start from the narrow viewport experience and progressively enhance for tablet and desktop.
- Keep primary actions reachable and visible without depending on hover-only interactions.
- Use readable text, tappable controls, and layouts that do not require horizontal scrolling.
- Validate new screens at representative mobile and desktop widths before closing the task.
- Record any intentional mobile limitation in the related feature spec before merging.

See [docs/mobile-first-contract.md](docs/mobile-first-contract.md) for the full app contract and validation checklist.

## Local Development

Requirements:

- JDK 17
- Maven 3.9+
- MySQL 8+

Commands:

```bash
mvn test
mvn spring-boot:run

## Instagram: vínculo e sincronização

O botão **Vincular conta Instagram** em `/benchmarks/formats` usa OAuth da Meta e sincroniza
o perfil próprio, mídias, stories ainda disponíveis e métricas retornadas pela API. A Meta exige
uma URI HTTPS. Para desenvolvimento local, exponha a porta 8080 com um túnel HTTPS e registre a
URL pública exata, com o caminho `/oauth/instagram/callback`, no App Meta. Defina estas variáveis
somente no seu ambiente local/servidor (nunca no Git):

```bash
export INSTAGRAM_APP_ID='id-do-app-meta'
export INSTAGRAM_APP_SECRET='segredo-do-app-meta'
export INSTAGRAM_TOKEN_ENCRYPTION_KEY="$(openssl rand -base64 32)"
export INSTAGRAM_REDIRECT_URI='https://seu-subdominio.exemplo/oauth/instagram/callback'
```

Use uma conta Instagram profissional autorizada no App Meta. A sincronização também roda a cada
seis horas; altere o cron com `RADARSOCIAL_INSTAGRAM_SYNC_CRON` se necessário.
Inicie o vínculo pela própria URL HTTPS do túnel (por exemplo,
`https://seu-subdominio.exemplo/benchmarks/formats`), e não por `localhost`, para que a sessão OAuth
permaneça no mesmo domínio durante o callback.
```

Docker:

```bash
docker compose up --build
```

The Docker Compose stack starts MySQL 8 and RadarSocial. Defaults:

- App: `http://localhost:8080`
- MySQL: `127.0.0.1:3308`
- Database/user/password: `radar_social` / `radar_social` / `radar_social`

Local URLs:

- Home: `http://localhost:8080/`
- Health: `http://localhost:8080/health`
