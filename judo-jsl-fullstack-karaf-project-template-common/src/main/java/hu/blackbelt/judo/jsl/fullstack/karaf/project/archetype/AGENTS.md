# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-common/src/main/java/hu/blackbelt/judo/jsl/fullstack/karaf/project/archetype`

Java helpers of the archetype generator, both annotated `@TemplateHelper`. `StoredVariableHelper` holds the generator flags and toolchain pins; `JslProjectHelper` holds naming and frontend utilities.

| File | Purpose |
| --- | --- |
| `JslProjectHelper.java` | Naming and frontend helpers: `plainName`, `pathName`, `filePathName`, `packageName`, `modelName`, `fqClassWithoutModel`, `keycloakThemeFolder`, `isReact`, `frontendTypePostfix`. `packageName` returns `null` unless the name has more than two `::` tokens. `fqClass` is `@Deprecated`. `capitalizeEL` swallows all exceptions silently. |
| `StoredVariableHelper.java` | Reads flags and pins from `ThreadLocalContextHolder`. Flags default `true` except `shouldGenerateE2EModule`, `shouldGenerateKeycloakTheme`, `shouldGenerateLauncherModule`, `shouldGenerateSingleActorApplication` (`false`). `toolchainFrontendPluginVersion()` is a constant. `shouldGenerateSingleActorApplication()` throws `IllegalArgumentException` if webroot module is set and webroot content is on. |
