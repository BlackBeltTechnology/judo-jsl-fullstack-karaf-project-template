# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-common/src/main/java/hu/blackbelt/judo/jsl/fullstack/karaf/project/archetype`

Java helpers of the archetype generator, both annotated `@TemplateHelper`. `StoredVariableHelper` holds the generator flags and toolchain pins; `JslProjectHelper` holds naming and frontend utilities.

| File | Purpose |
| --- | --- |
| `JslProjectHelper.java` | Naming and frontend helpers: `plainName`, `pathName`, `filePathName`, `packageName`, `modelName`, `fqClassWithoutModel`, `keycloakThemeFolder`, `isReact`, `frontendTypePostfix`. `packageName` returns `null` unless the name has more than two `::` tokens. `fqClass` is `@Deprecated`. `capitalizeEL` swallows all exceptions silently. |
| `StoredVariableHelper.java` | Reads flags and pins from `ThreadLocalContextHolder`. Flags default `true` except the E2E, Keycloak theme, launcher, single-actor and `isGenerateOpenApiAnnotations` flags (`false`). `toolchainFrontendPluginVersion()` is constant. `toolchainSdkmanJava()` accepts Java major 21 (default) and 25 (`SUPPORTED_JAVA_MAJOR_VERSIONS`), other: SEVERE log + `IllegalArgumentException`. `toolchainJavaMajorVersion()` is tag of Docker base images (`docker`, `schema`). See change: JNG-6592. `shouldGenerateSingleActorApplication()` throws `IllegalArgumentException` if `generateWebrootModule` is set (any value) and `generateWebrootContent` is `"true"`. |
