package hu.blackbelt.judo.jsl.fullstack.karaf.project.test;

/*-
 * #%L
 * JUDO JSL Fullstack Karaf Project Template Test
 * %%
 * Copyright (C) 2018 - 2026 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Harness of the POSIX smoke run (change project-local-toolchain, master D13): a copy of the generated test-model
 * root (without {@code application/}) in an environment that has no global {@code mvn}, decoy {@code node}/{@code pnpm}
 * that fail when called, recording {@code mvnd}/{@code sdk} stubs, an isolated {@code MAVEN_USER_HOME} and the Maven
 * distribution served from the outer build's local repository ({@code MVNW_REPOURL=file://...}).
 * <p>
 * Environment (test-plan header): POSIX shell; {@code PATH} holds only symlinks to an allow-list of system tools plus the
 * stubs, so no global Maven can leak in; {@code MAVEN_ARGS} carries the outer build's settings, local repository and
 * offline flag; {@code npm_config_registry} is unreachable so a pnpm self-download fails visibly; {@code JUDO_SDKMAN=0}
 * unless a test says otherwise. The values come from system properties set by the surefire {@code smoke-run}
 * execution of the test pom.
 */
final class SmokeEnv {

    static final String MAVEN_VERSION = "3.9.10";
    static final String NODE_VERSION = "24.13.1";
    static final String PNPM_VERSION = "10.15.0";

    /** System tools linked into the isolated PATH (resolved from the real PATH; missing ones are skipped). */
    static final List<String> SYSTEM_TOOLS = List.of("sh", "bash", "env", "cat", "sed", "awk", "grep", "egrep", "head",
            "tail", "tr", "cut", "sort", "uniq", "mkdir", "rm", "cp", "mv", "ln", "chmod", "touch", "dirname", "basename",
            "ls", "find", "xargs", "date", "sleep", "tee", "printf", "uname", "wc", "expr", "test", "readlink",
            "realpath", "hostname", "curl", "unzip", "tar", "gzip", "gunzip", "mktemp", "id", "whoami", "git", "diff",
            "stat", "dd", "ps", "kill", "pwd", "echo", "true", "false", "rmdir", "od", "sleep", "cmp", "md5", "md5sum",
            "shasum", "sha256sum", "less", "tput", "stty", "locale");

    record Result(int exit, String out, String err) {
        String all() {
            return out + err;
        }
    }

    static final boolean WINDOWS = System.getProperty("os.name", "").toLowerCase().contains("win");

    final String name;
    final Path work;
    final Path project;
    final Path bin;
    final Path home;
    final Path mavenUserHome;
    final Path logs;
    final Path other;
    final Map<String, String> env = new LinkedHashMap<>();

    private SmokeEnv(String name, Path work) {
        this.name = name;
        this.work = work;
        this.project = work.resolve("project");
        this.bin = work.resolve("bin");
        this.home = work.resolve("home");
        this.mavenUserHome = work.resolve("maven-user-home");
        this.logs = work.resolve("logs");
        this.other = work.resolve("elsewhere");
    }

    // ---------- configuration from the surefire smoke-run execution ----------

    static String property(String key) {
        String value = System.getProperty(key);
        assertNotNull(value, "system property " + key + " (set by the smoke-run surefire execution of the test pom)");
        assertTrue(!value.isBlank() && !value.startsWith("${"), "system property " + key + " unresolved: " + value);
        return value;
    }

    /** A property written as {@code [value]} by the test pom (File / Boolean values), without the brackets. */
    static String optionalProperty(String key) {
        String value = System.getProperty(key);
        value = value != null && value.startsWith("[") && value.endsWith("]") ? value.substring(1, value.length() - 1).trim() : value;
        return value == null || value.isBlank() || value.startsWith("${") || value.equals("null") ? null : value;
    }

    static Path localRepository() {
        return Paths.get(property("smoke.localRepository"));
    }

    static boolean outerOffline() {
        return "true".equals(optionalProperty("smoke.offline"));
    }

    /** The outer build's Maven arguments: settings files, local repository and the offline flag. */
    static String outerMavenArgs() {
        List<String> args = new ArrayList<>();
        String user = optionalProperty("smoke.userSettings");
        if (user != null && Files.isRegularFile(Paths.get(user))) {
            args.addAll(List.of("-s", user));
        }
        String global = optionalProperty("smoke.globalSettings");
        if (global != null && Files.isRegularFile(Paths.get(global))) {
            args.addAll(List.of("-gs", global));
        }
        args.add("-Dmaven.repo.local=" + localRepository());
        if (outerOffline()) {
            args.add("-o");
        }
        return String.join(" ", args);
    }

    /**
     * Writes a settings file for a run that passes its own {@code -s} through {@code MAVEN_ARGS}: a copy of the outer
     * build's user settings (mirrors, servers, profiles) with {@code <localRepository>} set to the outer local repository.
     * <p>
     * Why a copy: Maven records, per cached artifact, the id of the repository it came from ({@code _remote.repositories})
     * and offline resolution only accepts an artifact whose recorded id is among the ids the run resolves against - after
     * mirroring. A bare settings file drops the outer mirror (CI: {@code judong-nexus-mirror}), so the run asks for
     * {@code central} / {@code judo-ng} and refuses what the warm-up downloaded through the mirror.
     */
    static Path writeSettingsLikeOuter(Path file) throws IOException {
        String user = optionalProperty("smoke.userSettings");
        String xml = user != null && Files.isRegularFile(Paths.get(user))
                ? Files.readString(Paths.get(user), StandardCharsets.UTF_8) : "<settings></settings>";
        String localRepository = "<localRepository>" + localRepository() + "</localRepository>";
        xml = xml.replaceAll("(?s)<!--.*?-->", "").replaceAll("(?s)<localRepository>.*?</localRepository>", "");
        java.util.regex.Matcher root = java.util.regex.Pattern.compile("<settings\\b[^>]*+(?<!/)>").matcher(xml);
        assertTrue(root.find(), "no <settings> element in " + (user != null ? user : "the generated default"));
        Files.writeString(file, new StringBuilder(xml).insert(root.end(), localRepository).toString(), StandardCharsets.UTF_8);
        return file;
    }

    /** {@code -s <settings>} plus the outer global settings (when there are any): the settings of an offline run. */
    static String settingsArgs(Path userSettings) {
        String global = optionalProperty("smoke.globalSettings");
        return "-s " + userSettings + (global != null && Files.isRegularFile(Paths.get(global)) ? " -gs " + global : "");
    }

    static String projectVersion() {
        return property("templateTestProjectVersion");
    }

    // ---------- creation ----------

    static void assumeSmokeCapable() {
        assumeFalse(WINDOWS, "the smoke run is POSIX only");
        assumeTrue(which("bash") != null && which("sh") != null, "bash and sh are needed");
    }

    static Path which(String tool) {
        String path = System.getenv("PATH");
        if (path == null) {
            return null;
        }
        for (String dir : path.split(java.io.File.pathSeparator)) {
            Path candidate = Paths.get(dir, tool);
            if (Files.isExecutable(candidate) && !Files.isDirectory(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    /** A fresh environment with a copy of the generated test-model root. */
    static SmokeEnv create(String name) {
        assumeSmokeCapable();
        try {
            Path base = GeneratedTrees.basedir().resolve("target/smoke");
            Files.createDirectories(base);
            Path work = Files.createTempDirectory(base, name + "-");
            SmokeEnv e = new SmokeEnv(name, work);
            e.init();
            return e;
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private void init() throws IOException {
        for (Path dir : List.of(bin, home, mavenUserHome, logs, other, home.resolve(".sdkman/bin"))) {
            Files.createDirectories(dir);
        }
        copyProject(GeneratedTrees.root(), project);
        for (String tool : SYSTEM_TOOLS) {
            Path real = which(tool);
            if (real != null && !Files.exists(bin.resolve(tool))) {
                Files.createSymbolicLink(bin.resolve(tool), real);
            }
        }
        for (String decoy : List.of("node", "pnpm", "npm", "npx")) {
            script(bin.resolve(decoy), "echo \"" + decoy + " $*\" >> \"$SMOKE_LOGS/decoy.log\"\nexit 99\n");
        }
        script(bin.resolve("mvnd"), "echo \"mvnd|$PWD|$*\" >> \"$SMOKE_LOGS/mvnd.log\"\nexit 0\n");
        Files.createDirectories(work.resolve("mvnd-home/bin"));
        script(work.resolve("mvnd-home/bin/mvnd"),
                "echo \"mvnd|$PWD|$*\" >> \"$SMOKE_LOGS/mvnd.log\"\nexit 0\n");
        installSdkmanStub();

        env.put("PATH", bin.toString());
        env.put("HOME", home.toString());
        env.put("JAVA_HOME", System.getProperty("java.home"));
        env.put("MAVEN_USER_HOME", mavenUserHome.toString());
        env.put("MVNW_REPOURL", "file://" + localRepository());
        env.put("MAVEN_ARGS", outerMavenArgs());
        env.put("npm_config_registry", "http://127.0.0.1:9");
        env.put("JUDO_SDKMAN", "0");
        env.put("SMOKE_LOGS", logs.toString());
        env.put("TMPDIR", Files.createDirectories(work.resolve("tmp")).toString());
        env.put("LANG", "C");
        env.put("TERM", "dumb");
    }

    /** Copies the generated root without {@code application/}, {@code target/}, {@code .nodejs} and the verify script. */
    static void copyProject(Path from, Path to) throws IOException {
        Files.createDirectories(to);
        try (Stream<Path> walk = Files.walk(from)) {
            for (Path source : (Iterable<Path>) walk::iterator) {
                Path relative = from.relativize(source);
                String first = relative.getNameCount() > 0 ? relative.getName(0).toString() : "";
                if (first.equals("application") || first.equals("target") || first.equals(".nodejs")
                        || first.equals("verify.groovy") || first.equals(".karaf")) {
                    continue;
                }
                Path target = to.resolve(relative.toString());
                if (Files.isDirectory(source)) {
                    Files.createDirectories(target);
                } else {
                    Files.copy(source, target, StandardCopyOption.COPY_ATTRIBUTES);
                }
            }
        }
    }

    static void script(Path file, String body) throws IOException {
        Files.writeString(file, "#!/bin/sh\n" + body, StandardCharsets.UTF_8);
        Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rwxr-xr-x"));
    }

    /** A fake sdkman whose {@code sdk} function records its calls and working directory. */
    private void installSdkmanStub() throws IOException {
        Files.writeString(home.resolve(".sdkman/bin/sdkman-init.sh"), String.join("\n",
                "sdk() {",
                "  echo \"cwd=$PWD args=$*\" >> \"$SMOKE_LOGS/sdk.log\"",
                "  if [ \"$1\" = env ] && [ -z \"$2\" ] && [ -n \"$SMOKE_SDK_ENV_FAILS_ONCE\" ] && [ ! -f \"$SMOKE_LOGS/sdk.installed\" ]; then",
                "    echo \"stub sdk: candidate not installed\" >&2",
                "    return 1",
                "  fi",
                "  if [ \"$1\" = env ] && [ \"$2\" = install ]; then touch \"$SMOKE_LOGS/sdk.installed\"; fi",
                "  if [ \"$1\" = selfupdate ]; then touch \"$SMOKE_LOGS/sdk.selfupdated\"; fi",
                "  if [ \"$1\" = env ] && [ -n \"$SMOKE_SDK_MVND_DIR\" ] \\",
                "     && { [ -z \"$SMOKE_SDK_MVND_AFTER_SELFUPDATE\" ] || [ -f \"$SMOKE_LOGS/sdk.selfupdated\" ]; }; then",
                "    PATH=\"$SMOKE_SDK_MVND_DIR:$PATH\"; export PATH",
                "  fi",
                "  return 0",
                "}",
                ""));
    }

    /** Without a global {@code mvnd}: the stub is removed from the isolated {@code PATH} (a machine without mvnd). */
    SmokeEnv withoutMvnd() throws IOException {
        Files.deleteIfExists(bin.resolve("mvnd"));
        return this;
    }

    /**
     * {@code mvnd} only where sdkman puts it: no {@code mvnd} on the isolated {@code PATH}; the stub's {@code sdk env}
     * (and {@code sdk env install}) prepends the directory of a recording {@code mvnd} to {@code PATH}, as the real
     * {@code sdk env} does for the candidate pinned in {@code .sdkmanrc}. Needs {@code JUDO_SDKMAN} unset for the run.
     */
    SmokeEnv withMvndFromSdkEnv() throws IOException {
        return withMvndFromSdkEnv(false);
    }

    /** As {@link #withMvndFromSdkEnv()}; with {@code onlyAfterSelfupdate} {@code sdk env} provides mvnd only after a {@code sdk selfupdate}. */
    SmokeEnv withMvndFromSdkEnv(boolean onlyAfterSelfupdate) throws IOException {
        withoutMvnd();
        if (onlyAfterSelfupdate) {
            env.put("SMOKE_SDK_MVND_AFTER_SELFUPDATE", "1");
        }
        Path dir = Files.createDirectories(work.resolve("sdk-candidates/mvnd/bin"));
        script(dir.resolve("mvnd"), "echo \"mvnd|$PWD|$*\" >> \"$SMOKE_LOGS/mvnd.log\"\nexit 0\n");
        env.put("SMOKE_SDK_MVND_DIR", dir.toString());
        return this;
    }

    /** Without any sdkman: no {@code $HOME/.sdkman}. */
    SmokeEnv withoutSdkman() throws IOException {
        try (Stream<Path> walk = Files.walk(home.resolve(".sdkman"))) {
            for (Path p : walk.sorted(java.util.Comparator.reverseOrder()).collect(Collectors.toList())) {
                Files.delete(p);
            }
        }
        return this;
    }

    /**
     * Replaces the project's {@code mvnw} by a recorder (log {@code maven.log}: working directory, arguments, MAVEN_ARGS).
     * With {@code passthrough} it then runs the real wrapper ({@code real/mvnw}); without it, it answers
     * {@code help:evaluate} with the project version and succeeds.
     */
    SmokeEnv recordMaven(boolean passthrough) throws IOException {
        // The real wrapper derives the Maven command from its own file name (mvnw -> mvn): it keeps its name and its
        // .mvn/wrapper/maven-wrapper.properties next to it, in real/.
        Path real = project.resolve("real");
        if (!Files.exists(real)) {
            Files.createDirectories(real.resolve(".mvn/wrapper"));
            Files.move(project.resolve("mvnw"), real.resolve("mvnw"));
            Files.copy(project.resolve(".mvn/wrapper/maven-wrapper.properties"),
                    real.resolve(".mvn/wrapper/maven-wrapper.properties"));
        }
        script(project.resolve("mvnw"), String.join("\n",
                "echo \"mvnw|$PWD|$*|MAVEN_ARGS=$MAVEN_ARGS\" >> \"$SMOKE_LOGS/maven.log\"",
                passthrough ? "exec \"${0%/*}/real/mvnw\" \"$@\""
                        : "case \"$*\" in *help:evaluate*) echo " + projectVersion() + " ;; esac\nexit 0",
                ""));
        return this;
    }

    /** A fixture module with a {@code package.json} (scripts {@code fail3}, {@code hello}) under the project root. */
    Path fixtureModule(String packageManager) throws IOException {
        Path module = Files.createDirectories(project.resolve("fixture"));
        Files.writeString(module.resolve("package.json"), "{\n  \"name\": \"fixture\",\n  \"version\": \"1.0.0\",\n"
                + "  \"private\": true,\n"
                + (packageManager == null ? "" : "  \"packageManager\": \"" + packageManager + "\",\n")
                + "  \"scripts\": {\n    \"fail3\": \"node -e \\\"process.exit(3)\\\"\",\n"
                + "    \"hello\": \"node -e \\\"console.log('hello')\\\"\"\n  }\n}\n");
        return module;
    }

    // ---------- provisioned toolchain cache ----------

    private static Path provisioned;

    /**
     * A {@code .nodejs} directory populated once by a real {@code ./pnpmw -v} (the first-use path), copied into later
     * environments that need "cached node/pnpm" as a precondition.
     */
    static synchronized Path provisionedNodejs() throws Exception {
        if (provisioned == null) {
            SmokeEnv seed = create("seed");
            Result result = seed.run(seed.project, "./pnpmw", "-v");
            assertTrue(result.exit() == 0 && result.out().trim().equals(PNPM_VERSION),
                    "seeding .nodejs through ./pnpmw -v failed:\n" + result.all());
            provisioned = seed.project.resolve(".nodejs");
        }
        return provisioned;
    }

    /**
     * Precondition of every run that executes Maven offline ({@code -o}): the outer build's local repository holds the
     * frontend plugin with its dependencies and the node / pnpm archives (the plugin caches them there; they come from
     * nodejs.org / the npm registry, so they cannot be resolved by a pom-level {@code dependency:get}). Done by the same
     * online {@code ./pnpmw -v} that seeds {@link #provisionedNodejs()}, so the test does not depend on a developer's
     * pre-populated {@code ~/.m2} or on the order the tests run in (a clean CI runner has neither).
     */
    SmokeEnv withWarmLocalRepository() throws Exception {
        provisionedNodejs();
        Path plugin = localRepository().resolve("com/github/eirslett/frontend-maven-plugin/" + ToolchainVersionsTest.PLUGIN_DEFAULT
                + "/frontend-maven-plugin-" + ToolchainVersionsTest.PLUGIN_DEFAULT + ".jar");
        assertTrue(Files.isRegularFile(plugin), "the warm-up (./pnpmw -v) did not leave the frontend plugin in the local repository: "
                + plugin);
        return this;
    }

    SmokeEnv withProvisionedNodejs() throws Exception {
        copyTree(provisionedNodejs(), project.resolve(".nodejs"));
        return this;
    }

    static void copyTree(Path from, Path to) throws IOException, InterruptedException {
        Files.createDirectories(to.getParent());
        Process process = new ProcessBuilder("cp", "-R", from.toString(), to.toString()).redirectErrorStream(true).start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(process.waitFor() == 0, "cp -R failed: " + output);
    }

    // ---------- running ----------

    /** Variables to set (value) or remove (null value) for one run: key, value, key, value, ... */
    static Map<String, String> vars(String... keyValues) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    Result run(Path cwd, String... command) throws Exception {
        return run(cwd, Map.of(), command);
    }

    /** Runs a command; an {@code extra} entry with a {@code null} value removes the variable. */
    Result run(Path cwd, Map<String, String> extra, String... command) throws Exception {
        Map<String, String> environment = new LinkedHashMap<>(env);
        extra.forEach((k, v) -> {
            if (v == null) {
                environment.remove(k);
            } else {
                environment.put(k, v);
            }
        });
        // a bare command name such as ./judo.sh is resolved against the working directory by the shell
        Path out = Files.createTempFile(work, "out-", ".txt");
        Path err = Files.createTempFile(work, "err-", ".txt");
        ProcessBuilder builder = new ProcessBuilder(command).directory(cwd.toFile())
                .redirectOutput(out.toFile()).redirectError(err.toFile());
        builder.environment().clear();
        builder.environment().putAll(environment);
        Process process = builder.start();
        process.getOutputStream().close();
        if (!process.waitFor(20, TimeUnit.MINUTES)) {
            process.descendants().forEach(ProcessHandle::destroyForcibly);
            process.destroyForcibly();
            throw new AssertionError("timeout: " + String.join(" ", command));
        }
        return new Result(process.exitValue(), Files.readString(out, StandardCharsets.UTF_8),
                Files.readString(err, StandardCharsets.UTF_8));
    }

    /** The lines of a recorder log, empty when the log does not exist. */
    List<String> log(String file) throws IOException {
        Path path = logs.resolve(file);
        return Files.exists(path) ? Files.readAllLines(path) : List.of();
    }

    static String describe(Result result) {
        return "exit=" + result.exit() + "\n--- stdout ---\n" + result.out() + "--- stderr ---\n" + result.err();
    }

    static List<String> nonEmptyLines(String text) {
        return Arrays.stream(text.split("\\R")).filter(l -> !l.isBlank()).collect(Collectors.toList());
    }
}
