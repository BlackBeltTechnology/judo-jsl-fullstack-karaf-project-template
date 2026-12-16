# judo-jsl-fullstack-karaf-project-template-test — records

JUnit harness over the generated JSL trees (`target/test-classes/jsl/{root,variants/toolchain}`) and the POSIX smoke run (surefire execution `smoke-run`, `-DskipSmokeRun`, skipped on Windows). Sources: `src/test/java/hu/blackbelt/judo/jsl/fullstack/karaf/project/test/`. See change: project-local-toolchain.

| File | Purpose |
|---|---|
| `pom.xml` | Generator executions for the default tree and the `toolchain` variant (non-default `mavenVersion`, `mavenRepoUrl`, `sdkmanJava`, `sdkmanMvnd`, `nodeVersion`, `pnpmVersion`); `dependency:get` of `apache-maven:zip:bin` and `maven-help-plugin` into the local repo; surefire `default-test` (excludes `*Smoke*Test`) + `smoke-run`. |
| `src/test/java/.../GeneratedTrees.java`, `Poms.java` | Tree access (`root()`, `tree("variants/..")`, `trackedFiles`, `generatorBlock`) and XPath over generated poms. |
| `src/test/java/.../SmokeEnv.java` | Isolated environment: allow-listed PATH symlinks, failing decoy `node`/`pnpm`, recording `mvnd`/`sdk` stubs, isolated `MAVEN_USER_HOME`, `MVNW_REPOURL=file://<local repo>`, `MAVEN_ARGS` of the outer build; copy of the generated root; `recordMaven`, `fixtureModule`, `run`; `withWarmLocalRepository` (online `./pnpmw -v` seed: frontend plugin + node/pnpm archives in the local repo, precondition of offline `-o` runs; CI has an empty repo). See change: JNG-6469 CI. |
| `src/test/java/.../GeneratedTreesHarnessTest.java`, `SmokeHarnessTest.java` | Harness self-checks (empty check lists). |
| `src/test/java/.../WrapperFilesTest.java` | TP-3, TP-7, TP-12, TP-15, TP-30: wrapper files/URLs (POSIX permission check skipped on Windows via `assumeFalse`), committed toolchain files, line endings, `.gitattributes` hook, template repo line endings, `.sdkmanrc`. |
| `src/test/java/.../ToolchainVersionsTest.java` | TP-36: one version source, e2e keeps `.nodejs/e2e`. |
| `src/test/java/.../JudoShContractTest.java` | TP-20, TP-66 (+ usage text): no bare `mvn`, `mvnd` only in `resolve_maven`, `JUDO_MVN` validated first, no masked `local`, wrapper-only docs. |
| `src/test/java/.../WindowsScriptsTest.java` | Static completeness of `pnpmw.cmd` and `mvnw.cmd` (labels, `%*`, exit code); `for /f` commands starting with a quote use `call`; subroutine labels (`:check`, `:install`, `:run`) not reached by fall-through, `:run` last; `pnpmw.cmd.hbs` byte-identical to ESM's (skipped via assumption when the sibling ESM checkout is absent). See change: JNG-6469. |
| `src/test/java/.../JudoShSmokeTest.java`, `WrapperSmokeTest.java` | TP-25, TP-27, TP-34, TP-5, TP-46 (warms the local repo, then runs `-o`) + generate-root one-run exclusion change (executed by `smoke-run`). |
