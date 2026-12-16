## Why

This change is part of the multi-module feature: **project-local-toolchain**

### Master Feature Context
> Master change for feature `project-local-toolchain` (JNG-6469, branch `feature/JNG-6469_ProjectLocalToolchain`).
> Module changes (template-local deltas, created or continued at ship time by the orchestra planner):
> - `template/judo-esm-fullstack-project-template`: draft exists (`template-resources`, `template-test`). It also needs
>   `template-application` (web-root custom-frontend slot) and `template-helpers` (`mavenVersion`, node/pnpm defaults,
>   `customFrontendDir`/`customFrontendDist`). Align it with this master change at ship time.
> - `template/judo-jsl-fullstack-karaf-project-template`: `root-templates`, `application-templates`, `template-helpers`,
>   `template-integration-tests`.
> - `template/judo-ui-react-template`: `application-structure`, `code-generation`, `integration-testing`.
> - `template/judo-ui-e2e-template`: `playwright-template-generator`, `playwright-template-itest`.
> - `runtime/judo-tatami-tests`, `runtime/judo-tatami-jsl-tests`: generator-template and reference projects.
>
> Scope (prospective, confirmed at branch fan-out): `judo-ui-react-template` (rank 6), `judo-ui-e2e-template` (rank 7),
> `judo-esm-fullstack-project-template` and `judo-jsl-fullstack-karaf-project-template` (rank 10),
> `judo-tatami-tests` and `judo-tatami-jsl-tests` (rank 11), `judo-versions` (rank 12, pins at closeout).

## Why

Generated JUDO projects depend on tools installed outside the project:

- Both fullstack templates generate a `judo.sh` that runs Maven through a global `mvnd` (ESM 13, JSL 12 call sites) and a global `mvn` (version evaluation). sdkman installs both machine-wide (`.sdkmanrc`: `maven=3.9.10`, `mvnd=1.0.2`). No Maven wrapper is generated.
- Node and pnpm are pinned only inside Maven (`.nodejs/`). Day-to-day frontend work (`pnpm dev`, vitest, biome, Playwright, `node --inspect`) runs on whatever global node and pnpm are installed.
- Generated React actor frontends ship `setup-node-env.sh`, which installs NVM globally with `curl | bash`. The Playwright e2e README tells users to install NVM, Node 18.15.0 and pnpm globally. Several generated READMEs and a helper script use bare `mvn`.

A real project (GhibliPOC) shows the drift: global node 24.15.0 vs pinned 24.13.1, `./mvnw test` not running the frontend tests, agents and pipelines calling bare `mvn`/`npm`. The rule for JUDO projects is **project-local wrappers only** (`./mvnw`, `./pnpmw`). `mvnd` is allowed only as an explicit opt-in. The templates own the build, so they must make the rule the default for new projects and reachable for existing ones through `./judo.sh update` + `./judo.sh generate-root`.

## What Changes

- **Maven wrapper (ESM, JSL, product-test reference roots)**: generated `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties` (script-only, `mavenVersion` default 3.9.10, i.e. today's Maven; mirrors via `MVNW_REPOURL`), committed together with `.sdkmanrc` and a new root `.gitattributes` (CRLF `.cmd`). Upgrade stays the standard `./judo.sh update` + `./judo.sh generate-root`. A hand-made wrapper is replaced.
- **`judo.sh` Maven selection** (change `mvnd-default`): `mvnd` is the default; `JUDO_MVN=mvnw` selects the project's `mvnw`, which is also the fallback with one stderr notice when no mvnd is available. Any other `JUDO_MVN` value is an error. Version evaluation uses `mvnw` against `MODEL_DIR` from any working directory. No behavioural break for mvnd users (the first draft of this change made mvnd an opt-in; withdrawn by `mvnd-default`).
- **sdkman**: generated `.sdkmanrc` pins only `java` and `mvnd`. `judo.sh` applies it from the project root (`sdk env install`), and `JUDO_SDKMAN=0` skips sdkman (CI, tests).
- **`pnpmw`**: generated root wrapper with the node/pnpm versions baked in. It provisions `.nodejs/` through `mvnw` only when needed, runs the pinned pnpm on the pinned node, keeps a real TTY on POSIX shells, works under Git Bash, and never lets pnpm switch to a `packageManager` version.
- **One version source**: every node/pnpm pin (module poms, `pnpmw`, React `.nvmrc`) and the frontend-maven-plugin version come from one default per template, overridable through `nodeVersion`/`pnpmVersion`. Pins stay in the modules, as `model-build-pipeline` requires and JNG-6459's separate JSL e2e directory needs.
- **Custom-frontend slot (ESM)**: opt-in `customFrontendDir` (+ `customFrontendDist`, default `dist`) makes `web-root` build a hand-written SPA in its own `.nodejs/web-root`: install/build before packaging, `test` in `test` (honours `skipTests` and `maven.test.skip`), `lint` in `verify`, e2e behind a profile. Conflicting or invalid settings are rejected at generation. It replaces full `web-root/pom.xml.hbs` overrides.
- **React actor frontends**: no more `setup-node-env.sh` (**BREAKING** for anyone running it by hand). The README writes every command as `pnpmw …` and names the expected pnpm/Node versions for other setups. No `packageManager` field.
- **Playwright e2e**: the README drops the global NVM/Node/pnpm instructions and the hard-coded Node version, and uses the project wrapper.
- **Generated docs and scripts**: root/application/module READMEs, `keycloak-theme/test-theme-with-compose.sh`, the `judo.sh` usage and (ESM) `AGENTS.md` use only `./judo.sh`, `./mvnw`, `./pnpmw`.
- **Product tests**: `judo-tatami-tests` and `judo-tatami-jsl-tests` mirror the root contract in their own generator-templates, regenerate and commit their reference projects, and stay green.
- **Verification by execution**: ESM and JSL template builds run a POSIX smoke test of the generated wrappers and `judo.sh` Maven selection (no global `mvn`, decoy global node/pnpm).

## Capabilities

### New Capabilities
- `project-toolchain`: the local build toolchain of a generated JUDO fullstack project. Covers the Maven wrapper, `judo.sh` Maven selection, the sdkman scope, `pnpmw` and the one-source node/pnpm versions, the custom-frontend lifecycle, the generated frontend/e2e modules' use of the project wrapper, generated docs/scripts, and the product-test reference roots.

### Modified Capabilities
- `model-build-pipeline`: the workflow-layout "unchanged" requirement allows the `project-toolchain` outputs, which change identically in both layouts. Module poms keep their node/pnpm properties.
- `actor-frontend-selection`: "HUMAN-only models are unaffected" refers to the reviewed baselines, which later capabilities may re-capture.

Template-local deltas live in the module changes listed above.

## Impact

- **Templates**: ESM/JSL `-root` (`judo.sh.hbs`, `pom.xml.hbs`, `sdkmanrc`, README, new wrapper and `pnpmw` templates, `fullstack-project.yaml`; `AGENTS.md.hbs` ESM). ESM/JSL `-application` (`sdkmanrc`, module poms' default source, READMEs, keycloak-theme script; ESM `web-root`). ESM/JSL `-common` helpers. `judo-ui-react-template` (`ui-react.yaml`, `setup-node-env.sh.hbs` removed, `README.md.hbs`, `package.json.hbs`, new test). `judo-ui-e2e-template` (`README.md.hbs`, itest check).
- **Product tests**: generator-templates and all committed reference projects of `judo-tatami-tests` (8) and `judo-tatami-jsl-tests` (1).
- **Generated projects**: after the upgrade steps, wrappers are present, `judo.sh`/poms/`.sdkmanrc` are rewritten, and an unmodified `setup-node-env.sh` is removed. Full overrides (`judo.sh.hbs`, `web-root/pom.xml.hbs`) must be merged by hand. `AGENTS.md` is one-shot and not updated in existing projects.
- **Out of scope**: `judo-jsl-springboot-archetype` (decided: not yet), override drift detection (`judo-generator-commons`), agent-side enforcement and overlay (JUDO pi plugin, follow-up of JNG-6380), JSL `customFrontendDir`, module developer scripts.
- **Compatibility / rollback**: custom-frontend slot is opt-in. `JUDO_MVN=mvnw` selects the wrapper. Pinning the previous template versions restores the old output.


### Module-Specific Context (judo-jsl-fullstack-karaf-project-template)
# judo-jsl-fullstack-karaf-project-template — module agent doctrine

## Module purpose

`judo-jsl-fullstack-karaf-project-template` is the *project skeleton factory* of
the JSL stack: consumed as a Maven dependency by
`judo-jsl-generator-maven-plugin`, it turns a JSL model declaration
(`hu.blackbelt.judo.meta.jsl.model` — `ModelDeclaration`, `TransferDeclaration`,
the actors declared on it) plus a set of template parameters into a complete,
buildable multi-module Maven project that runs as an OSGi application on Apache
Karaf. Where the UI generators emit source files into an existing project, this
one emits the project itself — parent POM, module POMs, build scripts,
configuration, container assembly and developer tooling.

A generated project, end to end: a `model` module carrying the JSL sources and
the ESM/RDBMS artifacts derived from them; a `schema` module with the Liquibase
migration set for the application database; `sdk` (the generated Java SDK for
the model) and `rest`/`internal` service layers; `interceptors` for
business-logic hooks around generated operations, with its own test source set;
`app` as the assembled application bundle with its own unit and integration
tests; `frontend-react` and `web-root` wiring in the React applications produced
by `judo-ui-react-template` (one per actor, plus the multi-actor landing root);
`e2e` holding the Playwright suites from `judo-ui-e2e-template`; a
`keycloak-theme` module with a login theme and its assembly; `karaf-features`
and `karaf-offline` producing the feature descriptors and the offline
repository the Karaf distribution boots from; and `docker` with the Dockerfile,
Karaf `bin` overrides and Compose stacks (`compose-develop`,
`compose-postgresql-https`) that bring the app, its database and Keycloak up
together. `judo.sh` / `judo.properties` and `.sdkmanrc` land at the project root
as the developer entry point, and a `generator-overrides` directory is emitted
so a project can override generated files without forking the templates.

None of it is unconditional. `StoredVariableHelper` exposes sixteen
`shouldGenerate*()` flags, and template registry entries carry a
`conditionExpression` (e.g. `#shouldGenerateSdkModule()`), so the same template
set produces a backend-only service, a single-actor app, or the full stack
depending on what the consuming POM asked for.

**Repository:** BlackBeltTechnology/judo-jsl-fullstack-karaf-project-template ·
**Artifact:** `judo-jsl-fullstack-karaf-project-template-parent`
(version `${revision}` = `1.0.0-SNAPSHOT`) · **OSGi export package:**
`hu.blackbelt.judo.jsl.fullstack.project.archetype` ·
**License:** EPL-2.0 or GPL-2.0 WITH Classpath-exception-2.0 · **Java:** 21 ·
**Build:** Maven 3.9.4+ with wrapper.

## Reactor map

The root `pom.xml` declares its `<modules>` inside the `modules` profile, active
by default and disabled with `-DskipModules=true`. Build order is the declared
order — `common` first, because both template modules call its helpers.

<modules>
  <module>judo-jsl-fullstack-karaf-project-template-common</module>
  <module>judo-jsl-fullstack-karaf-project-template-root</module>
  <module>judo-jsl-fullstack-karaf-project-template-application</module>
  <module>judo-jsl-fullstack-karaf-project-template-test</module>
</modules>

| Module | Packaging | What it contributes |
|---|---|---|
| `judo-jsl-fullstack-karaf-project-template-common` | `bundle` | The two helper classes every template calls, under `hu.blackbelt.judo.jsl.fullstack.karaf.project.archetype`. `JslProjectHelper` (`@TemplateHelper` on `StaticMethodValueResolver`) derives names and paths — `plainName()`, `pathName()`, `filePathName()`, `fqClass()`, `packageName()`, `capitalizeEL()` — and answers frontend questions: `resolveFrontendType()`, `isReact()`, `isMultipleFrontend()`, `keycloakThemeFolder()`. `StoredVariableHelper` (`@TemplateHelper` + `@ContextAccessor`) is the generation-decision surface: a `ThreadLocalContextHolder`-backed context exposing the sixteen `shouldGenerate*()` flags plus `getBaseUrl()`, `getAuthenticationUrl()`, `getSpecificationVersionNumber()`. |
| `judo-jsl-fullstack-karaf-project-template-root` | `bundle` | Templates for the *outer* generated project: the aggregator POM assembled from `pom.xml.*.fragment.hbs` fragments, the `judo.sh` launcher (emitted with explicit `rwxrwx---` permission) and `judo.properties`, `README.adoc`, `.sdkmanrc`, `.gitignore` / `.generator-ignore`, the `mvn/` build configuration and the `generator-overrides` hook — everything a developer meets before opening a module. Its `fullstack-project.yaml` is the manifest binding each template to an output path. |
| `judo-jsl-fullstack-karaf-project-template-application` | `bundle` | Templates for every module *inside* the generated project — `model`, `schema` (plus `schema/migration`), `sdk`, `rest`, `internal`, `interceptors` (with main and test source sets), `app` (with main and test source sets), `frontend-react` (per-actor and model wiring), `web-root`, `e2e` (per-actor and model wiring), `keycloak-theme` (login theme resources, CSS, assembly descriptor), `karaf-features` (feature XML under `src/main/feature`), `karaf-offline`, and `docker` (Dockerfile, `bin` overrides, `compose-develop`, `compose-postgresql-https`). Its own `fullstack-project.yaml` carries the `conditionExpression` per entry that makes the module set configurable. |
| `judo-jsl-fullstack-karaf-project-template-test` | `bundle` | The executable check: invokes `judo-jsl-generator-maven-plugin` in several executions with different template-parameter combinations, so the conditional flag matrix is proven to generate a coherent project rather than assumed to. |

## Build commands

```sh
# Run tests
mvn clean test

# Full build and install
mvn clean install

# Use Maven wrapper
./mvnw clean install

# Skip sub-modules (parent only)
mvn clean install -DskipModules=true

# Run a single test class
mvn clean test -pl judo-jsl-fullstack-karaf-project-template-test -Dtest=ClassName
```

### Maven profiles

| Profile | Purpose |
|---|---|
| `modules` | Active by default. Includes all 4 sub-modules. Disable with `-DskipModules=true`. |
| `sign-artifacts` | GPG-signs artifacts using `sign-maven-plugin`. |
| `release-dummy` | Deploys to local `/tmp/` directory for testing releases. |
| `release-judong` | Deploys to JUDO Nexus (`nexus.judo.technology`). |
| `release-central` | Deploys to Maven Central via Sonatype OSSRH with nexus-staging. |
| `generate-github-asciidoc-diagrams` | Renders AsciiDoc/PlantUML diagrams to PNG. |
| `update-source-code-license` | Updates EPL-2.0 license headers in all source files. |

## Technology stack

- **Java 21** — compiler source and target
- **Handlebars 4.1.2** (`com.github.jknack:handlebars`) — template engine for the `.hbs` files
- **`judo-generator-commons`** — `StaticMethodValueResolver`, `@TemplateHelper`, `@ContextAccessor`, `ThreadLocalContextHolder`
- **`hu.blackbelt.judo.meta.jsl.model`** — the JSL metamodel (`ModelDeclaration`, `TransferDeclaration`)
- **Spring Expression Language 5.0.0** — SpEL-based helper and condition expressions
- **Lombok 1.18.34** (`@Log`) · **SLF4J 2.0.16 / Logback 1.5.12** — logging

**Build & quality**

- Maven 3.9.4+ with wrapper (`mvnw` / `mvnw.cmd`)
- Apache Felix `maven-bundle-plugin` 5.1.9 — OSGi bundle packaging
- `flatten-maven-plugin` 1.5.0 — CI-friendly `${revision}` versioning
- Maven Surefire 3.5.1 — test execution with JDK 21 module opens
- JaCoCo 0.8.12 · SonarQube (`sonar-maven-plugin` 3.9.1.2184)
- Lombok Maven Plugin 1.18.20.0 — delombok for Javadoc generation

## Architecture pointers

- Each template module owns a `src/main/resources/fullstack-project.yaml` manifest listing every `.hbs` (or `copy: true`) template, its output `pathExpression`, optional file `permission`, `actorTypeBased` flag and `conditionExpression`. A new generated file starts there.
- The POM templates use a **fragment pattern**: `pom.xml.hbs` composes `pom.xml.*.fragment.hbs` parts (project definition, properties, dependency/plugin management, extra modules, distribution management, release profiles), so a consumer-visible POM change is usually a fragment change.
- Generated `frontend-react` and `e2e` install Node/pnpm via `frontend-maven-plugin` (defaults Node 24.13.1 / pnpm 10.15.0, same as judo-esm-fullstack-project-template); each owns its `node-install-dir`: `${maven.multiModuleProjectDirectory}/.nodejs` vs `.nodejs/e2e`. A shared dir lets parallel (`-T`) builds overwrite each other's binaries. See change: JNG-6459 (dir split, then Node 18.16/22.14 -> 24.13.1).
- `StoredVariableHelper` holds state in `ThreadLocalContextHolder` — thread-safe, but only if the context is bound and unbound around generation.
- Flag interdependencies are real constraints: `shouldGenerateSingleActorApplication()` throws `IllegalArgumentException` when combined with `generateWebrootModule`.
- Template parameters arrive through the consuming project's `judo-jsl-generator-maven-plugin` `<templateParameters>` configuration — almost all are mandatory.
- `judo-version-updater-maven-plugin` drives automated dependency version updates across the JUDO ecosystem.
- Build infrastructure: `.mvn/jvm.config` sets `-Xms1024m -Xmx2048m` plus JDK 21 module opens; `.mvn/extensions.xml` adds `wagon-file` and `wagon-webdav-jackrabbit`; the repo-root `logback-test.xml` configures test logging (console appender, INFO).
- [README.md](README.md) — usage guide with architecture diagram and example POM.
- [CONTRIBUTING.md](CONTRIBUTING.md) — development setup and submission guidelines.
- [.github/CIFLOW.md](.github/CIFLOW.md) — CI/CD pipeline documentation with flow diagrams.
- [judo-jsl-generator-maven-plugin](https://github.com/BlackBeltTechnology/judo-meta-jsl) — the plugin that consumes these templates.
- [judo-community CONTRIBUTING](https://github.com/BlackBeltTechnology/judo-community/blob/develop/CONTRIBUTING.adoc) — parent project contributing guide.

## Development environment

**Required:** Java 21 JDK · Maven 3.9.4+ (or `./mvnw`) · Docker (for the
generated project's development features).

**JVM flags for tests** (configured in surefire):

```
--add-opens java.base/java.lang=ALL-UNNAMED
--add-opens java.base/java.util=ALL-UNNAMED
--add-opens java.base/java.time=ALL-UNNAMED
```

## Git workflow

- **Main branch:** `develop` · **Release branch:** `master` (latest released sources)
- **Versioning:** `${revision}` = `1.0.0-SNAPSHOT`; develop builds use `major.minor.qualifier.YYYYMMDD_HHmmss_commitId_branchName`
- **Branching model:** GitFlow — `feature/JNG-xxx`, `release/x.y`, `bugfix/JNG-xxx`, `support/JNG-xxx`, `hotfix/JNG-xxx`
- **Rule:** every commit must reference a JIRA ticket (`JNG-xxx`)

## Scope guard — invariants an edit must not break

1. **This project never runs as an application.** It is consumed as a Maven dependency by `judo-jsl-generator-maven-plugin`, which processes its templates — reason about changes in terms of the *generated* project, not this one.
2. **Conditional generation is the contract.** Every template entry's `conditionExpression` and every `shouldGenerate*()` flag exists because some consumer builds without that module. Adding an unconditional file forces it on everyone.
3. **Never speculate about code you have not opened.** Read the referenced file before answering; ground every claim in it.
4. **Keep changes minimal and DRY.** Smallest edit that works; a pattern repeated across templates belongs in a fragment or a shared helper.
5. **Implement test-first.** Express the expected generation outcome as a failing test in the test module, then make it pass.
6. **Check in before a major change.** Explain the plan and get it verified before large or structural edits, and summarise what changed after each step.

<!-- dox-doctrine -->
## Documentation Update Protocol (WRITE discipline)

Per-directory `AGENTS.md` files form a tree. Each directory `AGENTS.md` is the
per-file record for the files in that directory. This module-root `AGENTS.md`
holds doctrine + architecture pointers only — never a per-file index.

**Keep the root lean.** This file loads into every agent turn — every byte costs
tokens on every turn. A verbose root file buries the rules the model must follow
(signal dilution) and measurably degrades adherence; a lean file keeps doctrine
salient. Default assumption: your update does NOT belong in the root — route it
by the table below.

**Route every doc update by kind:**

| Kind of update | Goes in |
|---|---|
| New file in a directory, or its per-file detail / change history | Nearest directory `AGENTS.md`. Add a `` | `<basename>` | <purpose> | `` row, path-alphabetical. |
| Data flow, protocol, architecture rationale | `docs/architecture.md` or a `docs/<topic>.md` |
| End-user / developer setup | `README.md` |
| Cross-cutting rule every agent needs every turn (rare) | this module-root `AGENTS.md` |

**Read before editing (chain walk).** Before editing a file, read the nearest
`AGENTS.md` chain root→leaf so you know the file's recorded purpose, contracts,
and change history. Do not edit blind.

**Update after editing (closeout pass).** After changing a file, update its row
in the nearest directory `AGENTS.md`: find the file's row, update its purpose in
place; if absent, add it in path-alphabetical order. New directory → scaffold
its `AGENTS.md`. One row per file. The purpose carries a one-line summary, key
exported symbols, contracts/invariants, and `See change: <id>` history.

**Row style (caveman).** Short declarative fragments. Drop articles. Subject →
verb → object, present tense. One fact per row. Prefer concrete tokens (paths,
symbols, env vars) over prose. Keep identifiers verbatim.

**Size rule — split an over-large directory `AGENTS.md` file-based.** pi
auto-injects a directory `AGENTS.md` on every turn when cwd sits at/below it, so
an over-large directory `AGENTS.md` is not supported. Split it file-based: a row
exceeding the length threshold promotes to a per-file `<File>.AGENTS.md`
sidecar carrying that file's full detail (including every `See change:`). The
sidecar is pull-only — its name is not `AGENTS.md`, so pi never auto-injects it
— yet it stays search-indexed (`agents` doc_type). The directory `AGENTS.md`
keeps a one-line summary plus a `→ see `<File>.AGENTS.md`` pointer. Rows within
the threshold stay verbatim (lossless).

## Finding docs (READ discipline)

`kb_*` tools are faster and cheaper than raw search — they return a one-line
purpose + key exports per file, not raw bytes. **This fires on the ACTION, not
the intent** — before you `grep`/`rg` for a symbol, `cat`/read a file to learn
what it does, or chase an import, the kb call goes first. It fires **even
mid-task when you already know the file**; knowing the file does not exempt you.
When your reflex is the left column, run the right column instead:

| You're about to… | Do this FIRST instead |
|---|---|
| `grep -rn "SymbolName" src/` — find where a fn / type / const lives | `kb_search --doc-type agents "SymbolName"` — tree indexes key exports per file |
| `grep -rn "feature\|topic" src/` — how does X work / where's X handled | `kb_search "feature topic"` |
| `cat` / read a file just to learn its purpose before editing | `kb agents <path>` — one-line purpose + exports + change history |
| chase imports / callers across files | `kb_neighbors <path\|heading>` |
| read one doc section in full | `kb_get <path> <section>` |

**Fall-through (explicit):** if the kb call returns nothing relevant, `rg` /
source read is allowed — then add the missing directory `AGENTS.md` row per the
WRITE discipline. kb does NOT replace grep; it goes first.

## commons-lang3 (JNG-6430)

Helpers use `org.apache.commons.lang3.StringUtils` (`capitalize`/`uncapitalize`); root `pom.xml` shared `<dependencies>` adds `commons-lang3:3.14.0` next to `handlebars`. Was handlebars' shaded `com.github.jknack.handlebars.internal.lang3`, absent in handlebars 4.4.0 → `NoClassDefFoundError` when a newer handlebars wins on the generator classpath.


## What Changes

Changes specific to `judo-jsl-fullstack-karaf-project-template` as part of the project-local-toolchain feature.
See design.md and tasks.md for implementation details.
