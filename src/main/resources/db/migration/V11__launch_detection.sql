create table launch_signals (
    id bigint auto_increment primary key,
    niche varchar(120) not null,
    signal_text varchar(120) not null,
    weight int not null
);

create table launch_detections (
    id bigint auto_increment primary key,
    publication_id bigint not null unique,
    profile_id bigint not null,
    matched_signal varchar(160) not null,
    urgency_score int not null,
    feedback varchar(40),
    detected_at timestamp not null default current_timestamp,
    constraint fk_launch_detections_publication
        foreign key (publication_id) references social_publications(id),
    constraint fk_launch_detections_profile
        foreign key (profile_id) references monitored_profiles(id)
);

insert into launch_signals (niche, signal_text, weight)
values
    ('geral', 'chegou', 80),
    ('geral', 'disponivel', 75),
    ('geral', 'novidade', 70),
    ('geral', 'pre venda', 90),
    ('geral', 'checkout', 95),
    ('geral', 'estreia', 80);
