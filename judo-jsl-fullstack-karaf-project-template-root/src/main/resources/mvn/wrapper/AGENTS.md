# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-root/src/main/resources/mvn/wrapper`

Template of the Maven wrapper properties that the generated project commits as `.mvn/wrapper/maven-wrapper.properties`. Its Maven version and repository come from the toolchain parameters.

| File | Purpose |
| --- | --- |
| `maven-wrapper.properties.hbs` | Template: `wrapperVersion=3.3.2`, `distributionType=only-script`, and `distributionUrl` built from `toolchainMavenRepoUrl` and `toolchainMavenVersion`. Sets no SHA-256 checksum key. ASF license header kept. |
