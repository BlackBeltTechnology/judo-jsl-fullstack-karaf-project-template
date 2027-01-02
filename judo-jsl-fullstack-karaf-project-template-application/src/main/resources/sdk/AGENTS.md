# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/sdk`

Template for the `-sdk` module. Its POM generates the PSM SDK core API and operation sources from the model, and packages them as an OSGi bundle.

| File | Purpose |
| --- | --- |
| `pom.xml.hbs` | SDK POM, packaging `bundle`, artifactId `-sdk`, depends on `-model`. Runs `judo-psm-generator-maven-plugin` type `psm-sdk-core` into `target/generated-sources`, with `api` and `operation` prefixes and `generateOptionalTypes` and `generatePayloadValidator` `true`. `build-helper-maven-plugin` adds the generated folder as a source. |
