# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/frontend-react`

Templates for the generated React frontend reactor: root POM, its extension-point fragments, a gitignore and the generated README. The `actor/` and `model/` subdirectories hold the per-actor and UI-model POMs.

| File | Purpose |
| --- | --- |
| `README.adoc.hbs` | Handlebars AsciiDoc README of the generated project. Documents `../../mvnw clean install`, the `model-version` override, one entry per `actorTypes`, and the profile flags. `skipGenerateServices` and `local` work in `actor/pom.xml.hbs`; `-Dquick` matches no profile, that POM uses `frontend-build-type=quick`. |
| `gitignore` | Ignore list for the generated frontend: `node_modules`, `dist`, `.nodejs`, `.idea/`, `*.iml`, `.DS_Store`. Same file as the e2e gitignore. |
| `pom.xml.hbs` | Root reactor POM, packaging `pom`. Sets `node-install-dir` to `${maven.multiModuleProjectDirectory}/.nodejs`; The e2e module uses .nodejs/e2e instead. Profiles `build-frontend-react-model`, `prepare-nodejs` and `build-react` (one module per `actorTypes`). Skip flags: `skipFrontendModel`, `skipPrepareNodeJS`, `skipReact`. |
| `pom.xml.project-definition.fragment.hbs` | Parent and identity block: parent `{{ lowerCase model.name }}{{ projectPostfix }}`, artifactId suffix `-frontend-react`, name `{{  model.name }} frontend react reactor`, and a description. |
| `pom.xml.properties-definition.fragment.hbs` | Comment-only placeholder for extra `<properties>` in `pom.xml.hbs`. It defines no property. |
