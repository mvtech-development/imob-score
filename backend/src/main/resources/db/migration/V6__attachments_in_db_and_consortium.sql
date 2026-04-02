ALTER TABLE leads
    ADD COLUMN IF NOT EXISTS extracted_consortium VARCHAR(255);

ALTER TABLE lead_attachments
    ADD COLUMN IF NOT EXISTS file_name VARCHAR(255),
    ADD COLUMN IF NOT EXISTS content_type VARCHAR(255),
    ADD COLUMN IF NOT EXISTS file_data BYTEA,
    ADD COLUMN IF NOT EXISTS extracted_consortium VARCHAR(255);
