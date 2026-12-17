INSERT INTO identifier_sequence (id, last_id)
VALUES (
    TRUE,
    GREATEST(
        COALESCE((SELECT MAX(id) FROM users), 0),
        COALESCE((SELECT MAX(id) FROM trainees), 0),
        COALESCE((SELECT MAX(id) FROM trainers), 0),
        COALESCE((SELECT MAX(id) FROM trainings), 0),
        COALESCE((SELECT MAX(id) FROM sessions), 0)
    )
)
ON CONFLICT (id) DO UPDATE
    SET last_id = GREATEST(
    identifier_sequence.last_id,
    EXCLUDED.last_id
);