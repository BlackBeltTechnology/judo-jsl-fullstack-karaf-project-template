# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/internal`

Template for the `-internal` SDK module, which bridges the app's implemented functions and the runtime. Its POM generates the PSM SDK core sources into `target/generated-sources`.

| File | Purpose |
| --- | --- |
| `pom.xml.hbs` | Internal SDK POM, packaging `bundle`. Runs `judo-psm-generator-maven-plugin` in `generate-sources` with `psm-sdk-core` type into `${basedir}/target/generated-sources`. Adds that folder via `build-helper-maven-plugin`. Depends on the `-model` and `-sdk` artifacts. Prefixes `.api`, `.impl`, `.operation`, `.internal`, `.osgi` come from `lowerCase model.name`. |
