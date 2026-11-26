CREATE TABLE folders (
    id         BIGSERIAL    PRIMARY KEY,
    user_id    BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name       VARCHAR(64)  NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ,

    CONSTRAINT uq_folders_user_id_name UNIQUE (user_id, name)
);

CREATE INDEX idx_folders_user_created_id
    ON folders (user_id, created_at DESC, id DESC);

ALTER TABLE notes
    ADD COLUMN folder_id BIGINT REFERENCES folders (id) ON DELETE SET NULL;

CREATE INDEX idx_notes_author_folder_created_id
    ON notes (author_id, folder_id, created_at DESC, id DESC);