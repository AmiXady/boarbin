ALTER TABLE notes
    ADD COLUMN author_id BIGINT REFERENCES users (id) ON DELETE SET NULL;

CREATE INDEX idx_notes_author_id ON notes (author_id);