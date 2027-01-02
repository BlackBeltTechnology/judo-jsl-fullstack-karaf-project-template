# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/e2e/actor`

Templates for one actor's Playwright e2e module. The actor POM is generated once per `actorTypes` entry and depends on the shared `-e2e-model` POM.

| File | Purpose |
| --- | --- |
| `pom.xml.hbs` | Actor e2e POM. Depends on the `-e2e-model` pom. Profile `generate-e2e` runs `judo-ui-generator` `generate` with type `playwright-e2e` on `${ui-model}`, plus `synchronizeGitignore`, `resetChecksum` and `checksum` executions. Profile `install-e2e` runs `pnpm install` in `playwright/`. Skip flags: `skipGenerateE2E`, `skipInstallE2E`. |
| `pom.xml.project-definition.fragment.hbs` | Identity block of one actor's module: parent `-e2e`, artifactId `-e2e-{{ pathName actorType.fQName }}`, name `{{ model.name }} e2e tests - {{ actorType.name }}`. |
| `pom.xml.properties-definition.fragment.hbs` | Comment-only placeholder, plus one live line `<actor-name>{{ actorType.name }}</actor-name>`. The `generate-e2e` profile reads that value as `${actor-name}`. |
