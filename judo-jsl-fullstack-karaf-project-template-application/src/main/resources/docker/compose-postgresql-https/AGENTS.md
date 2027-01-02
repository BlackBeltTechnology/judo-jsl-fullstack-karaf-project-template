# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/docker/compose-postgresql-https`

Docker Compose and Traefik files for running the generated app with PostgreSQL behind HTTPS. Only the compose file is a Handlebars template; the two Traefik files are copied as-is.

| File | Purpose |
| --- | --- |
| `docker-compose.yml.hbs` | Handlebars compose template with services `proxy`, `auth` (Keycloak), `app`, `postgres` and `reverse-proxy-https-helper`. Names come from `model.name` through `lowerCase`. `JUDO_PLATFORM_IDENTIFIER_SIGNER_SECRET` is required from the environment (`:?`), `judo.sh` sets it. See change: JNG-6595. The `app-tls` router labels name `auth.traefik.me`, a copy-paste bug. |
| `tls.yml` | Traefik dynamic config: default store and `certificates` entry point at `/etc/ssl/traefik/cert.pem` and `privkey.pem`. The helper service writes these files into the `_certs` volume. |
| `traefik.yml` | Traefik static config: `:80` redirects to `https`, `:443` entrypoint, file provider `/etc/traefik/tls.yml`, docker provider with `exposedByDefault: true`. `api.insecure: true` exposes the dashboard without auth. |
