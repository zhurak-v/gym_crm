CREATE TABLE IF NOT EXISTS trainees (
    id BIGINT PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ,
    state TEXT NOT NULL,

    user_id BIGINT NOT NULL UNIQUE,

    CONSTRAINT chk_state
        CHECK (state IN ('ACTIVE', 'ARCHIVED')),

    CONSTRAINT fk_trainees_user_id
        FOREIGN KEY (user_id)
        REFERENCES users (id)
);

CREATE INDEX IF NOT EXISTS idx_trainees_user_id
    ON trainees (user_id);