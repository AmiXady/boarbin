CREATE TABLE comments (
    id         BIGSERIAL   PRIMARY KEY,
    note_id    BIGINT      NOT NULL REFERENCES notes (id) ON DELETE CASCADE,
    author_id  BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    content    TEXT        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_comments_note_created_id
    ON comments (note_id, created_at ASC, id ASC);
