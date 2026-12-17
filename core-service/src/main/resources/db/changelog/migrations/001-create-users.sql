CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ,
    state TEXT NOT NULL,
    first_name TEXT NOT NULL,
    last_name TEXT NOT NULL,
    username TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL,
    status TEXT NOT NULL,
    date_of_birth DATE DEFAULT NULL,
    address TEXT DEFAULT NULL,

    CONSTRAINT chk_state
        CHECK (state IN ('ACTIVE', 'ARCHIVED')),

    CONSTRAINT chk_status
        CHECK (status IN ('ACTIVE', 'SUSPENDED', 'BANNED'))
);

CREATE INDEX IF NOT EXISTS idx_users_first_name_last_name
    ON users (first_name, last_name);

CREATE INDEX IF NOT EXISTS idx_users_username
    ON users (username);

CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role TEXT NOT NULL,

    CONSTRAINT pk_user_roles
        PRIMARY KEY (user_id, role),

    CONSTRAINT fk_user_roles_user
        FOREIGN KEY (user_id)
        REFERENCES users (id),

    CONSTRAINT chk_role
        CHECK (role IN ('TRAINEE', 'TRAINER', 'ADMIN'))
);