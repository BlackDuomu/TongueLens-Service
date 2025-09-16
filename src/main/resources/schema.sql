create table if not exists users
(
    id             bigserial primary key,
    username       varchar(64) not null,
    password_hash  varchar(100) not null,
    role           varchar(32) not null,
    status         varchar(32) not null,
    created_at     timestamp    not null default now()
    );
create unique index if not exists uk_users_username on users(username);
