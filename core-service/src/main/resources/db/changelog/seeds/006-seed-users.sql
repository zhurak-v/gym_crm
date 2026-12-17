INSERT INTO users (id, created_at, updated_at, state, first_name, last_name, username, password, status, date_of_birth, address) VALUES
    (1, '2026-01-10 09:00:00+00', NULL, 'ACTIVE', 'Oleksandr', 'Kovalenko', 'oleksandr.kovalenko', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE', '1990-04-12', 'Kyiv, Khreshchatyk St 1'),
    (2, '2026-01-10 09:05:00+00', NULL, 'ACTIVE', 'Iryna', 'Shevchenko', 'iryna.shevchenko', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE', '1988-09-03', 'Lviv, Rynok Sq 5'),
    (3, '2026-01-10 09:10:00+00', '2026-03-01 12:00:00+00', 'ACTIVE', 'Taras', 'Bondarenko', 'taras.bondarenko', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE', '1985-12-19', 'Odesa, Derybasivska St 10'),
    (4, '2026-01-15 10:00:00+00', NULL, 'ACTIVE', 'Maria', 'Melnyk', 'maria.melnyk', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE', '1996-02-27', 'Kharkiv, Sumska St 20'),
    (5, '2026-01-16 11:30:00+00', NULL, 'ACTIVE', 'Andrii', 'Tkachenko', 'andrii.tkachenko', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE', '1993-06-08', 'Dnipro, Yavornytskoho Ave 3'),
    (6, '2026-01-20 14:15:00+00', NULL, 'ACTIVE', 'Sofiia', 'Kravchenko', 'sofiia.kravchenko', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE', '1998-10-15', 'Poltava, Soborna St 7'),
    (7, '2026-02-02 08:45:00+00', '2026-06-01 10:00:00+00', 'ARCHIVED', 'Dmytro', 'Lysenko', 'dmytro.lysenko', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE', '1991-03-30', 'Zaporizhzhia, Sobornyi Ave 15'),
    (8, '2026-02-10 16:20:00+00', '2026-05-12 09:30:00+00', 'ACTIVE', 'Olha', 'Savchenko', 'olha.savchenko', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'SUSPENDED', '1994-08-21', 'Chernihiv, Myru Ave 22')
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