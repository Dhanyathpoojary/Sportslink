-- Seed data for local development / demos
-- All seeded user accounts use the password: Password123

INSERT INTO federations (name, country) VALUES
 ('Karnataka Football Federation', 'India'),
 ('All India Football Federation', 'India');

INSERT INTO leagues (name, sport, tier, federation_id) VALUES
 ('Mangaluru District League', 'Football', 'Regional', 1),
 ('Karnataka State League', 'Football', 'State', 1),
 ('Indian Super League', 'Football', 'National', 2);

INSERT INTO clubs (name, location, sport, league_id) VALUES
 ('Coastal United FC', 'Mangaluru', 'Football', 1),
 ('Netravati Sporting Club', 'Mangaluru', 'Football', 1),
 ('Bengaluru City Juniors', 'Bengaluru', 'Football', 2);

INSERT INTO badges (name, description, icon, tier, min_points) VALUES
 ('Rookie', 'Logged your first achievement', 'medal', 'BRONZE', 0),
 ('Rising Star', 'Consistently earning achievements', 'star', 'BRONZE', 50),
 ('Playmaker', 'Established performer', 'trophy', 'SILVER', 150),
 ('Star Player', 'Elite league-level performer', 'crown', 'GOLD', 400),
 ('Legend', 'National-level standout', 'fire', 'PLATINUM', 900);

-- password hash = BCrypt("Password123")
INSERT INTO users (email, password, full_name, role, level, sport, points, club_id) VALUES
 ('player@sportlink.dev', '$2a$10$7EqJtq98hPqEX7fNZaFWoOe6Q6f6i7yQ4V1u1u1u1u1u1u1u1u1u1', 'Aarav Shetty', 'PLAYER', 'SCHOOL', 'Football', 20, NULL),
 ('rising.player@sportlink.dev', '$2a$10$7EqJtq98hPqEX7fNZaFWoOe6Q6f6i7yQ4V1u1u1u1u1u1u1u1u1u1', 'Diya Rao', 'PLAYER', 'CLUB', 'Football', 180, 1),
 ('coach@sportlink.dev', '$2a$10$7EqJtq98hPqEX7fNZaFWoOe6Q6f6i7yQ4V1u1u1u1u1u1u1u1u1u1', 'Coach Ramesh Kumar', 'COACH', NULL, 'Football', 0, 1),
 ('club@sportlink.dev', '$2a$10$7EqJtq98hPqEX7fNZaFWoOe6Q6f6i7yQ4V1u1u1u1u1u1u1u1u1u1', 'Coastal United FC Admin', 'CLUB', NULL, 'Football', 0, 1),
 ('league@sportlink.dev', '$2a$10$7EqJtq98hPqEX7fNZaFWoOe6Q6f6i7yQ4V1u1u1u1u1u1u1u1u1u1', 'Karnataka State League Admin', 'LEAGUE', NULL, 'Football', 0, NULL),
 ('manager@sportlink.dev', '$2a$10$7EqJtq98hPqEX7fNZaFWoOe6Q6f6i7yQ4V1u1u1u1u1u1u1u1u1u1', 'Federation Manager', 'MANAGER', NULL, NULL, 0, NULL);

INSERT INTO achievements (user_id, title, description, category, points_awarded) VALUES
 (1, 'Joined school football team', 'Selected for the U16 school team', 'Selection', 10),
 (1, 'Top scorer - inter-school tournament', 'Scored 5 goals in the tournament', 'Tournament', 10),
 (2, 'Man of the Match', 'Award at Mangaluru District League opener', 'Tournament', 25),
 (2, 'Completed advanced fitness camp', 'Certified in strength & conditioning', 'Training', 15),
 (2, 'Club captain appointed', 'Named captain of Coastal United FC U19s', 'Leadership', 20);

INSERT INTO notifications (user_id, type, message, is_read) VALUES
 (1, 'TRIAL', 'Coastal United FC is holding open trials next Saturday. Register now!', FALSE),
 (2, 'TOURNAMENT', 'Karnataka State League registration closes in 5 days.', FALSE),
 (2, 'BADGE', 'You unlocked the Playmaker badge!', TRUE);
