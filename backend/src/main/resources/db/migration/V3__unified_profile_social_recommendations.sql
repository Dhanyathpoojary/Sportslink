-- Unified SportLink profile + social feed + recommendations.

ALTER TABLE users ADD COLUMN IF NOT EXISTS location VARCHAR(255);
ALTER TABLE users ADD COLUMN IF NOT EXISTS bio VARCHAR(1500);
ALTER TABLE users ADD COLUMN IF NOT EXISTS profile_image_url VARCHAR(500);

CREATE TABLE IF NOT EXISTS roles_catalog (
    code VARCHAR(50) PRIMARY KEY,
    label VARCHAR(100) NOT NULL
);

INSERT INTO roles_catalog(code, label) VALUES
 ('PLAYER', 'Player'),
 ('COACH', 'Coach'),
 ('CLUB', 'Club'),
 ('LEAGUE', 'League'),
 ('MANAGER', 'Manager')
ON CONFLICT (code) DO NOTHING;

CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, role)
);

INSERT INTO user_roles(user_id, role)
SELECT id, role FROM users
ON CONFLICT (user_id, role) DO NOTHING;

CREATE TABLE IF NOT EXISTS sports_catalog (
    name VARCHAR(100) PRIMARY KEY
);

INSERT INTO sports_catalog(name) VALUES
 ('Football'), ('Cricket'), ('Badminton'), ('Athletics'), ('Basketball'), ('Hockey'), ('Tennis')
ON CONFLICT (name) DO NOTHING;

CREATE TABLE IF NOT EXISTS user_sports (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    sport VARCHAR(100) NOT NULL,
    PRIMARY KEY (user_id, sport)
);

INSERT INTO user_sports(user_id, sport)
SELECT id, sport FROM users WHERE sport IS NOT NULL AND trim(sport) <> ''
ON CONFLICT (user_id, sport) DO NOTHING;

UPDATE users SET location = COALESCE(location, 'Mangaluru') WHERE id IN (1,2,3,4);

CREATE TABLE IF NOT EXISTS achievement_media (
    id BIGSERIAL PRIMARY KEY,
    achievement_id BIGINT NOT NULL REFERENCES achievements(id) ON DELETE CASCADE,
    url VARCHAR(500) NOT NULL,
    media_type VARCHAR(50) NOT NULL,
    original_name VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS posts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content VARCHAR(2500) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS post_media (
    id BIGSERIAL PRIMARY KEY,
    post_id BIGINT NOT NULL REFERENCES posts(id) ON DELETE CASCADE,
    url VARCHAR(500) NOT NULL,
    media_type VARCHAR(50) NOT NULL,
    original_name VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS recommendations (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type VARCHAR(80) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    reason VARCHAR(1000),
    target_type VARCHAR(80),
    target_id BIGINT,
    target_name VARCHAR(255),
    target_location VARCHAR(255),
    score INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_user_roles_role ON user_roles(role);
CREATE INDEX IF NOT EXISTS idx_user_sports_sport ON user_sports(sport);
CREATE INDEX IF NOT EXISTS idx_recommendations_user_score ON recommendations(user_id, score DESC);
CREATE INDEX IF NOT EXISTS idx_posts_created_at ON posts(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_achievement_media_achievement ON achievement_media(achievement_id);
CREATE INDEX IF NOT EXISTS idx_post_media_post ON post_media(post_id);
