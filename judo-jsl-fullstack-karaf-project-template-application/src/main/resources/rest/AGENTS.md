# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/rest`

Template for the `-rest` module, which generates the JAX-RS service layer from the PSM model and packages it as an OSGi bundle.

| File | Purpose |
| --- | --- |
| `pom.xml.hbs` | REST POM, packaging `bundle`, artifactId `-rest`. Runs `judo-psm-generator-maven-plugin` `psm-jaxrs` into `target/generated-sources`, `debugPrint` `true`. `Provide-Capability` declares `osgi.service` for `ExceptionMapper` and `Interceptor`. Swagger plugin, OpenAPI Include-Resource and generateOpenApiAnnotations only when `isGenerateOpenApiAnnotations`; `swagger-jaxrs2-jakarta` dependency always. |
