## Tasks for judo-jsl-fullstack-karaf-project-template

Part of feature: **project-local-toolchain**

## 4. judo-jsl-fullstack-karaf-project-template (rank 10)

Verify with `./mvnw clean install` in the template repo. **No in-module test exemplar exists** (the `-test` module only runs generator executions, its verifier is commented out). Task 4.0.1 creates the harness; folded tests copy glue from the ESM template's `PipelineLayoutTest.java`/`GeneratedTrees.java` (cross-module exemplar, flagged as new infra in the test plan).

### 4.0 Harness first (new infra)
- [x] 4.0.1 Add a surefire JUnit harness to `-test` that reads the generated JSL test-model tree (helpers modelled on ESM `GeneratedTrees`), plus a variant execution with the TP-2 parameters. Verify an empty test runs green over the generated tree.
- [x] 4.0.2 Add the POSIX smoke-run step (same environment as ESM 3.0.1, Maven distribution resolved into the local repo). Verify an empty check list runs green.

### 4.1 Tests first (fail on the current template)
- [x] 4.1.1 Add unit test: wrapper files and URLs — copy harness glue from ESM `PipelineLayoutTest.java` (via 4.0.1); Triple: JSL model with defaults and with `mavenVersion=3.9.11`, `mavenRepoUrl=https://nexus.example/maven2` / inspect / files as in TP-1, URLs as in TP-1/TP-2 (test-plan #TP-3)
- [x] 4.1.2 Add itest test: wrapper works without global Maven — copy harness glue from the smoke-run step (4.0.2); Triple: generated JSL project, smoke env / `./mvnw -v` / exit 0, `Apache Maven 3.9.10` (test-plan #TP-5)
- [x] 4.1.3 Add unit test: toolchain files committed — copy harness glue from ESM `PipelineLayoutTest.java`; Triple: JSL generated / `ignoredFiles` + `.gitignore` / ⊇ 7 files, none in block, `.nodejs` ignored (test-plan #TP-7)
- [x] 4.1.4 Add unit test: generated line endings — copy harness glue from ESM `PipelineLayoutTest.java`; Triple: JSL on Linux / bytes / `.cmd` CRLF, scripts LF, four `.gitattributes` rules (test-plan #TP-12)
- [x] 4.1.5 Add unit test: template repo line endings — copy harness glue from ESM `FeatureVersionsTest.java`; Triple: JSL repo / `git ls-files --eol` + `.gitattributes` / `.cmd.hbs` `i/crlf`, scripts `i/lf` (test-plan #TP-15)
- [x] 4.1.6 Add unit test: `judo.sh` static contract — copy harness glue from ESM `PipelineLayoutTest.java`; Triple: JSL `judo.sh` / scan / no bare `mvn`, no `install_maven_wrapper`, `mvnd` only in the `JUDO_MVN` selection functions, `JUDO_MVN` validation before the usage text, the profile and `setup_sdkman`, lazy `resolve_maven` after sdkman (test-plan #TP-20; mvnd-default)
- [x] 4.1.7 Add itest test: Maven selection matrix — copy harness glue from the smoke-run step; Triple: mvnd stub (on `PATH`, or only via `sdk env`) and `mvnw` recorder; `JUDO_MVN` unset (with / without mvnd) / `mvnw` / `mvnd` / abs-path `mvnd` / explicit mvnd missing / empty / `mvn` / cheap `./judo.sh build`, `update`, `version` / stub resp. recorder used, one stderr notice for the fallback and explicit selections (none for the default mvnd), explicit missing mvnd exit ≠ 0 naming `JUDO_MVN=mvnw`, rejected values exit ≠ 0 naming `JUDO_MVN` with no Maven or sdk call (test-plan #TP-25; mvnd-default)
- [x] 4.1.8 Add itest test: version from another directory on first use — copy harness glue from the smoke-run step; Triple: fresh `MAVEN_USER_HOME` / `cd /tmp && <root>/judo.sh version` / stdout exactly the version (test-plan #TP-27)
- [x] 4.1.9 Add unit test: `.sdkmanrc` content — copy harness glue from ESM `PipelineLayoutTest.java`; Triple: defaults and `sdkmanJava=21.0.8-tem`, `sdkmanMvnd=1.0.3` / read / `java=21.0.7-zulu`,`mvnd=1.0.2` resp. variant, no `maven=` (test-plan #TP-30)
- [x] 4.1.10 Add itest test: sdkman behaviour — copy harness glue from the smoke-run step; Triple: stub sdk installed / missing mvnd / `JUDO_SDKMAN=0` with `update` / cwd root + `sdk env` only; `sdk env install` after failure; no call at all (test-plan #TP-34)
- [x] 4.1.11 Add unit test: one version source — copy harness glue from ESM `PipelineLayoutTest.java`; Triple: `nodeVersion=24.13.1`, `pnpmVersion=10.15.0` and defaults / all pins incl. `pnpmw*` / equal, defaults identical, e2e `node-install-dir` stays `.nodejs/e2e` (test-plan #TP-36)
- [x] 4.1.12 Add itest test: pnpmw behaviour — copy harness glue from the smoke-run step; Triple: decoys, fixture module / `pnpmw -v`, `-C <fixture> exec node -v`, exit 3, `packageManager: pnpm@9.0.0`, fresh/reuse/stale `.nodejs`, unreachable repo / no JDK, `MAVEN_ARGS -o` / as TP-38…TP-45 (test-plan #TP-46)
- [x] 4.1.13 Add unit test: generated docs/scripts wrapper-only — copy harness glue from ESM `PipelineLayoutTest.java`; Triple: JSL / scan READMEs, keycloak script, usage / no bare tool commands, `mvnd` only with `JUDO_MVN`, mvnd named as the default (test-plan #TP-66; mvnd-default)
- [x] 4.1.14 Add unit test: generated Windows batch files are complete — static check (orchestrator review finding): every `call`/`goto` label exists, `pnpmw.cmd` runs `pnpm.cjs` with `%*` and passes `%ERRORLEVEL%` on, `mvnw.cmd` hands over with `%*` (test-plan #TP-12 companion; Windows runtime stays manual-only)
- [x] 4.1.15 Add itest test (added with the implementation, not failed-first): later `ignoredFiles` change applies in one `./judo.sh generate-root` with real Maven — mirrors ESM TP-10 for the JSL `refresh_root_gitignore` (spec "Later regenerations stay clean"; no JSL TP row)

### 4.2 Implementation (D8 = D1–D6 + docs)
- [x] 4.2.1 Helpers in `-common`: `mavenVersion`, `mavenRepoUrl`, node/pnpm/plugin defaults, `sdkmanJava`/`sdkmanMvnd`. Verify the helper-backed render checks.
- [x] 4.2.2 Root templates: `mvnw*`, wrapper properties, `pnpmw*`, `gitattributes` (+ fragment hook), templated `sdkmanrc`, with contents identical to ESM. Delete the unregistered application `sdkmanrc`. Verify TP-3, TP-12, TP-30.
- [x] 4.2.3 Register the new root outputs in the root `fullstack-project.yaml` with executable bits (registry change, separate task). Verify TP-3, TP-7.
- [x] 4.2.4 Root `pom.xml.hbs` `ignoredFiles` + 7 files. Verify TP-7.
- [x] 4.2.5 `judo.sh.hbs`: same changes as ESM 3.3.7 (`validate_judo_mvn` first, lazy `resolve_maven`, mvnd default, `JUDO_MVN=mvnw`, `./mvnw` fallback; mvnd-default). Verify TP-20, TP-25, TP-27, TP-34.
- [x] 4.2.6 Application poms (`frontend-react`, `e2e`): versions from the shared default; e2e keeps `.nodejs/e2e`; e2e generator gets `nodeVersion`/`pnpmVersion`. Verify TP-36.
- [x] 4.2.7 READMEs and `keycloak-theme/test-theme-with-compose.sh` wrapper-only. Verify TP-66.
- [x] 4.2.8 Repo `.gitattributes` + renormalisation. Verify TP-15.
- [x] 4.2.9 Module OpenSpec change with deltas for `root-templates`, `application-templates`, `template-helpers`, `template-integration-tests`, and release notes (same upgrade text as ESM, no custom-frontend part). Verify `openspec validate --strict` in the module.
- [x] 4.2.10 Full `./mvnw clean install` green; update directory `AGENTS.md` rows.

