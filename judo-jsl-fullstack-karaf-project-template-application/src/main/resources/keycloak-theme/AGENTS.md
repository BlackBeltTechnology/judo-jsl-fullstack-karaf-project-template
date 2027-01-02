# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/keycloak-theme`

Templates for the `-keycloak-theme` module: a Keycloak login theme packaged as an assets zip, plus a local Keycloak compose setup and a helper script that extracts the zip and starts it.

| File | Purpose |
| --- | --- |
| `README.adoc.hbs` | AsciiDoc README. Shows `../../mvnw clean install` and the test URL on realm `TEST_USERS`. Its "Details" section says the zip holds everything under `src/resources`; the assembly reads `src/main/resources/themes`. |
| `docker-compose.yml.hbs` | Compose file for Keycloak `21.1.0` in `start-dev` with `--import-realm` from `test-users-realm.json`, theme and template caching off. Container `{{ lowerCase model.name }}{{ projectPostfix }}-keycloak-theme`, port `8080:8080`. Admin `admin` / `judo` are hardcoded. |
| `gitignore` | One pattern, `keycloak-themes`. Ignores the folder that `test-theme-with-compose.sh` extracts into and compose mounts. |
| `pom.xml.hbs` | Theme POM, packaging `pom`. Runs `maven-assembly-plugin` 3.4.2 goal `single` in `package` with `src/assembly/assembly.xml`. `finalName` is `${project.artifactId}-${project.version}`. |
| `test-theme-with-compose.sh.hbs` | Bash helper. Finds the nearest `mvnw` above its folder, reads the version from the POM, unzips `target/...-assets.zip` into `keycloak-themes` and runs `docker compose up` in the foreground. Paths are relative to the current directory, not the script folder, so it must run from this module root. `set -e` is on. |
| `test-users-realm.json.hbs` | Realm `TEST_USERS` import: locale `hu`, registration and email login on, `users`, `roles` and `clients` empty. `loginTheme` is `{{ lowerCase model.name }}{{ projectPostfix }}-theme`, which matches the theme folder name the generator creates (not `keycloak-theme`). |
