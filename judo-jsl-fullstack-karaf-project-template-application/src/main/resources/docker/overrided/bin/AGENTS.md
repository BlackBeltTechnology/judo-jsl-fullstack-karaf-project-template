# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/docker/overrided/bin`

Karaf launcher override for the Docker image. It holds one shell snippet that the Karaf scripts source to add JVM options.

| File | Purpose |
| --- | --- |
| `setenv` | Karaf `bin/setenv` snippet. Sets `JAVA_OPTS` only: UTF-8 encoding, `disableJudoAnsiColors=true`, `applicationBannerEnabled=false`, `disableAnsi=true`. Every other Karaf variable is commented out. |
