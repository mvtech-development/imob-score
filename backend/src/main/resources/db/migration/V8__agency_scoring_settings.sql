ALTER TABLE agencies
    ADD COLUMN IF NOT EXISTS financing_annual_interest_rate NUMERIC(7,6) NOT NULL DEFAULT 0.12,
    ADD COLUMN IF NOT EXISTS serasa_low_score_threshold INTEGER NOT NULL DEFAULT 400;
