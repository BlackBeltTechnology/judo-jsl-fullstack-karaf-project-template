# judo-jsl-fullstack-karaf-project-template-application — template records

| File | Purpose |
|---|---|
| `src/main/resources/frontend-react/pom.xml.hbs`, `e2e/pom.xml.hbs` | `node-version`/`pnpm-version`/`frontend-maven-plugin-version` from `toolchainNodeVersion`/`toolchainPnpmVersion`/`toolchainFrontendPluginVersion` (one default). `e2e` keeps `node-install-dir` `.nodejs/e2e` (JNG-6459). See change: project-local-toolchain. |
| `src/main/resources/e2e/actor/pom.xml.hbs` | ui-e2e generator execution gets `templateParameters` `nodeVersion`/`pnpmVersion` = `${node-version}`/`${pnpm-version}`. See change: project-local-toolchain. |
| `src/main/resources/README.adoc.hbs`, `frontend-react/README.adoc.hbs`, `schema/README.adoc.hbs`, `keycloak-theme/README.adoc.hbs` | Wrapper-only commands (`../mvnw`, `../../mvnw`, `../../pnpmw`); application README has the toolchain section (`JUDO_MVN`: mvnd default, `JUDO_MVN=mvnw`, `./mvnw` fallback). See change: project-local-toolchain, mvnd-default. |
| `src/main/resources/keycloak-theme/test-theme-with-compose.sh.hbs` | Finds `mvnw` above the module, evaluates the version through it. See change: project-local-toolchain. |
| `src/main/resources/pom.xml.hbs`, `app/pom.xml.hbs`, `interceptors/pom.xml.hbs` | Application parent: `maven-compiler-plugin` `<proc>full</proc>` in both ecj and javac branch, ecj Lombok 1.18.48. `app`, `interceptors`: Lombok 1.18.48, Mockito 5.25.0 (`mockito-core` + `mockito-junit-jupiter`). Keep versions equal. `karaf-version` 4.5.1. See change: JNG-6500, karaf45-jakarta-runtime. |
| `src/main/resources/karaf-features/pom.xml.hbs`, `karaf-offline/pom.xml.hbs` | Spring 5.3 features from `judo-platform-karaf-features`, classifier `features-spring-legacy` (verify descriptor, `bootRepositories`); Karaf 4.5 has no `spring-legacy`. Offline: `replacer` removes `javax.xml.bind` lines from `etc/jre.properties`. See change: karaf45-jakarta-runtime. |
| `src/main/resources/rest/pom.xml.hbs` | `jakarta.ws.rs-api` 4.0.0, `swagger-jaxrs2-jakarta`, `swagger-maven-plugin-jakarta` (OpenAPI only). See change: karaf45-jakarta-runtime. |
| `sdkmanrc` (removed) | Unregistered duplicate deleted; the root `sdkmanrc.hbs` is the only `.sdkmanrc` source. See change: project-local-toolchain. |
