# SportLink database

Flyway migrations in `../backend/src/main/resources/db/migration` are the authoritative schema and seed path for the application.

The main tables include:

- `users`
- `roles_catalog`
- `user_roles`
- `sports_catalog`
- `user_sports`
- `achievements`
- `achievement_media`
- `posts`
- `post_media`
- `recommendations`
- `roadmaps`
- `notifications`
- `clubs`
- `leagues`
- `federations`
- `badges`

For manual setup, `schema.sql` contains the consolidated structure and `seed.sql` contains demo data.
