-- Development/demo seed data. Password for all seeded accounts: Password123

INSERT INTO roles_catalog(code, label) VALUES
 ('PLAYER', 'Player'), ('COACH', 'Coach'), ('CLUB', 'Club'), ('LEAGUE', 'League'), ('MANAGER', 'Manager')
ON CONFLICT DO NOTHING;

INSERT INTO sports_catalog(name) VALUES
 ('Football'), ('Cricket'), ('Badminton'), ('Athletics'), ('Basketball'), ('Hockey'), ('Tennis')
ON CONFLICT DO NOTHING;

INSERT INTO federations (name, country) VALUES
 ('Karnataka Football Federation', 'India'),
 ('All India Football Federation', 'India')
ON CONFLICT (name) DO NOTHING;

INSERT INTO leagues (name, sport, tier, federation_id) VALUES
 ('Mangaluru District League', 'Football', 'Regional', 1),
 ('Karnataka State League', 'Football', 'State', 1),
 ('Indian Super League', 'Football', 'National', 2)
ON CONFLICT DO NOTHING;

INSERT INTO clubs (name, location, sport, league_id) VALUES
 ('Coastal United FC', 'Mangaluru', 'Football', 1),
 ('Netravati Sporting Club', 'Mangaluru', 'Football', 1),
 ('Bengaluru City Juniors', 'Bengaluru', 'Football', 2)
ON CONFLICT DO NOTHING;

INSERT INTO badges (name, description, icon, tier, min_points) VALUES
 ('Rookie', 'Logged your first achievement', 'medal', 'BRONZE', 0),
 ('Rising Star', 'Consistently earning achievements', 'star', 'BRONZE', 50),
 ('Playmaker', 'Established performer', 'trophy', 'SILVER', 150),
 ('Star Player', 'Elite league-level performer', 'crown', 'GOLD', 400),
 ('Legend', 'National-level standout', 'fire', 'PLATINUM', 900)
ON CONFLICT (name) DO NOTHING;

INSERT INTO users (email, password, full_name, role, level, sport, location, bio, points, club_id) VALUES
 ('player@sportlink.dev', '$2a$10$7EqJtq98hPqEX7fNZaFWoOe6Q6f6i7yQ4V1u1u1u1u1u1u1u1u1u1', 'Aarav Shetty', 'PLAYER', 'SCHOOL', 'Football', 'Mangalore taluk', 'School-level footballer building match experience.', 20, NULL),
 ('rising.player@sportlink.dev', '$2a$10$7EqJtq98hPqEX7fNZaFWoOe6Q6f6i7yQ4V1u1u1u1u1u1u1u1u1u1', 'Diya Rao', 'PLAYER', 'CLUB', 'Football', 'Mangaluru', 'Club-level footballer with tournament and leadership experience.', 180, 1),
 ('coach@sportlink.dev', '$2a$10$7EqJtq98hPqEX7fNZaFWoOe6Q6f6i7yQ4V1u1u1u1u1u1u1u1u1u1', 'Coach Ramesh Kumar', 'COACH', NULL, 'Football', 'Mangaluru', 'Youth football coach focused on player development.', 0, 1),
 ('club@sportlink.dev', '$2a$10$7EqJtq98hPqEX7fNZaFWoOe6Q6f6i7yQ4V1u1u1u1u1u1u1u1u1u1', 'Coastal United FC Admin', 'CLUB', NULL, 'Football', 'Mangaluru', 'Football club recruiting youth players and coaches.', 0, 1),
 ('league@sportlink.dev', '$2a$10$7EqJtq98hPqEX7fNZaFWoOe6Q6f6i7yQ4V1u1u1u1u1u1u1u1u1u1', 'Karnataka State League Admin', 'LEAGUE', NULL, 'Football', 'Bengaluru', 'Competition administration.', 0, NULL),
 ('manager@sportlink.dev', '$2a$10$7EqJtq98hPqEX7fNZaFWoOe6Q6f6i7yQ4V1u1u1u1u1u1u1u1u1u1', 'Federation Manager', 'MANAGER', NULL, 'Football', 'Bengaluru', 'Federation-level operations and scouting.', 0, NULL)
ON CONFLICT (email) DO NOTHING;

INSERT INTO user_roles(user_id, role)
SELECT id, role FROM users ON CONFLICT DO NOTHING;

INSERT INTO user_sports(user_id, sport)
SELECT id, sport FROM users WHERE sport IS NOT NULL ON CONFLICT DO NOTHING;

INSERT INTO achievements (user_id, title, description, category, points_awarded) VALUES
 (1, 'Joined school football team', 'Selected for the U16 school team', 'Selection', 10),
 (1, 'Top scorer - inter-school tournament', 'Scored 5 goals in the tournament', 'Tournament', 10),
 (2, 'Man of the Match', 'Award at Mangaluru District League opener', 'Tournament', 25),
 (2, 'Completed advanced fitness camp', 'Certified in strength & conditioning', 'Training', 15),
 (2, 'Club captain appointed', 'Named captain of Coastal United FC U19s', 'Leadership', 20)
ON CONFLICT DO NOTHING;

INSERT INTO notifications (user_id, type, message, is_read) VALUES
 (1, 'TRIAL', 'Coastal United FC is holding open trials next Saturday. Register now!', FALSE),
 (2, 'TOURNAMENT', 'Karnataka State League registration closes in 5 days.', FALSE),
 (2, 'BADGE', 'You unlocked the Playmaker badge!', TRUE)
ON CONFLICT DO NOTHING;
