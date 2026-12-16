INSERT INTO users (id, created_at, updated_at, state, first_name, last_name, username, password, status) VALUES
    (1, '2026-01-10 09:00:00+00', NULL, 'ACTIVE', 'Oleksandr', 'Kovalenko', 'oleksandr.kovalenko', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE'),
    (2, '2026-01-10 09:05:00+00', NULL, 'ACTIVE', 'Iryna', 'Shevchenko', 'iryna.shevchenko', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE'),
    (3, '2026-01-10 09:10:00+00', '2026-03-01 12:00:00+00', 'ACTIVE', 'Taras', 'Bondarenko', 'taras.bondarenko', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE'),
    (4, '2026-01-15 10:00:00+00', NULL, 'ACTIVE', 'Maria', 'Melnyk', 'maria.melnyk', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE'),
    (5, '2026-01-16 11:30:00+00', NULL, 'ACTIVE', 'Andrii', 'Tkachenko', 'andrii.tkachenko', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE'),
    (6, '2026-01-20 14:15:00+00', NULL, 'ACTIVE', 'Sofiia', 'Kravchenko', 'sofiia.kravchenko', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE'),
    (7, '2026-02-02 08:45:00+00', '2026-06-01 10:00:00+00', 'ARCHIVED', 'Dmytro', 'Lysenko', 'dmytro.lysenko', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE'),
    (8, '2026-02-10 16:20:00+00', '2026-05-12 09:30:00+00', 'ACTIVE', 'Olha', 'Savchenko', 'olha.savchenko', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'SUSPENDED')
ON CONFLICT (id) DO NOTHING;

INSERT INTO user_roles (user_id, role) VALUES
    (1, 'TRAINER'),
    (2, 'TRAINER'),
    (3, 'TRAINER'),
    (4, 'TRAINEE'),
    (5, 'TRAINEE'),
    (6, 'TRAINEE'),
    (7, 'TRAINEE'),
    (8, 'TRAINEE')
ON CONFLICT (user_id, role) DO NOTHING;