UPDATE outbox
SET idempotency_key = id::TEXT
WHERE idempotency_key IS NULL;

ALTER TABLE outbox
ALTER COLUMN idempotency_key SET NOT NULL;