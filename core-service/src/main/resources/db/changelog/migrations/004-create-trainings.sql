CREATE TABLE IF NOT EXISTS trainings (
    id BIGINT PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ,
    state TEXT NOT NULL,
    trainer_id BIGINT NOT NULL,
    trainee_id BIGINT NOT NULL,
    name TEXT NOT NULL,
    type TEXT NOT NULL,
    started_at TIMESTAMPTZ NOT NULL,
    finished_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT chk_state
        CHECK (state IN ('ACTIVE', 'ARCHIVED')),

    CONSTRAINT fk_trainings_trainer_id
        FOREIGN KEY (trainer_id)
        REFERENCES trainers (id),

    CONSTRAINT fk_trainings_trainee_id
        FOREIGN KEY (trainee_id)
        REFERENCES trainees (id),

    CONSTRAINT chk_type
        CHECK (type IN ('BODYBUILDING', 'BOXING', 'PILATES', 'YOGA'))
);

CREATE INDEX IF NOT EXISTS idx_trainings_trainer_id
    ON trainings (trainer_id);

CREATE INDEX IF NOT EXISTS idx_trainings_trainee_id
    ON trainings (trainee_id);

CREATE INDEX IF NOT EXISTS idx_trainings_name
    ON trainings (name);

CREATE INDEX IF NOT EXISTS idx_trainings_type
    ON trainings (type);