INSERT INTO trainers (id, created_at, updated_at, state, user_id) VALUES
    (1, '2026-01-10 09:15:00+00', NULL, 'ACTIVE', 1),
    (2, '2026-01-10 09:20:00+00', NULL, 'ACTIVE', 2),
    (3, '2026-01-10 09:25:00+00', NULL, 'ACTIVE', 3)
ON CONFLICT (id) DO NOTHING;

INSERT INTO trainer_specializations (trainer_id, specialization) VALUES
    (1, 'BODYBUILDING'),
    (1, 'BOXING'),
    (2, 'PILATES'),
    (2, 'YOGA'),
    (3, 'BOXING'),
    (3, 'BODYBUILDING')
ON CONFLICT (trainer_id, specialization) DO NOTHING;

INSERT INTO trainer_audiences (trainer_id, audience) VALUES
    (1, 'MEN'),
    (1, 'WOMEN'),
    (2, 'WOMEN'),
    (2, 'CHILDREN'),
    (3, 'MEN'),
    (3, 'CHILDREN')
ON CONFLICT (trainer_id, audience) DO NOTHING;