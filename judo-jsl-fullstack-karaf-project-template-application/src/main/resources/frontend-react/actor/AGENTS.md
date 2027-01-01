# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/frontend-react/actor`

Templates for one actor's React frontend module: generator ignore list, the actor POM (a `bundle` that generates the React UI and TypeScript services) and its identity and property fragments.

| File | Purpose |
| --- | --- |
| `generator-ignore` | Ignore list after a license header. Its only entries are `.generator-ignore` and `.gitignore`. |
| `pom.xml.hbs` | Actor POM, packaging `bundle`, depends on the `-frontend-react-model` pom. Profiles `generate-frontend-react` and `generate-services` (skip: `skipGenerateFrontendReact`, `skipGenerateServices`). `build-frontend-full`, `build-frontend-CI` and `build-frontend-quick` are chosen by `frontend-build-type`. `replace-base-href` runs unless `local` is set; single-actor apps get no such profile. |
| `pom.xml.project-definition.fragment.hbs` | Parent and identity block: parent `-frontend-react` with `${revision}`, artifactId `-frontend-react-{{ pathName actorType.fQName }}`, name `{{ model.name }} - {{ actorType.name }} frontend react`. |
| `pom.xml.properties-definition.fragment.hbs` | Property block: `model-name`, `actor-name`, `override-dir` (default `${project.parent.basedir}/generator-overrides`), `muiLicensePlan` (default `community`), `appVersion` (default `1.0.0`), `appScope` when set. Header and footer comments name `frontend-react/actor/pom.xml.properties-definition.fragment.override.hbs`. |
