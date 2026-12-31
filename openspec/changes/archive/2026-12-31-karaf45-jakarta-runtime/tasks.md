## Tasks for judo-jsl-fullstack-karaf-project-template

Part of feature: **karaf45-jakarta-runtime**

# judo-jsl-fullstack-karaf-project-template (rank 10)

Change `karaf45-jakarta-runtime`. Build and test on JDK 21.

The user approved on 2026-12-31 that the agents of this module may read, but not change, all files below the superproject checkout; reading with the shell is covered. Nothing outside the checkout. If you need a decision, write it down here and leave the task unticked instead of waiting for an answer.

- [x] Run `python openspec/changes/karaf45-jakarta-runtime/convert-jakarta.py <module>` from the superproject, in a commit of its own (design D2, D3)
  Done and `--check` is clean. Not committed: the agent prompt leaves commits to the orchestrator. The script changed only `application/src/main/resources/pom.xml.hbs` (`karaf-version`) and, in `rest/pom.xml.hbs`, the capability and `jakarta.ws.rs-api`.
- [x] Fix what is not mechanical: `Import-Package` ranges, SCR descriptors, library versions, changed APIs
  `karaf-offline`: `spring-legacy` does not exist for Karaf 4.5, it comes from `judo-platform-karaf-features` (classifier `features-spring-legacy`); `javax.xml.bind` is removed from `etc/jre.properties`, as in `judo-platform`. `rest`: `-jakarta` artifacts of Swagger. The template has no `Import-Package` range or SCR descriptor for the changed packages.
- [x] Convert `*.hbs` templates and expected test output
  New test `JakartaRuntimeTest`; no other expected output was affected.
- [x] Set `<revision>` in `pom.xml` from 1.0.0 to 2.0.0, keep a `-SNAPSHOT` suffix if there is one (design D5)
- [x] The module build passes, with the command from the agent prompt
  Also checked by hand, with the generated `karaf-features` and `karaf-offline` without the model bundles: the application feature resolves on Karaf 4.5.1 and the offline distribution is built. Karaf was not started, and the full generated project was not built.
  Not changed, existed before: `feature-verify` of the generated `karaf-features` verifies 0 features, because the descriptor of the application's own feature is missing.

