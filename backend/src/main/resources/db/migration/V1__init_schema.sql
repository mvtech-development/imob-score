CREATE TABLE IF NOT EXISTS agencies (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS brokers (
    id BIGSERIAL PRIMARY KEY,
    agency_id BIGINT NOT NULL REFERENCES agencies(id),
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS qualification_links (
    id BIGSERIAL PRIMARY KEY,
    slug VARCHAR(255) NOT NULL UNIQUE,
    agency_id BIGINT NOT NULL REFERENCES agencies(id),
    broker_id BIGINT NOT NULL REFERENCES brokers(id),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS leads (
    id BIGSERIAL PRIMARY KEY,
    agency_id BIGINT NOT NULL REFERENCES agencies(id),
    broker_id BIGINT NOT NULL REFERENCES brokers(id),
    name VARCHAR(255) NOT NULL,
    phone VARCHAR(255) NOT NULL,
    property_type VARCHAR(255),
    desired_location VARCHAR(255),
    desired_property_value NUMERIC(19,2),
    capital_source VARCHAR(32) NOT NULL,
    available_own_funds NUMERIC(19,2),
    gross_family_income NUMERIC(19,2),
    down_payment NUMERIC(19,2),
    pre_approved_credit_value NUMERIC(19,2),
    serasa_score INTEGER,
    extracted_credit_amount NUMERIC(19,2),
    extracted_bank VARCHAR(255),
    extracted_installment NUMERIC(19,2),
    summary VARCHAR(1000),
    completed BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS lead_attachments (
    id BIGSERIAL PRIMARY KEY,
    lead_id BIGINT NOT NULL REFERENCES leads(id),
    type VARCHAR(64) NOT NULL,
    file_path VARCHAR(1024) NOT NULL,
    ocr_raw_response VARCHAR(2000),
    extracted_serasa_score INTEGER,
    extracted_bank VARCHAR(255),
    extracted_credit_amount NUMERIC(19,2),
    extracted_installment NUMERIC(19,2),
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS lead_scores (
    id BIGSERIAL PRIMARY KEY,
    lead_id BIGINT NOT NULL UNIQUE REFERENCES leads(id),
    estimated_capacity NUMERIC(19,2),
    financial_fit_ratio NUMERIC(10,4),
    score INTEGER,
    classification VARCHAR(32)
);

CREATE INDEX IF NOT EXISTS idx_leads_broker_created_at ON leads (broker_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_leads_agency_created_at ON leads (agency_id, created_at DESC);
