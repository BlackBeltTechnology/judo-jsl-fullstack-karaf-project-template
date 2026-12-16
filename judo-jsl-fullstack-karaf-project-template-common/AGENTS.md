# judo-jsl-fullstack-karaf-project-template-common — template records

| File | Purpose |
|---|---|
| `src/main/java/hu/blackbelt/judo/jsl/fullstack/karaf/project/archetype/StoredVariableHelper.java` | `shouldGenerate*()` flags plus the toolchain accessors `toolchainMavenVersion`, `toolchainMavenRepoUrl` (no trailing slash), `toolchainNodeVersion`, `toolchainPnpmVersion`, `toolchainFrontendPluginVersion`, `toolchainSdkmanJava`, `toolchainSdkmanMvnd`: parameter (trimmed) or the one default (`DEFAULT_*` constants; 3.9.10, Central, 24.13.1, 10.15.0, 1.12.1, 21.0.7-zulu, 1.0.2). Defaults equal the ESM template. See change: project-local-toolchain. |
| `src/test/java/hu/blackbelt/judo/jsl/fullstack/karaf/project/archetype/ToolchainHelperTest.java` | Defaults, parameters winning, blank = unset, trailing slash dropped. See change: project-local-toolchain. |
