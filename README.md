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

Commands:

```bash
mvn test
mvn spring-boot:run
```

Local URLs:

- Home: `http://localhost:8080/`
- Health: `http://localhost:8080/health`

