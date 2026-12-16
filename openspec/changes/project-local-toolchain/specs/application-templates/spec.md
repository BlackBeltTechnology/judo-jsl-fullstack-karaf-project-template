# Spec Delta

## ADDED Requirements

### Requirement: Module pom node/pnpm/plugin versions SHALL come from one shared default
The `frontend-react` and `e2e` module poms SHALL render `node-version`, `pnpm-version` and `frontend-maven-plugin-version` from the toolchain helper instead of per-pom literals. The `e2e` module SHALL keep its own install directory `.nodejs/e2e` (JNG-6459), `frontend-react` keeps `.nodejs`. The `e2e` actor poms SHALL hand `nodeVersion` and `pnpmVersion` to the ui-e2e generator.

#### Scenario: Parameters reach every pin
- **WHEN** a project is generated with `nodeVersion=22.14.0` and `pnpmVersion=9.15.9`
- **THEN** `frontend-react/pom.xml`, `e2e/pom.xml`, `pnpmw` and `pnpmw.cmd` carry exactly these versions and the e2e actor generator gets `${node-version}`/`${pnpm-version}`

#### Scenario: Defaults and isolation
- **WHEN** a project is generated without the parameters
- **THEN** every pin carries the single default and `e2e` still installs into `.nodejs/e2e`

### Requirement: Generated module documentation and helper scripts SHALL use the project's wrappers
The application, `frontend-react`, `schema` and `keycloak-theme` READMEs, the root README and `keycloak-theme/test-theme-with-compose.sh` SHALL NOT contain a bare `mvn`, `pnpm`, `npm` or `npx` command. They SHALL use the project's `mvnw` (relative to the module) and name `mvnd` only as the `judo.sh` default together with `JUDO_MVN`. `test-theme-with-compose.sh` SHALL locate `mvnw` above its own directory and evaluate the version through it.

#### Scenario: No bare tool command
- **WHEN** the application tree is generated with the keycloak theme
- **THEN** a scan of the READMEs and the script finds no bare tool command and no `mvnd` mention that is not tied to `judo.sh` and `JUDO_MVN`
