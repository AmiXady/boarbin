CREATE TABLE notes (
    id          BIGSERIAL    PRIMARY KEY,
    slug        VARCHAR(16)  NOT NULL UNIQUE,
    title       VARCHAR(255),
    content     TEXT         NOT NULL,
    syntax      VARCHAR(32)  NOT NULL DEFAULT 'plaintext',
    views_left  INTEGER,
    expires_at  TIMESTAMPTZ,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT chk_notes_views_left_non_negative CHECK (views_left IS NULL OR views_left >= 0)
);