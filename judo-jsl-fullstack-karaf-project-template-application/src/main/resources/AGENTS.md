# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources`

Templates of the generated JSL project root: Handlebars sources rendered by `fullstack-project.yaml` into the root `pom.xml` and `README.adoc`, plus `gitignore`. `*.fragment.hbs` files are extension points that a project overrides.

| File | Purpose |
| --- | --- |
| `README.adoc.hbs` | Template of the generated JSL `README.adoc`: same toolchain and `./judo.sh` sections as the ESM root, with `../mvnw` paths. The Layout `model` bullet ends in 'It also attach am OSGi bundles:' with no items after it. |
| `fullstack-project.yaml` | Manifest of the generated JSL files: 71 `pathExpression` entries for root, `model`, `schema`, `sdk`, `rest`, `internal`, `app`, `interceptors`, `web-root`, `docker`, `karaf-features`, `keycloak-theme`, `frontend-react`, `e2e`, `karaf-offline`, `generator-overrides`. 32 entries set `copy: true`; one sets `permission: rwxrwx---`. |
| `gitignore` | Copied unchanged as `.gitignore` (`copy: true`). Ignores `*.class`, `/build/`, `app.*.symbols`, `.nodejs`, `**/target`, `.karaf` and IDE folders. Does not list `.standalone`. |
| `logback-test.xml.hbs` | Test logging config, same as the ESM root. No `fullstack-project.yaml` entry, so not rendered: console pattern `%d{HH:mm:ss.SSS} [%t] %-5level %logger{36} - %msg%n`, root level `info`, `resetJUL` true in `LevelChangePropagator`. |
| `pom.xml.distribution-management.fragment.hbs` | Empty extension point for `distributionManagement`: two comments only. Included by `pom.xml.hbs`; defines no repository itself. |
| `pom.xml.extra-dependency-management.fragment.hbs` | Empty extension point for dependency management entries: two comments only, included by `pom.xml.hbs` after the `logback-classic` entry. |
| `pom.xml.extra-modules.fragment.hbs` | Empty extension point for modules: two comments only, included by `pom.xml.hbs` in the `build-sdk` profile's module list. |
| `pom.xml.extra-plugin-management.fragment.hbs` | Empty extension point for `pluginManagement` plugins: two comments only, included by `pom.xml.hbs` at line 167. |
| `pom.xml.extra-plugins.fragment.hbs` | Empty extension point for build plugins: two comments only, included by `pom.xml.hbs` at line 219. |
| `pom.xml.extra-profiles.fragment.hbs` | Empty extension point for `profiles`: two comments only, included by `pom.xml.hbs` after the release profiles. |
| `pom.xml.hbs` | Root POM of the JSL project: `ecj` compiler branch on `javaCompiler`, surefire 3.5.1 and karaf 4.5.1 properties, `dependencyManagement` with logback-classic 1.5.12. Profiles `build-model`, `build-schema`, `build-sdk`, `build-frontend-react`, `build-e2e`, `build-docker`, `build-karaf` are mostly gated by `shouldGenerate*`; `sign-artifacts` is not. |
| `pom.xml.judo-properties-definition.fragment.hbs` | JUDO artifact versions in `<properties>`: `judo-runtime-core-version`, `judo-platform-version`, `judo-meta-psm-version`, `mapper-version` and others from template variables. `osgi-default-import` holds OSGi version ranges for `org.osgi.framework`, `javax.annotation`, `org.slf4j`. |
| `pom.xml.model-properties-definition.fragment.hbs` | Model properties in `<properties>`: `model-groupId`, `model-artifactId`, `model-name`, `dialectList` from `sqlDialects` (default `hsqldb`), `validateChecksum` and `karafOfflineZip` true. `validateModels` defaults to false, `useCache` to true. |
| `pom.xml.project-definition.fragment.hbs` | Parent and identity fragment, included at the top of `pom.xml.hbs`: parent `groupId` from the `groupId` variable, parent `artifactId` from lowercased `model.name`, `version` `${revision}`, `name` of the application. |
| `pom.xml.properties-definition.fragment.hbs` | Empty extension point for `<properties>`: two comments only, included by `pom.xml.hbs`. |
| `pom.xml.release-profiles.fragment.hbs` | Defines profile `release-dummy`, whose `distributionManagement` repositories are `file:///tmp/...` paths. A release deployment with this profile writes into `/tmp`. |
| `pom.xml.repository-definition.fragment.hbs` | Empty extension point for `<repositories>`: two comments only, included by `pom.xml.hbs` inside `<repositories>`. |
