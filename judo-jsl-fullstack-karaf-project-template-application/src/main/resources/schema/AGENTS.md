# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/schema`

Template for the `-schema` module: database schema migration. Its POM builds a CLI bundle and a Docker image (via jib) that carry the `migration/` folder. `README.adoc.hbs` is the AsciiDoc runbook.

| File | Purpose |
| --- | --- |
| `README.adoc.hbs` | Migration runbook: generate scripts between two model versions, test on a backup, then execute. Examples use `judo-rdbms-schema:apply`, `:generate` and `:execute`, and `docker run` on the `-schema` image. Mentions `./run-offline-postgresql.sh`, which is not in this folder. |
| `pom.xml.extra-profiles.fragment.hbs` | Comment-only placeholder for extra `<profiles>` in `pom.xml.hbs`. Defines no profile. |
| `pom.xml.extra-properties-definition.fragment.hbs` | Comment-only placeholder for extra `<properties>` in `pom.xml.hbs`. Its comments name `pom.xml.properties-definition.fragment.hbs`, not this file name. |
| `pom.xml.hbs` | Schema POM, packaging `bundle`, artifactId `-schema`. `incrementalDirectory` and `outputDirectory` default to `${basedir}/migration`. Profiles `create-schema-cli` (skip: `skipSchemaCli`), `create-schema-image` (skip: `skipSchemaDocker`; jib 2.7.0 `buildTar` on `azul/zulu-openjdk-debian:<major>-latest` (`toolchainJavaMajorVersion`, JNG-6592), main class `SchemaCli`, adds `migration/`) and `schema-add-model-dependency` (skip: `schemaIgnoreModelDependency`). |
