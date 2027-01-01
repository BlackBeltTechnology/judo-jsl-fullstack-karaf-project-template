# AGENTS.md — `judo-jsl-fullstack-karaf-project-template-application/src/main/resources/keycloak-theme/src/main/resources/themes/keycloak-theme/login`

Keycloak FreeMarker login theme `keycloak-theme`, based on `parent=base`. `template.ftl` holds the shared layout; the page templates import it.

| File | Purpose |
| --- | --- |
| `error.ftl.hbs` | Error page. Imports `template.ftl`, prints `message.summary` in the form section. Shows the `backToApplication` link when `client.baseUrl` has content. The `skipLink??` check suppresses that link. |
| `footer.ftl.hbs` | Empty `content` macro for the login-box footer. Its comment says custom themes override this file. |
| `login.ftl.hbs` | Login page. Form `kc-form-login` posts to `url.loginAction` with `username`, `password` and `rememberMe`. Reset and register links depend on realm flags. Social providers come from `social.providers`. |
| `register.ftl.hbs` | Registration page. Form `kc-register-form` posts to `url.registrationAction` with `firstName`, `lastName`, `email`, `username`, `password` and `password-confirm`. |
| `template.ftl.hbs` | Macro `registrationLayout` with `bodyClass`, `displayInfo`, `displayMessage`, `displayRequiredFields`. Splits `properties.meta` on spaces and `==`, and includes `stylesCommon`, `styles` and `scripts`. Pages call it with `<@layout.registrationLayout>`. |
| `theme.properties.hbs` | Theme settings: `parent=base`, `import=common/keycloak`, `styles=css/login.css`, and `kc*Class` entries with PatternFly `pf-c-*` and `pf-m-*` classes. Also `kcWebAuthn*` icon classes. Templates read them as `properties.<key>!`. |
