ALTER TABLE outbox
ADD COLUMN idempotency_key TEXT;

ALTER TABLE outbox
ADD CONSTRAINT uq_outbox_type_key
UNIQUE (type, idempotency_key);