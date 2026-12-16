# Spec Delta

## ADDED Requirements

### Requirement: The -test module SHALL assert the generated toolchain on the generated trees
The `-test` module SHALL run a JUnit harness over the generated JSL test-model tree and a toolchain variant tree generated with non-default toolchain parameters. It SHALL assert the wrapper files, the committed toolchain files, the line endings, the `judo.sh` static contract, the `.sdkmanrc` content, the single version source, wrapper-only docs and the completeness of the Windows batch files.

#### Scenario: Bare mvn regression
- **WHEN** a generated README or script contains a bare `mvn` command, or `judo.sh` calls `mvnd` outside the `JUDO_MVN` selection
- **THEN** the build fails

#### Scenario: Truncated batch script
- **WHEN** `pnpmw.cmd` calls a label it does not define, or no longer runs `pnpm.cjs` with `%*`
- **THEN** the build fails

### Requirement: The -test build SHALL execute the generated wrappers in an isolated POSIX environment
A surefire execution `smoke-run` (skipped on Windows and with `-DskipSmokeRun`) SHALL run the generated `mvnw`, `pnpmw` and `judo.sh` in an isolated environment: `PATH` without `mvn`, decoy `node`/`pnpm`, recording `mvnd` and `sdk` stubs, isolated `MAVEN_USER_HOME`, the Maven distribution served from the build's local repository, the outer settings in `MAVEN_ARGS`. It SHALL cover Maven selection, `judo.sh version`, sdkman behaviour, `pnpmw` provisioning and pinning, and `generate-root`.

#### Scenario: Maven selection of judo.sh
- **WHEN** the smoke run exercises `judo.sh`
- **THEN** it covers the mvnd default, mvnd that only `sdk env` provides, the fallback to `mvnw` with one notice, `JUDO_MVN=mvnw`, explicit mvnd present and missing, and rejected values

#### Scenario: Smoke deviation fails the build
- **WHEN** a generated script uses a global `mvn`, `node` or `pnpm`, or calls sdkman although `JUDO_SDKMAN=0`
- **THEN** the smoke run fails the build
