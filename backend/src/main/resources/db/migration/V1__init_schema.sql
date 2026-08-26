-- SportLink core schema
-- Hierarchy: Player -> Club -> League -> Federation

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
    role VARCHAR(50) NOT NULL CHECK (role IN ('PLAYER','COACH','CLUB','LEAGUE','MANAGER')),
    level VARCHAR(50) CHECK (level IN ('SCHOOL','CLUB','LEAGUE','NATIONAL','PROFESSIONAL')),
    sport VARCHAR(100),
    points INTEGER NOT NULL DEFAULT 0,
    club_id BIGINT REFERENCES clubs(id) ON DELETE SET NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE badges (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(500),
    icon VARCHAR(50),
    tier VARCHAR(50) CHECK (tier IN ('BRONZE','SILVER','GOLD','PLATINUM')),
    min_points INTEGER NOT NULL
);

CREATE TABLE achievements (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    category VARCHAR(100),
    points_awarded INTEGER NOT NULL DEFAULT 10,
    created_at TIMESTAMP NOT NULL DEFAULT now()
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

CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type VARCHAR(50),
    message VARCHAR(1000),
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_points ON users(points DESC);
CREATE INDEX idx_achievements_user ON achievements(user_id);
CREATE INDEX idx_notifications_user ON notifications(user_id);
CREATE INDEX idx_clubs_league ON clubs(league_id);
CREATE INDEX idx_leagues_federation ON leagues(federation_id);
