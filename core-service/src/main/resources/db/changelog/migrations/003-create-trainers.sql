CREATE TABLE IF NOT EXISTS trainers (
    id BIGINT PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ,
    state TEXT NOT NULL,

    user_id BIGINT NOT NULL UNIQUE,

    CONSTRAINT chk_state
        CHECK (state IN ('ACTIVE', 'ARCHIVED')),

    CONSTRAINT fk_trainers_user_id
        FOREIGN KEY (user_id)
        REFERENCES users (id)
);

CREATE INDEX IF NOT EXISTS idx_trainers_user_id
    ON trainers (user_id);

CREATE TABLE trainer_specializations (
    trainer_id BIGINT NOT NULL,
    specialization TEXT NOT NULL,

    CONSTRAINT pk_trainer_specializations
        PRIMARY KEY (trainer_id, specialization),

    CONSTRAINT fk_trainer_specializations_trainer
        FOREIGN KEY (trainer_id)
        REFERENCES trainers (id),

    CONSTRAINT chk_specialization
        CHECK (specialization IN ('BODYBUILDING', 'BOXING', 'PILATES', 'YOGA'))
);

CREATE INDEX idx_trainer_specializations_specialization
    ON trainer_specializations (specialization);

CREATE TABLE trainer_audiences (
    trainer_id BIGINT NOT NULL,
    audience TEXT NOT NULL,

    CONSTRAINT pk_trainer_audiences
        PRIMARY KEY (trainer_id, audience),

    CONSTRAINT fk_trainer_audiences_trainer
        FOREIGN KEY (trainer_id)
        REFERENCES trainers (id),

    CONSTRAINT chk_audience
        CHECK (audience IN ('WOMEN', 'MEN', 'CHILDREN'))
);

CREATE INDEX idx_trainer_audiences_audience
    ON trainer_audiences (audience);