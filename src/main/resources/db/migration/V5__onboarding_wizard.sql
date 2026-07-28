create table onboarding_progress (
    account_id bigint primary key,
    step varchar(40) not null,
    niche varchar(120),
    primary_product varchar(160),
    selected_handles varchar(1000),
    completed boolean not null default false,
    updated_at timestamp not null default current_timestamp
);

create table suggested_competitors (
    id bigint auto_increment primary key,
    niche varchar(120) not null,
    display_name varchar(160) not null,
    handle varchar(120) not null,
    network varchar(40) not null,
    reason varchar(300) not null
);

create table first_insight_jobs (
    account_id bigint primary key,
    due_at timestamp not null,
    status varchar(40) not null,
    created_at timestamp not null default current_timestamp
);

insert into suggested_competitors (niche, display_name, handle, network, reason)
values
    ('beleza', 'Beauty Market Lab', 'beautymarketlab', 'INSTAGRAM', 'Referencia em campanhas de skincare e lancamentos sazonais.'),
    ('beleza', 'Glow Studio', 'glowstudio', 'INSTAGRAM', 'Alto volume de posts com ofertas e provas sociais.'),
    ('moda', 'Urban Drop', 'urbandrop', 'INSTAGRAM', 'Boa base para acompanhar collabs e drops de colecao.'),
    ('moda', 'Fit Review', 'fitreview', 'TIKTOK', 'Conteudo frequente de comparacao e tendencia.'),
    ('educacao', 'Curso Sprint', 'cursosprint', 'INSTAGRAM', 'Campanhas de turma e oferta recorrentes.'),
    ('educacao', 'Aprenda Hub', 'aprendahub', 'LINKEDIN', 'Sinais fortes de hiring, lancamento e reposicionamento.');

