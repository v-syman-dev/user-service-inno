--liquibase formatted sql
--changeset vladislav:1

-- Sequences
create sequence if not exists user_sequence start with 1 increment by 50;
create sequence if not exists card_sequence start with 1 increment by 50;

-- Tables
create table if not exists users (
    id bigint not null,
    name varchar(255) not null,
    surname varchar(255) not null,
    birth_date date not null,
    email varchar(255) not null,
    is_active boolean not null default true,
    created_at timestamp without time zone,
    updated_at timestamp without time zone,
    primary key (id)
);

create table if not exists cards (
    id bigint not null,
    user_id bigint,
    number bigint not null,
    holder varchar(255) not null,
    expiration_date date not null,
    is_active boolean not null default true,
    created_at timestamp without time zone,
    updated_at timestamp without time zone,
    primary key (id)
);

-- Indexes
create index if not exists idx_user_full_name on users (surname, name);
create index if not exists idx_card_user_id on cards (user_id);
create index if not exists idx_card_number on cards (number);

-- Foreign Keys
alter table if exists cards 
    add constraint FK_card_user 
    foreign key (user_id) references users (id) 
    on delete cascade;
