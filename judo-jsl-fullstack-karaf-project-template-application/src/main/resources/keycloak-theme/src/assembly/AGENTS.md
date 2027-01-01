# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/keycloak-theme/src/assembly`

Descriptor for the theme's assets zip. It is the only assembly descriptor in the keycloak-theme module.

| File | Purpose |
| --- | --- |
| `assembly.xml.hbs` | Assembly with id `assets`, format `zip`, `baseDirectory` `/`. Copies `src/main/resources/themes/**/*` to the zip root, so the theme folder is `keycloak-theme/` inside the zip. |
