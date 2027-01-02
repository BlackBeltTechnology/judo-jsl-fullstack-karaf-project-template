# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/e2e/model`

Templates for the shared e2e model module. Its POM runs the JSL workflow plugin that builds the UI model for the e2e project.

| File | Purpose |
| --- | --- |
| `pom.xml.hbs` | Model e2e POM, packaging `pom`. Runs `judo-tatami-jsl-workflow-maven-plugin` goal `default-model-workflow` at `generate-resources`. Sets `ignoreJsl2Ui` to `false`; the PSM, ASM and measure steps are ignored. Sources: `modelDirectory`, else `src/main/model`. |
| `pom.xml.project-definition.fragment.hbs` | Identity block: parent `-e2e`, artifactId `-e2e-model`, name and description `{{ model.name}} - E2E Model`. Its header comment names `frontend-react/model/...`, its footer names `e2e/model/...`. The two paths disagree. |
| `pom.xml.properties-definition.fragment.hbs` | Comment-only placeholder that defines no property; `pom.xml.hbs` does not include it. Its header comment names `frontend-react/model/...`, its footer `e2e/model/...`. Path mismatch, as in the project-definition fragment. |
