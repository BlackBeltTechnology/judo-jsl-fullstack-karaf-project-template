# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/model`

Template for the `-model` module, which holds the transformed JSL models as an OSGi bundle.

| File | Purpose |
| --- | --- |
| `pom.xml.hbs` | Model POM, packaging `bundle`, artifactId `-model`. Profile `create-models` (skip: `skipModels`) runs `judo-tatami-jsl-workflow-maven-plugin` goal `default-model-workflow` at `generate-resources`, writing to `target/generated-resources/model`. `ignoreJsl2Ui` is `true`, so UI transforms are left to the UI modules. `ignoreAsm2Keycloak` and `ignoreAsm2KeycloakTrace` are `false`. |
