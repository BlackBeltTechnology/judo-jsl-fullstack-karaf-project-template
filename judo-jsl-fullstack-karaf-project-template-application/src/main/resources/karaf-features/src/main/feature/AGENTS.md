# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/karaf-features/src/main/feature`

Templates for the Karaf feature descriptor `feature.xml`. It defines the `-judo-platform-prototype` feature, with Tika and PDFBox bundles, conditional generated-module bundles and two extension-point fragments.

| File | Purpose |
| --- | --- |
| `feature.xml.extra-bundles.fragment.hbs` | Comment-only placeholder for extra `<bundle>` entries in the prototype feature. |
| `feature.xml.extra-repositories.fragment.hbs` | Comment-only placeholder for extra `<repository>` entries, placed after the two `judo-platform` repositories. |
| `feature.xml.hbs` | Karaf `features` v1.5.0 descriptor. Repositories `judo-platform-karaf-features` and `judo-platform-sdk-karaf-features`. Feature `-judo-platform-prototype` (`install="false"`) depends on `judo-platform-default-sdk` and pins tika 1.28.5, pdfbox 2.0.13, json, johnzon and sling bundles. `swagger-annotations` only when `isGenerateOpenApiAnnotations`. |
| `feature.xml.model-bundles.fragment.hbs` | Conditional `<bundle>` entries for generated modules (`-model`, `-rest`, `-sdk`, `-internal`, `-app`, `-interceptors`, `-web-root`, one frontend bundle per actor). `-interceptors` is listed under `shouldGenerateInterceptorModule`. |
