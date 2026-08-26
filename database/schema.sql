-- Consolidated SportLink schema for manual PostgreSQL setup.
-- Flyway migrations under backend/src/main/resources/db/migration are authoritative.

CREATE TABLE federations (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    country VARCHAR(100)
);

CREATE TABLE leagues (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    sport VARCHAR(100),
    tier VARCHAR(100),
    federation_id BIGINT REFERENCES federations(id) ON DELETE SET NULL
);

CREATE TABLE clubs (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    location VARCHAR(255),
    sport VARCHAR(100),
    league_id BIGINT REFERENCES leagues(id) ON DELETE SET NULL
);

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    level VARCHAR(50),
    sport VARCHAR(100),
    location VARCHAR(255),
    bio VARCHAR(1500),
    profile_image_url VARCHAR(500),
    points INTEGER NOT NULL DEFAULT 0,
    club_id BIGINT REFERENCES clubs(id) ON DELETE SET NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE roles_catalog (code VARCHAR(50) PRIMARY KEY, label VARCHAR(100) NOT NULL);
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, role)
);

CREATE TABLE sports_catalog (name VARCHAR(100) PRIMARY KEY);
CREATE TABLE user_sports (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    sport VARCHAR(100) NOT NULL,
    PRIMARY KEY (user_id, sport)
);

CREATE TABLE badges (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(500),
    icon VARCHAR(50),
    tier VARCHAR(50),
    min_points INTEGER NOT NULL
);

CREATE TABLE achievements (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(1500),
    category VARCHAR(100),
    points_awarded INTEGER NOT NULL DEFAULT 10,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE achievement_media (
    id BIGSERIAL PRIMARY KEY,
    achievement_id BIGINT NOT NULL REFERENCES achievements(id) ON DELETE CASCADE,
    url VARCHAR(500) NOT NULL,
    media_type VARCHAR(50) NOT NULL,
    original_name VARCHAR(255)
);

CREATE TABLE posts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content VARCHAR(2500) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE post_media (
    id BIGSERIAL PRIMARY KEY,
    post_id BIGINT NOT NULL REFERENCES posts(id) ON DELETE CASCADE,
    url VARCHAR(500) NOT NULL,
    media_type VARCHAR(50) NOT NULL,
    original_name VARCHAR(255)
);

CREATE TABLE roadmaps (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    current_level VARCHAR(50),
    suggested_next_level VARCHAR(50),
    suggestion VARCHAR(2000),
    recommended_club_id BIGINT REFERENCES clubs(id) ON DELETE SET NULL,
    recommended_league_id BIGINT REFERENCES leagues(id) ON DELETE SET NULL,
    generated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE recommendations (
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

CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type VARCHAR(50),
    message VARCHAR(1000),
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_users_points ON users(points DESC);
CREATE INDEX idx_user_roles_role ON user_roles(role);
CREATE INDEX idx_user_sports_sport ON user_sports(sport);
CREATE INDEX idx_achievements_user ON achievements(user_id);
CREATE INDEX idx_posts_created_at ON posts(created_at DESC);
CREATE INDEX idx_recommendations_user_score ON recommendations(user_id, score DESC);
CREATE INDEX idx_notifications_user ON notifications(user_id);
