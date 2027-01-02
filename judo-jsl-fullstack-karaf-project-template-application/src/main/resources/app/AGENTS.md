# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/app`

Templates of the POM of the `-app` module: the custom-operations module of the generated JSL project. Its `pom.xml.hbs` is the only one of the directory rendered as a whole; the other files are fragments it includes.

| File | Purpose |
| --- | --- |
| `pom.xml.extra-dependencies.fragment.hbs` | Empty extension point for `<dependencies>` of the `-app` module: two comments only, included by `app/pom.xml.hbs`. |
| `pom.xml.extra-plugin-management.fragment.hbs` | Empty extension point for `pluginManagement` plugins of the `-app` module: two comments only, included by `app/pom.xml.hbs`. |
| `pom.xml.extra-plugins.fragment.hbs` | Empty extension point for build plugins of the `-app` module: two comments only, included by `app/pom.xml.hbs` after `maven-bundle-plugin`. |
| `pom.xml.hbs` | POM of the `-app` module, `bundle` packaging. Runs `judo-psm-generator-maven-plugin` in `generate-sources` (`execute-psm-app-generation`) into `src/main/java`, plus gitignore sync, checksum reset and checksum executions. Depends on `-sdk`, judo-dao-api, judo-dispatcher-api, lombok, and Mockito 5.25.0 (test). |
| `pom.xml.project-definition.fragment.hbs` | Parent and identity fragment of the `-app` module: parent `artifactId` `<model>-application`, `artifactId` ending in `-app`, `name` "custom operations", `description`. |
| `pom.xml.properties-definition.fragment.hbs` | Empty extension point for `<properties>` of the `-app` module: two comments only, included by `app/pom.xml.hbs`. |
