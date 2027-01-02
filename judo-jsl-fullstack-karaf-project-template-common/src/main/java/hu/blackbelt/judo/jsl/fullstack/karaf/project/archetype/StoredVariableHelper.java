package hu.blackbelt.judo.jsl.fullstack.karaf.project.archetype;

import hu.blackbelt.judo.generator.commons.StaticMethodValueResolver;
import hu.blackbelt.judo.generator.commons.ThreadLocalContextHolder;
import hu.blackbelt.judo.generator.commons.annotations.ContextAccessor;
import hu.blackbelt.judo.generator.commons.annotations.TemplateHelper;
import lombok.extern.java.Log;

import java.util.List;
import java.util.Map;

/**
 * The handlebars context inaccessible in helpers / value resolvers
 * because there is no state for them. The ThreadLocal is used
 * to init variable values from template execution.
 */
@TemplateHelper
@ContextAccessor
@Log
public class StoredVariableHelper extends StaticMethodValueResolver {
    public static final String GENERATE_MODEL_MODULE = "generateModelModule";
    public static final String GENERATE_SDK_MODULE = "generateSdkModule";
    public static final String GENERATE_APPLICATION_MODULE = "generateApplicationModule";
    public static final String GENERATE_REST_MODULE = "generateRestModule";
    public static final String GENERATE_INTERNAL_MODULE = "generateInternalModule";
    public static final String GENERATE_FRONTEND_MODULE = "generateFrontendModule";
    public static final String GENERATE_E2E_MODULE = "generateE2eModule";
    public static final String GENERATE_DOCKER_MODULE = "generateDockerModule";
    public static final String GENERATE_INTERCEPTOR_MODULE = "generateInterceptorModule";
    public static final String GENERATE_SCHEMA_MODULE = "generateSchemaModule";
    public static final String GENERATE_KEYCLOAK_THEME = "generateKeycloakTheme";
    public static final String GENERATE_KARAF_MODULE = "generateKarafModule";
    public static final String GENERATE_LAUNCHER_MODULE = "generateLauncherModule";
    public static final String GENERATE_SINGLE_ACTOR_APPLICATION = "generateSingleActorApplication";
    public static final String GENERATE_WEBROOT_MODULE = "generateWebrootModule";
    public static final String GENERATE_DEFAULT_WEBROOT_CONTENT = "generateWebrootContent";
    public static final String GENERATE_OPEN_API_ANNOTATIONS = "generateOpenApiAnnotations";
    public static final String BASE_URL = "baseUrl";
    public static final String AUTHENTICATION_URL = "authenticationUrl";
    public static final String SPECIFICATION_VERSION_NUMBER = "specificationVersionNumber";

    /** Toolchain parameters (change project-local-toolchain, master D1/D4/D6); one default each, defined here only. */
    public static final String MAVEN_VERSION = "mavenVersion";
    public static final String MAVEN_REPO_URL = "mavenRepoUrl";
    public static final String NODE_VERSION = "nodeVersion";
    public static final String PNPM_VERSION = "pnpmVersion";
    public static final String SDKMAN_JAVA = "sdkmanJava";
    public static final String SDKMAN_MVND = "sdkmanMvnd";

    public static final String DEFAULT_MAVEN_VERSION = "3.9.10";
    public static final String DEFAULT_MAVEN_REPO_URL = "https://repo.maven.apache.org/maven2";
    public static final String DEFAULT_NODE_VERSION = "24.13.1";
    public static final String DEFAULT_PNPM_VERSION = "10.15.0";
    public static final String DEFAULT_FRONTEND_PLUGIN_VERSION = "1.12.1";
    public static final String DEFAULT_SDKMAN_JAVA = "21.0.7-zulu";
    /** Java major versions a generated project can use (JNG-6592). */
    static final List<String> SUPPORTED_JAVA_MAJOR_VERSIONS = List.of("21", "25");
    public static final String DEFAULT_SDKMAN_MVND = "1.0.2";

    public static void bindContext(Map<String, ?> context) {
        ThreadLocalContextHolder.bindContext(context);
    }

    public static synchronized Boolean shouldGenerateE2EModule() {
        if (ThreadLocalContextHolder.getVariable(GENERATE_E2E_MODULE) == null) {
            return false;
        }
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_E2E_MODULE));
    }

    public static synchronized Boolean shouldGenerateDockerModule() {
        if (ThreadLocalContextHolder.getVariable(GENERATE_DOCKER_MODULE) == null) {
            return true;
        }
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_DOCKER_MODULE));
    }

    public static synchronized Boolean shouldGenerateInterceptorModule() {
        if (ThreadLocalContextHolder.getVariable(GENERATE_INTERCEPTOR_MODULE) == null) {
            return true;
        }
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_INTERCEPTOR_MODULE));
    }

    public static synchronized Boolean shouldGenerateSchemaModule() {
        if (ThreadLocalContextHolder.getVariable(GENERATE_SCHEMA_MODULE) == null) {
            return true;
        }
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_SCHEMA_MODULE));
    }

    public static synchronized Boolean shouldGenerateKeycloakTheme() {
        if (ThreadLocalContextHolder.getVariable(GENERATE_KEYCLOAK_THEME) == null) {
            return false;
        }
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_KEYCLOAK_THEME));
    }

    public static synchronized Boolean shouldGenerateKarafModule() {
        if (ThreadLocalContextHolder.getVariable(GENERATE_KARAF_MODULE) == null) {
            return true;
        }
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_KARAF_MODULE));
    }

    public static synchronized Boolean shouldGenerateLauncherModule() {
        if (ThreadLocalContextHolder.getVariable(GENERATE_LAUNCHER_MODULE) == null) {
            return false;
        }
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_LAUNCHER_MODULE));
    }

    public static synchronized Boolean shouldGenerateModelModule() {
        if (ThreadLocalContextHolder.getVariable(GENERATE_MODEL_MODULE) == null) {
            return true;
        }
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_MODEL_MODULE));
    }

    public static synchronized Boolean shouldGenerateSdkModule() {
        if (ThreadLocalContextHolder.getVariable(GENERATE_SDK_MODULE) == null) {
            return true;
        }
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_SDK_MODULE));
    }

    public static synchronized Boolean shouldGenerateApplicationModule() {
        if (ThreadLocalContextHolder.getVariable(GENERATE_APPLICATION_MODULE) == null) {
            return true;
        }
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_APPLICATION_MODULE));
    }

    public static synchronized Boolean shouldGenerateRestModule() {
        if (ThreadLocalContextHolder.getVariable(GENERATE_REST_MODULE) == null) {
            return true;
        }
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_REST_MODULE));
    }

    public static synchronized Boolean shouldGenerateInternalModule() {
        if (ThreadLocalContextHolder.getVariable(GENERATE_INTERNAL_MODULE) == null) {
            return true;
        }
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_INTERNAL_MODULE));
    }

    public static synchronized Boolean shouldGenerateFrontendModule() {
        if (ThreadLocalContextHolder.getVariable(GENERATE_FRONTEND_MODULE) == null) {
            return true;
        }
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_FRONTEND_MODULE));
    }

    public static synchronized Boolean shouldGenerateSingleActorApplication() {
        if (ThreadLocalContextHolder.getVariable(GENERATE_WEBROOT_MODULE) != null &&
                Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_DEFAULT_WEBROOT_CONTENT))) {
            throw new IllegalArgumentException("Do not use 'generateSingleActorApplication' with 'generateWebrootModule'");
        }

        if (ThreadLocalContextHolder.getVariable(GENERATE_SINGLE_ACTOR_APPLICATION) == null) {
            return false;
        }
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_SINGLE_ACTOR_APPLICATION));
    }

    public static synchronized Boolean shouldGenerateWebrootModule() {
        if (shouldGenerateSingleActorApplication()) {
            return false;
        }
        if (ThreadLocalContextHolder.getVariable(GENERATE_WEBROOT_MODULE) == null) {
            return true;
        }
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_WEBROOT_MODULE));
    }

    public static synchronized Boolean shouldGenerateDefaultWebrootContent() {
        if (!shouldGenerateWebrootModule()) {
            return false;
        }
        if (ThreadLocalContextHolder.getVariable(GENERATE_DEFAULT_WEBROOT_CONTENT) == null) {
            return true;
        }
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_DEFAULT_WEBROOT_CONTENT));
    }

    // ---------- toolchain defaults and parameters (master D1/D4/D6) ----------

    private static String parameterOrDefault(String name, String defaultValue) {
        Object value = ThreadLocalContextHolder.getVariable(name);
        String text = value == null ? null : String.valueOf(value);
        return text == null || text.isBlank() ? defaultValue : text.trim();
    }

    /** Maven version the generated wrapper downloads: {@code mavenVersion}, default {@value #DEFAULT_MAVEN_VERSION}. */
    public static synchronized String toolchainMavenVersion() {
        return parameterOrDefault(MAVEN_VERSION, DEFAULT_MAVEN_VERSION);
    }

    /** Repository the wrapper downloads Maven from: {@code mavenRepoUrl} without trailing slash, default Maven Central. */
    public static synchronized String toolchainMavenRepoUrl() {
        String url = parameterOrDefault(MAVEN_REPO_URL, DEFAULT_MAVEN_REPO_URL);
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        return url;
    }

    /** Node version of every generated pin: {@code nodeVersion}, default {@value #DEFAULT_NODE_VERSION}. */
    public static synchronized String toolchainNodeVersion() {
        return parameterOrDefault(NODE_VERSION, DEFAULT_NODE_VERSION);
    }

    /** pnpm version of every generated pin: {@code pnpmVersion}, default {@value #DEFAULT_PNPM_VERSION}. */
    public static synchronized String toolchainPnpmVersion() {
        return parameterOrDefault(PNPM_VERSION, DEFAULT_PNPM_VERSION);
    }

    /** The frontend-maven-plugin version used by every pom and by {@code pnpmw} (one literal, defined here). */
    public static synchronized String toolchainFrontendPluginVersion() {
        return DEFAULT_FRONTEND_PLUGIN_VERSION;
    }

    /**
     * JDK pinned in {@code .sdkmanrc}: {@code sdkmanJava}, default {@value #DEFAULT_SDKMAN_JAVA}. The message of an
     * unsupported major version is logged first, because the engine rethrows a failed template expression without its
     * cause.
     */
    public static synchronized String toolchainSdkmanJava() {
        String version = parameterOrDefault(SDKMAN_JAVA, DEFAULT_SDKMAN_JAVA);
        if (!SUPPORTED_JAVA_MAJOR_VERSIONS.contains(javaMajorVersion(version))) {
            String problem = "Invalid " + SDKMAN_JAVA + ": '" + version + "' (supported Java versions: "
                    + String.join(", ", SUPPORTED_JAVA_MAJOR_VERSIONS) + ")";
            log.severe(problem);
            throw new IllegalArgumentException(problem);
        }
        return version;
    }

    /** Java major version of {@link #toolchainSdkmanJava()}, for the tags of the Docker base images. */
    public static synchronized String toolchainJavaMajorVersion() {
        return javaMajorVersion(toolchainSdkmanJava());
    }

    /** {@code 25} of {@code 25.0.1-tem} and of {@code 25-open}. */
    private static String javaMajorVersion(String version) {
        return version.split("[.-]", 2)[0];
    }

    /** mvnd pinned in {@code .sdkmanrc}: {@code sdkmanMvnd}, default {@value #DEFAULT_SDKMAN_MVND}. */
    public static synchronized String toolchainSdkmanMvnd() {
        return parameterOrDefault(SDKMAN_MVND, DEFAULT_SDKMAN_MVND);
    }

    public static synchronized Boolean isGenerateOpenApiAnnotations() {
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable(GENERATE_OPEN_API_ANNOTATIONS));
    }

    public static synchronized String getBaseUrl() {
        return (String) ThreadLocalContextHolder.getVariable(BASE_URL);
    }

    public static synchronized String getAuthenticationUrl() {
        return (String) ThreadLocalContextHolder.getVariable(AUTHENTICATION_URL);
    }

    public static synchronized String getSpecificationVersionNumber() {
        return (String) ThreadLocalContextHolder.getVariable(SPECIFICATION_VERSION_NUMBER);
    }
}
