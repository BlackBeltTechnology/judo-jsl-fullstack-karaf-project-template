# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/interceptors`

Templates for the interceptors OSGi bundle: the module POM and its extension-point fragments. The Java interceptor sources are in `src/main/java/`.

| File | Purpose |
| --- | --- |
| `pom.xml.extra-dependencies.fragment.hbs` | Comment-only placeholder included at the end of `<dependencies>` in `pom.xml.hbs`. It adds no dependency. |
| `pom.xml.extra-plugin-management.fragment.hbs` | Comment-only placeholder included in `<pluginManagement>` of `pom.xml.hbs`. |
| `pom.xml.extra-plugins.fragment.hbs` | Comment-only placeholder included after `maven-bundle-plugin` in `pom.xml.hbs`. |
| `pom.xml.hbs` | Interceptors POM, packaging `bundle`. Depends on the `-sdk` artifact and on `judo-runtime-core-dispatcher`, `judo-dao-api`, `judo-dispatcher-api`, `judo-sdk-common`, `judo-psm-generator-sdk-core-*`. Test deps: `junit-jupiter`, Mockito 5.25.0. `lombok` is `provided`. |
| `pom.xml.project-definition.fragment.hbs` | Parent and identity block: artifactId `-interceptors`, name `{{ model.name }} interceptors`, description `Operations interceptors for {{ model.name }} application`. |
| `pom.xml.properties-definition.fragment.hbs` | Comment-only placeholder for `<properties>`. It defines no property. |
