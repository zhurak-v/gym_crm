CREATE TABLE IF NOT EXISTS identifier_sequence (
    id BOOLEAN PRIMARY KEY DEFAULT TRUE CHECK (id),
    last_id BIGINT NOT NULL
);

INSERT INTO identifier_sequence (id, last_id)
VALUES (TRUE, 0);