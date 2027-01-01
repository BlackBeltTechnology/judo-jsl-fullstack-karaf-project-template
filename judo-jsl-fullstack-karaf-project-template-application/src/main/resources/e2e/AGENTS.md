# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/e2e`

Templates for the generated Playwright end-to-end project: the root POM, its extension-point fragments and a gitignore. The `actor/` and `model/` subdirectories hold the per-actor and shared-model POMs.

| File | Purpose |
| --- | --- |
| `gitignore` | Ignore list for the generated e2e output: `node_modules`, `dist`, `.nodejs`, IDE folders `.idea/` and `*.iml`, `.DS_Store`. |
| `pom.xml.extra-dependencies.fragment.hbs` | Comment-only placeholder for extra `<dependencies>` in `pom.xml.hbs`. Users add the same file name to extend it. |
| `pom.xml.extra-plugin-management.fragment.hbs` | Comment-only placeholder included in `pom.xml.hbs` at the plugin-management extension point. |
| `pom.xml.extra-plugins.fragment.hbs` | Comment-only placeholder for extra plugins in `pom.xml.hbs`. Contains no plugin definition. |
| `pom.xml.hbs` | Root e2e POM, packaging `pom`. Profiles `build-frontend-react-model` (module `model`), `prepare-nodejs` (Node and pnpm into `${maven.multiModuleProjectDirectory}/.nodejs/e2e`, cites JNG-6459) and `build-e2e` (one module per `actorTypes` entry). Skip flags: `skipFrontendModel`, `skipPrepareNodeJS`, `skipE2E`. |
| `pom.xml.project-definition.fragment.hbs` | Identity block of the e2e POM: parent `{{ lowerCase model.name }}{{ projectPostfix }}`, artifactId suffix `-e2e`, name `{{ model.name }} e2e tests`, version `${revision}`. |
| `pom.xml.properties-definition.fragment.hbs` | Comment-only placeholder for extra `<properties>` in `pom.xml.hbs`. It defines no property itself. |
