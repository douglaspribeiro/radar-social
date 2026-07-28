# RadarSocial — Contexto para Agentes

## Produto

RadarSocial é um SaaS de inteligência competitiva e de conteúdo para Instagram. Ele monitora perfis sociais, posts, stories, comentários, engajamento e sinais de mercado para ajudar marcas a entender concorrentes e melhorar a própria estratégia de conteúdo.

O produto está em fase de ideação. O roadmap estratégico está em `/home/dribeiro/meudev/work-p/roadmap/produtos/radar-social/`; trate-o como a fonte de verdade para escopo e prioridade, mas altere-o somente quando a tarefa pedir documentação de roadmap.

## Princípios de produto

- Entregar recomendações acionáveis, não apenas dados ou métricas isoladas.
- Diferenciar sinais de concorrentes de dados do perfil próprio.
- Não assumir que engajamento é a meta principal: toda recomendação deve respeitar o objetivo de negócio do perfil.
- Manter o usuário no controle: sugestões de IA são editáveis e não publicam conteúdo automaticamente na primeira versão.

## Assistente de conteúdo por IA

O assistente analisará o perfil próprio do Instagram e poderá sugerir melhorias, ideias de posts, roteiros, legendas/descrições, CTAs, hashtags e variações de tom.

Cada perfil deve ter um **Briefing do Perfil**, usado como contexto obrigatório para as análises e gerações:

- assunto/nicho, marca e proposta de valor;
- meta principal do perfil;
- oferta e destino de conversão (produto, URL, canal ou CTA prioritário);
- público-alvo, dores e interesses;
- tom de voz, posicionamento e termos a evitar;
- pilares editoriais, frequência e restrições legais ou comerciais.

Exemplo: se a meta de um perfil é direcionar pessoas ao site para comprar dietas, a IA deve priorizar ideias, roteiros e CTAs que criem intenção de clique para esse destino, e não otimizar somente por curtidas.

## Créditos de IA

Gerações de IA consomem créditos da conta. Qualquer implementação deve:

- mostrar custo e saldo antes da confirmação;
- impedir a geração sem saldo suficiente;
- debitar uma única vez por geração concluída, de modo idempotente;
- registrar tipo de geração, data, custo e resultado;
- estornar automaticamente falhas que não produzirem resultado;
- aplicar limites de uso e proteção contra abuso.

## Convenções de trabalho

- Preserve alterações existentes do usuário e evite escopo além do pedido.
- Antes de implementar, procure padrões já existentes no repositório e siga-os.
- Para mudanças de produto, atualize ou consulte primeiro a spec correspondente no roadmap quando aplicável.
- Não coloque segredos, tokens, dados pessoais ou credenciais em arquivos, logs ou documentação.
- Valide mudanças com os testes ou checagens relevantes antes de finalizar.
