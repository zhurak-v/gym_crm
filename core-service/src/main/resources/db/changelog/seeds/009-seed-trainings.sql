INSERT INTO trainings (id, created_at, updated_at, state, trainer_id, trainee_id, name, type, started_at, finished_at) VALUES
    (1, '2026-03-01 08:00:00+00', NULL, 'ACTIVE', 1, 1, 'Morning strength session', 'BODYBUILDING', '2026-03-05 07:00:00+00', '2026-03-05 08:00:00+00'),
    (2, '2026-03-01 08:10:00+00', NULL, 'ACTIVE', 1, 2, 'Boxing basics', 'BOXING', '2026-03-06 17:00:00+00', '2026-03-06 18:00:00+00'),
    (3, '2026-03-02 09:00:00+00', NULL, 'ACTIVE', 2, 1, 'Evening yoga flow', 'YOGA', '2026-03-07 18:30:00+00', '2026-03-07 19:30:00+00'),
    (4, '2026-03-02 09:15:00+00', NULL, 'ACTIVE', 2, 3, 'Pilates core', 'PILATES', '2026-03-08 10:00:00+00', '2026-03-08 11:00:00+00'),
    (5, '2026-03-03 10:00:00+00', '2026-04-01 12:00:00+00', 'ARCHIVED', 3, 4, 'Sparring practice', 'BOXING', '2026-03-10 16:00:00+00', '2026-03-10 17:30:00+00'),
    (6, '2026-03-04 11:00:00+00', NULL, 'ACTIVE', 3, 2, 'Heavy lifting', 'BODYBUILDING', '2026-03-12 19:00:00+00', '2026-03-12 20:15:00+00'),
    (7, '2026-03-05 12:00:00+00', NULL, 'ACTIVE', 2, 5, 'Morning yoga', 'YOGA', '2026-03-14 08:00:00+00', '2026-03-14 09:00:00+00'),
    (8, '2026-03-06 13:00:00+00', NULL, 'ACTIVE', 1, 3, 'Upper body split', 'BODYBUILDING', '2026-03-15 18:00:00+00', '2026-03-15 19:00:00+00')
ON CONFLICT (id) DO NOTHING;