# Flash Sale System

## Setup

1. `cp .env.example .env`
2. Generate a JWT secret with `openssl rand -base64 32` (available in Git Bash)
   and paste it after `JWT_SECRET=` in `.env`. HS256 needs a secret of at
   least 256 bits (32 bytes).
3. Change `ADMIN_PASSWORD` in `.env` from `CHANGEME` to your own admin password,
   at least 8 characters long and at most 72 bytes. Otherwise, the app will fail to start.
4. `git config core.hooksPath .githooks`
5. Run everything in Docker:
   `docker compose up -d`, then check
   `curl localhost:8080/actuator/health` returns `UP`

   Or run the backend from your IDE (for debugging, run `docker compose stop app` first if it is running):
   `docker compose up -d postgres redis`, then
   `cd flash-sale-backend && ./mvnw spring-boot:run`

## Roadmap

See [ROADMAP](docs/ROADMAP.md) for phases, tech, and progress.

## Code Format

Formatting is enforced by Spotless with palantir-java-format.

### Installation

1. In IDEA, navigate to Plugins -> Marketplace, search for `palantir-java-format`, install it
2. After restarting, navigate to Settings -> Other Settings -> palantir-java-format, find the
   `palantir-java-format` setting, enable it because it is disabled by default on installation
3. Navigate to Settings -> Tools -> Actions on Save, enable `Reformat code`
4. Choose some Java file, type something with invalid format such as 5 space tab, and save. IDEA should automatically
   fix the format.

### Maven plugin

- It can also use maven plugin to fix code format issue, using `./mvnw spotless:check` to see which files have format
  issue
- Then run `./mvnw spotless:apply` and let spotless fix automatically
- `./mvnw verify` runs `spotless:check` automatically, so the build fails if code is not formatted.

## Frontend documentation

See [FRONTEND](flash-sale-frontend/README.md)
