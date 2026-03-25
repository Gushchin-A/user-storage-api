create table users (
	id uuid primary key,
	name text not null,
	age integer not null,
	created_at timestamp with time zone not null,
	updated_at timestamp with time zone not null,
	is_deleted boolean not null default false
);