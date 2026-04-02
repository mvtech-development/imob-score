ALTER TABLE brokers
    ADD COLUMN IF NOT EXISTS account_type VARCHAR(20);

UPDATE brokers
SET account_type = COALESCE(account_type, 'BROKER');

ALTER TABLE brokers
    ALTER COLUMN account_type SET NOT NULL;

ALTER TABLE brokers
    ADD CONSTRAINT chk_brokers_account_type
        CHECK (account_type IN ('AGENCY', 'BROKER'));
