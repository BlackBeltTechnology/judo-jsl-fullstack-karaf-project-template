# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/interceptors/src/main/java`

Templates for the two OSGi interceptor classes that only log. Both are `@Component` classes with `judo.model.name={{ model.name }}`. Package is `{{ groupId }}.interceptors`.

| File | Purpose |
| --- | --- |
| `LogAuthenticationInterceptor.java.default.hbs` | `AuthenticationInterceptor` that logs at INFO in `authenticate` and `success`. `isSuitableForOperation` always returns `true`. The logger uses `AuthenticationInterceptor.class`, not `LogAuthenticationInterceptor`. `authenticate` and `success` print every attribute value, so secrets in attributes reach the log. |
| `LogOperationCallInterceptor.java.default.hbs` | `OperationCallInterceptor` that logs the operation FQ name in `preCall` at INFO. The `getOperations` override is commented out and holds a `TODO` placeholder. |
| `gitkeep` | Placeholder file holding one newline and no other content. |
