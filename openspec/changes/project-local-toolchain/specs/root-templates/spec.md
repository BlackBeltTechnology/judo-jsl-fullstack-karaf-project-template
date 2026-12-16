# Spec Delta

## ADDED Requirements

### Requirement: The root registry SHALL declare the toolchain outputs
`fullstack-project.yaml` of the root template module SHALL register `mvnw` and `pnpmw` (executable), `mvnw.cmd`, `pnpmw.cmd`, `.mvn/wrapper/maven-wrapper.properties`, `.gitattributes` and `.sdkmanrc` as generated, checksum-tracked outputs, unconditionally.

#### Scenario: Registered outputs
- **WHEN** the root templates are generated for a JSL model
- **THEN** all seven files exist and are listed in `.generated-files`, `mvnw` and `pnpmw` carry the executable permission

### Requirement: The generated Maven wrapper SHALL be script-only and parameterised
`mvnw`, `mvnw.cmd` and `.mvn/wrapper/maven-wrapper.properties` SHALL be generated without a wrapper jar. `distributionUrl` SHALL be `<mavenRepoUrl>/org/apache/maven/apache-maven/<mavenVersion>/apache-maven-<mavenVersion>-bin.zip` with the defaults `3.9.10` and Maven Central. The file contents SHALL be identical to those of the ESM template.

#### Scenario: Defaults and parameters
- **WHEN** the root is generated without parameters, and with `mavenVersion=3.9.11` and `mavenRepoUrl=https://nexus.example/maven2`
- **THEN** `distributionUrl` is the Maven Central `3.9.10` URL, resp. the `nexus.example` `3.9.11` URL

### Requirement: Generated toolchain files SHALL be committed, line endings SHALL be fixed
The root `synchronize-root-gitignore` `ignoredFiles` SHALL contain the seven toolchain files next to the existing entries, so the generator block of `.gitignore` never lists them; `.nodejs` stays ignored. The generated `.gitattributes` SHALL keep `*.cmd` CRLF and `mvnw`, `pnpmw`, `*.sh` LF, and offer an extra-rules fragment hook in `generator-overrides`. `mvnw.cmd` and `pnpmw.cmd` SHALL be generated with CRLF, `mvnw`, `pnpmw` and `judo.sh` with LF.

#### Scenario: Committed files and bytes
- **WHEN** the root is generated
- **THEN** `ignoredFiles` holds `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`, `pnpmw`, `pnpmw.cmd`, `.sdkmanrc` and `.gitattributes`
- **AND** `.gitignore` lists `.nodejs`, the `.cmd` files are CRLF, the scripts LF, and `.gitattributes` has the rules `*.cmd text eol=crlf`, `mvnw text eol=lf`, `pnpmw text eol=lf`, `*.sh text eol=lf` plus the hook for `gitattributes.extra-rules.fragment.hbs`

### Requirement: pnpmw and pnpmw.cmd SHALL run the pinned pnpm through the project toolchain
`pnpmw` and `pnpmw.cmd` SHALL be rendered with `nodeVersion`, `pnpmVersion` and the frontend-maven-plugin version, SHALL provision `.nodejs` through `mvnw` / `mvnw.cmd` when it is missing or stale, SHALL turn off `manage-package-manager-versions`, SHALL put the pinned node first on `PATH` and SHALL run the pinned `pnpm.cjs` with all arguments and pass its exit code on. `pnpmw.cmd` SHALL be a complete batch script: every `call`/`goto` label exists.

#### Scenario: Pinned run
- **WHEN** `./pnpmw -C <module> exec node -v` runs with decoy `node`/`pnpm` first on `PATH`
- **THEN** the pinned node version is printed and the decoys are never called

#### Scenario: Complete batch script
- **WHEN** `pnpmw.cmd` is generated
- **THEN** it defines `:check`, `:install` and `:run`, invokes `pnpm.cjs` with `%*` and ends with `exit /b %ERRORLEVEL%`

### Requirement: judo.sh SHALL default to the Maven wrapper and keep mvnd as the only opt-in
`judo.sh` SHALL validate `JUDO_MVN` before anything else (before `judo.properties` or a profile is sourced, before sdkman or Maven) and use `<project root>/mvnw` unless `JUDO_MVN` names `mvnd`. It SHALL NOT contain `install_maven_wrapper` and SHALL NOT mask a failing command substitution behind `local`.

#### Scenario: Maven selection
- **WHEN** `./judo.sh build` runs with `JUDO_MVN` unset, empty, `mvnd` or `mvn`
- **THEN** every Maven call goes to `mvnw`, `mvnw`, `mvnd` (notice once on stderr) resp. the script exits non-zero naming `JUDO_MVN` before any Maven or sdk call

#### Scenario: Version and sdkman
- **WHEN** `<root>/judo.sh version` runs from another directory
- **THEN** stdout holds only the project version, informational output goes to stderr, and sdkman is called only from the project root (`sdk env || sdk env install`; no call with `JUDO_SDKMAN=0`)

#### Scenario: Later exclusion changes apply in one run
- **WHEN** the template's exclusion list changes and `./judo.sh generate-root` runs once
- **THEN** the gitignore synchronisation and the checksum run once more through `mvnw` after generation, the change is applied in that run and the `.gitignore` checksum is not stale

### Requirement: The generated .sdkmanrc SHALL pin only the JDK and mvnd
The root `.sdkmanrc` SHALL be a template rendering `java=` (`sdkmanJava`, default `21.0.7-zulu`) and `mvnd=` (`sdkmanMvnd`, default `1.0.2`) and no `maven=`. The unregistered application `sdkmanrc` SHALL NOT exist.

#### Scenario: sdkmanrc content
- **WHEN** the root is generated with and without `sdkmanJava`/`sdkmanMvnd`
- **THEN** `.sdkmanrc` holds the defaults resp. the given values and no `maven=`
