# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-root/src/main/resources`

Templates of the generated project root. `fullstack-project.yaml` maps each output file to its template and marks copied files with `copy: true`. `pom.xml.*.fragment.hbs` files are partials of `pom.xml.hbs`, except `extra-dependency-management` and `extra-modules`, which no template in this directory includes.

| File | Purpose |
| --- | --- |
| `README.adoc.hbs` | Handlebars template for the generated `README.adoc`: build, start, stop and status commands, `JUDO_MVN` and `JUDO_SDKMAN`, Maven profiles and module layout. The model section ends with `It also attach am OSGi bundles:` and no list. |
| `compose-dev.properties` | Copied properties file for the development compose environment: `runtime=compose` and `compose_env=compose-develop`. Contains only these two keys and the license header. |
| `compose-full.properties` | Copied properties file for the full compose environment: `runtime=compose` and `compose_env=compose-postgresql-https`. Contains only these two keys and the license header. |
| `fullstack-project.yaml` | Generator template descriptor: a `templates:` list with `name`, `pathExpression`, `templateName` and optional `permission`, `actorTypeBased`, `copy`. `mvnw` and `pnpmw` get `permission: rwxrwx---`. `judo.sh` also gets that permission. |
| `generator-parameter.properties.hbs` | Template of `generator-parameter.properties` with no Handlebars expressions. Sets `frontendType=react`, `javaCompiler=ecj`, Docker image tags and the `generate*Module` switches; `generateE2eModule` and `generateLauncherModule` are `false`. |
| `generatorignore` | Copied ignore list naming four files: `.generator-ignore`, `judo.properties`, `judo-karaf.env`, `generator-parameter.properties`. One plain name per line, no patterns. |
| `gitattributes.extra-rules.fragment.hbs` | Placeholder partial for extra `.gitattributes` rules, included by `gitattributes.hbs`. Holds one comment line that points to `generator-overrides`. |
| `gitattributes.hbs` | Template of the generated `.gitattributes`: `*.cmd` is `text eol=crlf`; `mvnw`, `pnpmw` and `*.sh` are `text eol=lf`. Includes `{{> gitattributes.extra-rules.fragment.hbs }}` as its last line. |
| `gitignore` | Copied `.gitignore` of the generated project. Ignores IDE and OS files (`.DS_Store`, `.idea/`, `*.iml`), build output (`/build/`, `**/target`) and runtime directories `.karaf`, `.nodejs`, `.profiler`. `.vscode/` is commented out. |
| `judo-karaf.env.hbs` | Template of the generated `judo-karaf.env`, with no Handlebars expressions. Sets a hardcoded `JUDO_PLATFORM_IDENTIFIER_SIGNER_SECRET` value, `JUDO_PLATFORM_KEYCLOAK_DEFAULT_PASSWORD_POLICY=SAME_EMAIL`, SMTP log and `rdbms` filestore. The secret is rendered into every generated project. |
| `judo.properties.hbs` | Handlebars template of the generated `judo.properties`: `app_name`, `schema_name`, `keycloak_name` and `path_name` from `model.name` (`pathName` for `path_name`); `projectPostfix=-application`; `dbtype=hsqldb`; `runtime=karaf`; ports 5432, 8181 and 8080. |
| `judo.sh.hbs` | Handlebars template of the generated `judo.sh` runner, about 1,350 lines; read by its declarations only. Commands include `build`, `start`, `generate-root`, `reckless` and `schema-upgrade`. `validate_judo_mvn` exits 22 on an unknown `JUDO_MVN`. `setup_sdkman` pipes `curl` output into `bash`. |
| `logback-test.xml.hbs` | Logback test configuration with no Handlebars expressions. One console appender with a `%d{HH:mm:ss.SSS}` pattern, root level `info`, and `LevelChangePropagator` with `resetJUL` set to `true`. |
| `mvnw.cmd.hbs` | Apache Maven Wrapper 3.3.2 batch and PowerShell script with the ASF header. Reads `distributionUrl` and `distributionSha256Sum` from `.mvn/wrapper/maven-wrapper.properties`; `MVNW_REPOURL` overrides the download base, but the repo path pattern is swapped between Maven and mvnd, so a normal Maven URL breaks. |
| `mvnw.hbs` | Apache Maven Wrapper 3.3.2 POSIX shell script. Despite the `.hbs` suffix, the file has no Handlebars expressions. Reads env `MVNW_REPOURL`, `MVNW_USERNAME`, `MVNW_PASSWORD` and `MVNW_VERBOSE`. |
| `pnpmw.cmd.hbs` | Windows batch pnpm wrapper with `toolchainNodeVersion`, `toolchainPnpmVersion` and `toolchainFrontendPluginVersion` substituted. Installs Node and pnpm through `mvnw.cmd` into `.nodejs\` when missing. Never falls back to a global node or pnpm. Cannot `exec`, so Ctrl-C prompts as for any `.cmd`. |
| `pnpmw.hbs` | POSIX pnpm wrapper with the same three substitutions. Runs the pinned pnpm CLI on `.nodejs/node/node`. Provisions through `./mvnw` when the pinned Node or pnpm version is missing. Ends with `exec`. |
| `pom.xml.distribution-management.fragment.hbs` | Placeholder partial for the distribution management element of the root pom. Contains only its comment. |
| `pom.xml.extra-dependency-management.fragment.hbs` | Placeholder partial for extra dependency management entries. Contains only its comment. No template in this directory includes it. |
| `pom.xml.extra-modules.fragment.hbs` | Placeholder partial for extra Maven modules. Contains only its comment. No template in this directory includes it. |
| `pom.xml.extra-plugin-management.fragment.hbs` | Placeholder partial for extra plugin-management entries, included in the `pluginManagement` plugins list of `pom.xml.hbs`. Contains only its comment. |
| `pom.xml.extra-plugins.fragment.hbs` | Placeholder partial for extra build plugins, included at the end of the build plugins list of `pom.xml.hbs`. Contains only its comment. |
| `pom.xml.extra-profiles.fragment.hbs` | Placeholder partial for extra Maven profiles, included after the profiles of `pom.xml.hbs`. Contains only its comment. |
| `pom.xml.hbs` | Handlebars template of the root `pom.xml`, packaging `pom`. Includes eight partials. Defines the `update-version`, `generate-root` and `generate-application` profiles. The application profile's ignore list names `karaf-features/src/main/feature/feature.xml`. |
| `pom.xml.model-properties-definition.fragment.hbs` | Partial that sets `jslSources` to `${basedir}/src/main/model`. Its comment says `To redifine`, unlike the `To define` of its siblings. |
| `pom.xml.project-definition.fragment.hbs` | Partial with `artifactId` (`lowerCase model.name`), `groupId`, `version` (`${revision}`) and `name` (`model.name` plus `model`). The artifactId has no project postfix, unlike the web-root partial. |
| `pom.xml.properties-definition.fragment.hbs` | Placeholder partial for the root pom `properties` block. Contains only its comment. |
| `pom.xml.repository-definition.fragment.hbs` | Partial with `repositories` and `pluginRepositories` pointing at `https://nexus.judo.technology/repository/maven-judong`, releases on, snapshots off. Both use the ID `judo-ng`. |
| `sdkmanrc.hbs` | Template of `.sdkmanrc`: `java` from `toolchainSdkmanJava` and `mvnd` from `toolchainSdkmanMvnd`, both triple-braced (unescaped). No Maven entry. |
