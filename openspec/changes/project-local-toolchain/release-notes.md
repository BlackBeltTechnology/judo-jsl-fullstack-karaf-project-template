# Release notes: project-local toolchain (JNG-6469), JSL Karaf fullstack template

Generated projects now carry their own tools: the Maven wrapper (`./mvnw`), a pnpm wrapper (`./pnpmw`) and a sdkman
configuration that pins only the JDK and the Maven daemon. `judo.sh` builds with `mvnd` by default (`JUDO_MVN=mvnw` switches to `./mvnw`). Nothing has to be
installed globally except Docker.

## What is new in a generated project

| File | What |
|---|---|
| `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties` | Maven wrapper, script-only (no jar). Maven `3.9.10` from Maven Central by default. |
| `pnpmw`, `pnpmw.cmd` | pnpm wrapper. Runs the pinned pnpm and Node from `.nodejs/`, installing them through `./mvnw` when missing or stale. |
| `.gitattributes` | `*.cmd` stay CRLF, `mvnw`, `pnpmw`, `*.sh` stay LF. Project rules go into a fragment (below). |
| `.sdkmanrc` | now a template: `java=` and `mvnd=` only, no `maven=`. |

All seven files are **committed** (they are no longer listed in the generator block of `.gitignore`). `.nodejs/` stays ignored.

New generator parameters (`generator-parameter.properties`):

| Parameter | Default | Effect |
|---|---|---|
| `mavenVersion` | `3.9.10` | Maven the wrapper downloads |
| `mavenRepoUrl` | `https://repo.maven.apache.org/maven2` | repository (internal mirror); a machine can still override it with `MVNW_REPOURL` |
| `sdkmanJava` | `21.0.7-zulu` | JDK in `.sdkmanrc` |
| `sdkmanMvnd` | `1.0.2` | mvnd in `.sdkmanrc` |
| `nodeVersion`, `pnpmVersion` | `24.13.1`, `10.15.0` | unchanged parameters; now the **single source** of every node/pnpm pin (`frontend-react` and `e2e` poms, `pnpmw`, `pnpmw.cmd`, the e2e generator parameters) |

`judo.sh`:

* `judo.sh` keeps building with `mvnd` by default (the daemon of `.sdkmanrc`, much faster for daily work); `JUDO_MVN=mvnw` builds with `./mvnw` instead,
  and `judo.sh` falls back to `./mvnw` (one stderr notice) when no `mvnd` is available. Version evaluation, the gitignore/checksum refresh after
  `generate-root` and `pnpmw` provisioning always use `./mvnw`; no global `mvn` is ever invoked (see below);
* `JUDO_MVN` is checked first (syntax only), before the usage text, before `judo.properties` is read and before sdkman or Maven run; the Maven is selected right before the first Maven call;
* `./judo.sh version` prints the project version (and nothing else) from any directory;
* sdkman runs from the project root and only installs what is missing; `JUDO_SDKMAN=0` skips every sdkman call;
* after `generate-root` it runs the gitignore sync and the checksum once more, so a changed exclusion list applies in one run;
* informational output goes to stderr.

To run `./mvnw` or `./pnpmw` directly in a terminal, select the project's JDK first: `sdk env` in the project root (or
sdkman's `sdkman_auto_env=true`). `judo.sh` does this itself for its own process.

The `e2e` module keeps its own Node install directory `.nodejs/e2e` (parallel builds, JNG-6459); `pnpmw` uses the shared
`.nodejs` of the `frontend-react` module. The JSL template has no custom-frontend slot: `web-root` is unchanged.

## Upgrade an existing project

1. **Move your `.gitattributes` rules first**, if the project has its own `.gitattributes`: the generated file replaces it. Put the
   rules (for example `*.psd filter=lfs diff=lfs merge=lfs -text`) into `generator-overrides/gitattributes.extra-rules.fragment.hbs`.
2. `./judo.sh update`
3. `./judo.sh generate-root`, then **`./judo.sh generate-root` a second time**. The first run still executes the previous `judo.sh`
   and root pom (`update` only bumps the template version), so the first run lists the new files in the generator block of
   `.gitignore`; the second run (new `judo.sh`, new pom) removes them. Later template upgrades need one run.
4. A normal `./judo.sh generate`.
5. **Commit the new toolchain files**: `git add mvnw mvnw.cmd pnpmw pnpmw.cmd .mvn/wrapper .sdkmanrc .gitattributes`, plus the changed
   `.gitignore`, `judo.sh`, poms and READMEs.

### Things that change under you

* **A hand-made Maven wrapper is replaced** by the generated one on the first generation. If it pointed at an internal mirror or another
  Maven, set `mavenRepoUrl` / `mavenVersion` in `generator-parameter.properties` (or export `MVNW_REPOURL` per machine). A leftover
  `.mvn/wrapper/maven-wrapper.jar` is unused and can be deleted.
* **Maven selection of `judo.sh`** (`JUDO_MVN`). Nothing to do for mvnd users: unset (or empty) still means `mvnd`, which uses its own embedded
  Maven, not `mavenVersion`. `JUDO_MVN=mvnw` (also `mvnw.cmd` or the project's own `mvnw` path) selects `./mvnw`; `JUDO_MVN=mvnd` (file name
  `mvnd`, `mvnd.cmd` or `mvnd.exe`, a path is fine) requires mvnd and fails naming `JUDO_MVN=mvnw` when it cannot be executed; anything else
  is rejected before anything runs. `JUDO_MVN` selecting a tool and the fallback each print one stderr notice, the default mvnd none. `version`,
  `status` and `stop` select no Maven. (The earlier note of this change, "mvnd is opt-in", is withdrawn.)
* **CI without sdkman**: `export JUDO_SDKMAN=0` and provide the JDK yourself.
* **Full overrides shadow the change.** Merge by hand, or delete the override:
  * a full override of `judo.sh.hbs`, or `judo.sh` / `.sdkmanrc` in `.generator-ignore`: merge the new Maven selection, sdkman function and
    `refresh_root_gitignore` from the generated `judo.sh` into yours;
  * a full override of the root `pom.xml.hbs` keeps its old `ignoredFiles`: add the seven toolchain files to it;
  * `README`/script overrides keep their old bare `mvn` commands until you edit them.
* **Pins in module poms**: the `node-version` / `pnpm-version` properties of `frontend-react` and `e2e` stay in the poms. Overriding
  them in a module makes `pnpmw` (or the other module) replace that module's `.nodejs` content: unsupported, change the generator parameters instead.

## Rollback

Pin the previous template version in `judo-version.properties` (what `./judo.sh update` changed) and run `./judo.sh generate-root` **twice** again.
The tracked toolchain files are deleted by the generator, `judo.sh` returns to sdkman's Maven/mvnd, and the exclusion list goes back (the
second run cleans the block). Delete the committed toolchain files afterwards if the generator did not (a modified file is reported, not deleted).

## Known limits

* `pnpmw.cmd` and `mvnw.cmd` are checked statically (complete labels, `%*`, exit code) but not run by automated Windows tests; Git Bash users use
  `pnpmw`. `pnpmw.cmd` cannot `exec`, so Ctrl-C behaves like in any batch file.
* Two concurrent first uses of `pnpmw` (or `pnpmw` during a first Maven build) install into the same `.nodejs` and can race; the versions are identical,
  so the second run just repeats the installation.
* `model_dir` in `judo.properties` pointing elsewhere than the project root is reported as unsupported for the toolchain (warning).
* Interactive use (dev server, watch mode, `node --inspect`, Ctrl-C) and Windows are verified manually (master test plan TP-47, TP-48, TP-18, TP-73).
