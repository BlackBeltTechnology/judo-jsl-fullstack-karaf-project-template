# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/docker`

Template of the `-docker` module, which builds the runnable application image with Jib. `compose-develop/` holds the local Compose file.

| File | Purpose |
| --- | --- |
| `pom.xml.hbs` | POM of the `-docker` jar module. Profile `prepare-docker-image` unpacks `-karaf-offline` and copies the JMX exporter, Elastic APM and New Relic agents, each only when its `docker*AgentVersion` is set. Profiles `create-docker-image-x86_64`, `-amd64`, `-arm64` run `jib-maven-plugin` per OS arch on `azul/zulu-openjdk-debian:<major>-latest` (`toolchainJavaMajorVersion`, JNG-6592). The x86_64 profile also sets the Jib architecture to `amd64`. |
