CREATE TABLE IF NOT EXISTS leads
(
    id_lead        BIGSERIAL NOT NULL,
    name           VARCHAR(100) NOT NULL,
    phone          VARCHAR(20) NOT NULL,
    car            VARCHAR(200) NOT NULL,
    message        VARCHAR(500) DEFAULT NULL,
    status         VARCHAR(20) NOT NULL DEFAULT 'NEW',
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),

    PRIMARY KEY (id_lead)
);

CREATE INDEX IF NOT EXISTS idx_leads_status_created ON leads (status, created_at DESC);



CREATE TABLE IF NOT EXISTS lead_photos
(
    id_lead_photo  BIGSERIAL NOT NULL,
    id_lead        BIGINT NOT NULL,
    storage_key    VARCHAR(200) NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),

    PRIMARY KEY (id_lead_photo),
    UNIQUE (storage_key),

    FOREIGN KEY (id_lead) REFERENCES leads(id_lead)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_lead_photos_lead ON lead_photos (id_lead);