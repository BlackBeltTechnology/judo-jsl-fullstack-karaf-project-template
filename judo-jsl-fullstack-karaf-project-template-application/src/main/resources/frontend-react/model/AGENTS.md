# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/frontend-react/model`

Templates for the frontend-react model module. Its POM runs the JSL workflow plugin that produces the UI model for the actor modules.

| File | Purpose |
| --- | --- |
| `gitignore` | One pattern, `*.model`. Ignores the `.model` files that the workflow writes to `${project.basedir}`. |
| `pom.xml.hbs` | Model POM, packaging `pom`. Runs `judo-tatami-jsl-workflow-maven-plugin` goal `default-model-workflow` at `generate-resources`, with `ignoreJsl2Ui` `false` and the PSM, ASM and measure steps ignored. Sources: `modelDirectory`, else `src/main/model`. `${judo-tatami-jsl-version}`, `${model-version}`, `${validateModels}` and `${useCache}` are not defined here. |
| `pom.xml.project-definition.fragment.hbs` | Parent and identity block: parent `-frontend-react`, artifactId `-frontend-react-model`, name and description `{{ model.name}} - frontend react model`. Header and footer comments name `frontend-react/model/pom.xml.project-definition.fragment.override.hbs`. |
| `pom.xml.properties-definition.fragment.hbs` | Comment-only placeholder that defines no property. `pom.xml.hbs` does not include it. Header and footer comments name `frontend-react/model/pom.xml.properties-definition.fragment.override.hbs`. |
