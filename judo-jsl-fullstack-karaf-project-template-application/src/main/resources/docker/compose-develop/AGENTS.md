# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/docker/compose-develop`

Local development Compose file of the generated JSL project, rendered as `docker-compose.yml`.

| File | Purpose |
| --- | --- |
| `docker-compose.yml.hbs` | Compose v3 file with a UTF-8 BOM. Services `proxy` (Traefik, port 80), `auth` (Keycloak `start-dev`, `KEYCLOAK_ADMIN_PASSWORD=judo`) and `app` (`<model>-application` image). Hosts are `*.traefik.me`. The `app` service requires `JUDO_PLATFORM_IDENTIFIER_SIGNER_SECRET` from the environment (`:?`), `judo.sh` sets it. See change: JNG-6595. |
