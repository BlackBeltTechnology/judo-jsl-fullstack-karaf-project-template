# Spec Delta

## ADDED Requirements

### Requirement: StoredVariableHelper SHALL expose the shared toolchain defaults
`StoredVariableHelper` SHALL provide `toolchain*` accessors (Maven version and repository URL, node, pnpm, frontend-maven-plugin, sdkman JDK and mvnd). Each returns the matching generator parameter, trimmed, or the single template default when the parameter is unset or blank. The defaults SHALL equal those of the ESM template.

#### Scenario: Defaults
- **WHEN** no toolchain parameter is set
- **THEN** Maven is `3.9.10` from `https://repo.maven.apache.org/maven2`, node `24.13.1`, pnpm `10.15.0`, frontend-maven-plugin `1.12.1`, JDK `21.0.7-zulu`, mvnd `1.0.2`

#### Scenario: Parameters win
- **WHEN** `mavenVersion=3.9.11`, `mavenRepoUrl=https://nexus.example/maven2/`, `sdkmanJava=21.0.8-tem`, `sdkmanMvnd=1.0.3`, `nodeVersion=22.14.0`, `pnpmVersion=9.15.9` are set
- **THEN** the accessors return those values (the repository without the trailing slash), and the frontend-maven-plugin version stays the default
