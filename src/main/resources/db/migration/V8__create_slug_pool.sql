CREATE TABLE slug_pool (
    slug       VARCHAR(16) PRIMARY KEY,
    used       BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL,
    used_at    TIMESTAMPTZ
);

CREATE INDEX idx_slug_pool_available
    ON slug_pool (slug)
    WHERE used = FALSE;


INSERT INTO slug_pool (slug, used, created_at, used_at)
SELECT slug, TRUE, created_at, created_at FROM notes
ON CONFLICT (slug) DO NOTHING;