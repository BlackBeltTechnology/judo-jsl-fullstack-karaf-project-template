# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/karaf-features`

Templates for the `-karaf-features` module, which packages the Karaf feature descriptor (`packaging` `feature`). The descriptor source is in `src/main/feature/`.

| File | Purpose |
| --- | --- |
| `pom.xml.extra-dependencies.fragment.hbs` | Comment-only placeholder included at the end of `<dependencies>` in `pom.xml.hbs`. It adds no dependency. |
| `pom.xml.extra-plugin-management.fragment.hbs` | Comment-only placeholder included in `<pluginManagement>` of `pom.xml.hbs`. |
| `pom.xml.extra-plugins.fragment.hbs` | Comment-only placeholder included after `karaf-maven-plugin` in `pom.xml.hbs`. |
| `pom.xml.hbs` | Feature POM, packaging `feature`. Filters `src/main/feature` into `target/feature`. Runs `karaf-maven-plugin` with `aggregateFeatures`. Profile `verify-feature` (skip: `skipKarafFeature`) runs goal `verify`. Dependencies on the `-model`, `-sdk`, `-internal`, `-rest`, `-app`, `-web-root` and frontend artifacts are each conditional on a `shouldGenerate*Module` flag. No interceptors dependency. |
| `pom.xml.project-definition.fragment.hbs` | Parent and identity block: artifactId `-karaf-features`, name and description `{{ model.name }} karaf features`. |
| `pom.xml.properties-definition.fragment.hbs` | Comment-only placeholder for `<properties>`. It defines no property. |
