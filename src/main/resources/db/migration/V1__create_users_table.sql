create table users (
	id uuid primary key,
	name varchar(255) not null,
	age integer not null,
	created_at timestamp with time zone not null,
	updated_at timestamp with time zone not null
);