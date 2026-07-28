create table workspace_members (
    id bigint auto_increment primary key,
    account_id bigint not null,
    email varchar(180) not null,
    display_name varchar(160) not null,
    role varchar(40) not null,
    invited_at timestamp not null default current_timestamp,
    joined_at timestamp,
    unique (account_id, email)
);

create table collaboration_comments (
    id bigint auto_increment primary key,
    account_id bigint not null,
    anchor_type varchar(40) not null,
    anchor_id bigint not null,
    parent_comment_id bigint references collaboration_comments(id),
    author_member_id bigint not null references workspace_members(id),
    body varchar(1000) not null,
    created_at timestamp not null default current_timestamp
);

create table collaborative_work_items (
    id bigint auto_increment primary key,
    account_id bigint not null,
    anchor_type varchar(40) not null,
    anchor_id bigint not null,
    assignee_member_id bigint not null references workspace_members(id),
    title varchar(220) not null,
    status varchar(40) not null,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp
);

create table workspace_activity (
    id bigint auto_increment primary key,
    account_id bigint not null,
    actor_member_id bigint not null references workspace_members(id),
    event_type varchar(60) not null,
    description varchar(500) not null,
    created_at timestamp not null default current_timestamp
);

create index idx_collaboration_comments_anchor
    on collaboration_comments (account_id, anchor_type, anchor_id, created_at desc);

create index idx_collaborative_work_items_status
    on collaborative_work_items (account_id, status, updated_at desc);

create index idx_workspace_activity_account_created
    on workspace_activity (account_id, created_at desc);
