INSERT INTO trainees (id, created_at, updated_at, state, user_id) VALUES
    (1, '2026-01-15 10:05:00+00', NULL, 'ACTIVE', 4),
    (2, '2026-01-16 11:35:00+00', NULL, 'ACTIVE', 5),
    (3, '2026-01-20 14:20:00+00', NULL, 'ACTIVE', 6),
    (4, '2026-02-02 08:50:00+00', '2026-06-01 10:00:00+00', 'ARCHIVED', 7),
    (5, '2026-02-10 16:25:00+00', NULL, 'ACTIVE', 8)
ON CONFLICT (id) DO NOTHING;