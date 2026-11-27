CREATE TABLE note_tags (
    note_id BIGINT      NOT NULL REFERENCES notes (id) ON DELETE CASCADE,
    tag     VARCHAR(50) NOT NULL,

    PRIMARY KEY (note_id, tag)
);

CREATE INDEX idx_note_tags_tag_note_id
    ON note_tags (tag, note_id);