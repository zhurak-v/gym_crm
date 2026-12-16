CREATE TABLE IF NOT EXISTS sessions (
    id BIGINT PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ,
    state TEXT NOT NULL,
    user_id BIGINT NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ DEFAULT NULL,

    CONSTRAINT chk_state
        CHECK (state IN ('ACTIVE', 'ARCHIVED'))
);

CREATE INDEX IF NOT EXISTS idx_sessions_user_id
    ON sessions (user_id);

CREATE TABLE IF NOT EXISTS session_roles (
    session_id BIGINT NOT NULL,
    role TEXT NOT NULL,

    CONSTRAINT pk_session_roles
        PRIMARY KEY (session_id, role),

    CONSTRAINT fk_session_roles_session
        FOREIGN KEY (session_id)
        REFERENCES sessions (id),

    CONSTRAINT chk_role
    CHECK (role IN ('TRAINEE', 'TRAINER', 'ADMIN'))
);