# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/web-root`

Handlebars templates that render the `pom.xml` of the web-root bundle module. `pom.xml.hbs` is the entry point; the other files are partials it includes through `{{> web-root/...}}`.

| File | Purpose |
| --- | --- |
| `pom.xml.extra-dependencies.fragment.hbs` | Empty placeholder partial for extra Maven dependencies, included in the dependencies block of `pom.xml.hbs`. Contains only two comment lines; the first has the garbled wording `To define create`. |
| `pom.xml.extra-plugin-management.fragment.hbs` | Empty placeholder partial for extra plugin-management entries, included in the pluginManagement plugins list. Contains only two comment lines; the first has the garbled wording `To define create`. |
| `pom.xml.extra-plugins.fragment.hbs` | Empty placeholder partial for extra build plugins, included after `maven-bundle-plugin` in the build plugins list. Contains only two comment lines; the first has the garbled wording `To define create`. |
| `pom.xml.hbs` | Template for the generated `pom.xml`, packaging `bundle`. Includes the five partials and configures `maven-bundle-plugin` with `Web-ContextPath` `/` and `Include-Resource` mapping `/` to `${project.basedir}/src/main/resources`. |
| `pom.xml.project-definition.fragment.hbs` | Partial with the `parent`, `artifactId`, `name` and `description`. Uses `lowerCase model.name`, `projectPostfix` and `groupId`; the `parent` version is `${revision}`. The `artifactId` always ends in `-web-root`. |
| `pom.xml.properties-definition.fragment.hbs` | Empty placeholder partial for generated properties, included inside the properties block of `pom.xml.hbs`. Contains only two comment lines; the first has the garbled wording `To define create`. |
