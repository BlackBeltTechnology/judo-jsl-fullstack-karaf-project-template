# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/karaf-offline`

Template for the `-karaf-offline` module, which builds the offline Karaf assembly (`packaging` `karaf-assembly`) around the prototype feature.

| File | Purpose |
| --- | --- |
| `pom.xml.hbs` | Offline assembly POM. Filters `src/main/feature` into `target/feature`. `replacer` strips `javax.xml.bind` lines from `jre.properties` in `prepare-package`. `karaf-maven-plugin` sets `archiveTarGz` true, `archiveZip` from `${karafOfflineZip}`, `javase` 21. Boot feature `-judo-platform-prototype` from `-karaf-features`. Profile `run-karaf` (activated by `runKaraf`) runs goal `run` in `install`. |
