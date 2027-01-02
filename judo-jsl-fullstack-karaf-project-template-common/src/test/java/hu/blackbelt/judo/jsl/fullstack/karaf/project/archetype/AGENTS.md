# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-common/src/test/java/hu/blackbelt/judo/jsl/fullstack/karaf/project/archetype`

JUnit 5 tests of the archetype helpers in the matching `src/main/java` package. One test class, for the toolchain getters of `StoredVariableHelper`.

| File | Purpose |
| --- | --- |
| `ToolchainHelperTest.java` | `javaMajorVersionFollowsSdkmanJava`, `unsupportedJavaIsRejected`: `sdkmanJava` major 21/25 accepted, other rejected with both versions named (JNG-6592). Test `toolchainDefaultsAndParameters` of the `StoredVariableHelper` toolchain getters: defaults, overrides, trailing-slash removal from `mavenRepoUrl`, blank values fall back to defaults. `@AfterEach` rebinds an empty context. Javadoc cites TP-3, TP-30 and TP-36 in the -test module; the test does not check them. Not failed-first, per its javadoc. |
