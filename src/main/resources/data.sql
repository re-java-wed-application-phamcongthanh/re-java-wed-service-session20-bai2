-- Seed Roles
INSERT IGNORE INTO roles (id, role_name) VALUES (1, 'ROLE_ADMIN');
INSERT IGNORE INTO roles (id, role_name) VALUES (2, 'ROLE_ARTIST');

-- Seed Accounts (Password for all accounts is '123456')
-- BCrypt hash of '123456': $2a$10$g3Vhpn4dJ3fN819T.sMfeOl3YgXb9vVwW3gZ.0d346Yq0s2Xwz9yO
INSERT IGNORE INTO accounts (id, username, password, is_active) VALUES 
(1, 'admin', '$2a$10$g3Vhpn4dJ3fN819T.sMfeOl3YgXb9vVwW3gZ.0d346Yq0s2Xwz9yO', 1),
(2, 'artist1', '$2a$10$g3Vhpn4dJ3fN819T.sMfeOl3YgXb9vVwW3gZ.0d346Yq0s2Xwz9yO', 1),
(3, 'artist2', '$2a$10$g3Vhpn4dJ3fN819T.sMfeOl3YgXb9vVwW3gZ.0d346Yq0s2Xwz9yO', 1),
(4, 'inactive', '$2a$10$g3Vhpn4dJ3fN819T.sMfeOl3YgXb9vVwW3gZ.0d346Yq0s2Xwz9yO', 0);

-- Assign Roles
INSERT IGNORE INTO account_role (account_id, role_id) VALUES 
(1, 1), -- admin has ROLE_ADMIN
(1, 2), -- admin has ROLE_ARTIST
(2, 2), -- artist1 has ROLE_ARTIST
(3, 2), -- artist2 has ROLE_ARTIST
(4, 2); -- inactive has ROLE_ARTIST

-- Seed Artworks
-- owner_id = 2 is artist1, owner_id = 3 is artist2
INSERT IGNORE INTO artworks (id, title, description, is_published, owner_id) VALUES
(1, 'Mona Lisa', 'Famous portrait by Leonardo da Vinci', 1, 2), -- Published (artist1)
(2, 'Starry Night', 'Masterpiece by Vincent van Gogh', 0, 2),    -- Unpublished (artist1)
(3, 'The Scream', 'Expressionist artwork by Edvard Munch', 1, 3), -- Published (artist2)
(4, 'Guernica', 'Cubist painting by Pablo Picasso', 0, 3);        -- Unpublished (artist2)
