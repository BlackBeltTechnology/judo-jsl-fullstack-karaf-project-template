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

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Smoke run of the generated JSL {@code judo.sh} (change project-local-toolchain, master D3/D4/D13; test-plan
 * TP-25, TP-27, TP-34; change mvnd-default M1..M5): Maven selection through {@code JUDO_MVN} (mvnd by default, the
 * wrapper as switch and fallback), version evaluation, sdkman calls. Tests that need the wrapper as the Maven (real
 * {@code generate-root}, sdkman scenarios) run without an {@code mvnd} on {@code PATH}.
 * Maven itself is replaced by a recorder where the scenario only observes which Maven is called.
 */
class JudoShSmokeTest {

    /** The cheapest build: one Maven call, no Karaf, no model build. */
    static final String[] CHEAP_BUILD = {"build", "-KA", "-M"};

    static String[] judoSh(Path project, String... arguments) {
        String[] command = new String[arguments.length + 1];
        command[0] = project.resolve("judo.sh").toString();
        System.arraycopy(arguments, 0, command, 1, arguments.length);
        return command;
    }

    static List<String> mavenCalls(SmokeEnv env) throws IOException {
        return env.log("maven.log");
    }

    /** Lines of stderr that carry a Maven selection notice (they all name JUDO_MVN). */
    static List<String> notices(SmokeEnv.Result result) {
        return SmokeEnv.nonEmptyLines(result.err()).stream().filter(l -> l.contains("JUDO_MVN")).toList();
    }

    // TP-25 (default selection) (change mvnd-default): unset JUDO_MVN with mvnd available: build and daemon stop/purge go to mvnd, no notice
    @Test
    void defaultSelectionUsesMvnd() throws Exception {
        SmokeEnv env = SmokeEnv.create("select-default").recordMaven(false);
        SmokeEnv.Result result = env.run(env.other, SmokeEnv.vars("JUDO_MVN", null), judoSh(env.project, CHEAP_BUILD));
        assertEquals(0, result.exit(), SmokeEnv.describe(result));
        List<String> calls = env.log("mvnd.log");
        assertTrue(calls.stream().anyMatch(l -> l.contains("--purge") && l.contains("--stop")), "daemon stop/purge on mvnd: " + calls);
        assertTrue(calls.stream().anyMatch(l -> l.contains("install") && l.contains("-f")), "build on mvnd: " + calls);
        assertEquals(List.of(), mavenCalls(env), "mvnw never called");
        assertFalse(result.all().contains("JUDO_MVN"), "no notice for the default mvnd: " + SmokeEnv.describe(result));
    }

    // TP-25 (fallback): unset JUDO_MVN without mvnd: every Maven call hits the project's mvnw, no daemon command, one stderr notice
    @Test
    void defaultSelectionFallsBackToMvnwWithOneNotice() throws Exception {
        SmokeEnv env = SmokeEnv.create("select-fallback").recordMaven(false).withoutMvnd();
        SmokeEnv.Result result = env.run(env.other, SmokeEnv.vars("JUDO_MVN", null), judoSh(env.project, CHEAP_BUILD));
        assertEquals(0, result.exit(), SmokeEnv.describe(result));
        assertEquals(1, mavenCalls(env).size(), mavenCalls(env).toString());
        assertTrue(mavenCalls(env).get(0).contains("install"), mavenCalls(env).get(0));
        assertFalse(mavenCalls(env).get(0).contains("--stop"), "no daemon command with the wrapper: " + mavenCalls(env));
        assertEquals(List.of(), env.log("mvnd.log"), "mvnd never called");
        assertEquals(1, notices(result).size(), "exactly one notice on stderr: " + SmokeEnv.describe(result));
        assertTrue(notices(result).get(0).contains("JUDO_MVN=mvnw"), "the notice names the switch: " + notices(result));
        assertTrue(notices(result).get(0).contains("mvnw"), "the notice names the fallback: " + notices(result));
        assertFalse(result.out().contains("JUDO_MVN"), "never on stdout: " + SmokeEnv.describe(result));
    }

    // TP-25 (sdk env mvnd): mvnd that only sdk env puts on PATH is selected (resolved after the sdkman step), no notice
    @Test
    void mvndMadeAvailableBySdkEnvIsUsed() throws Exception {
        SmokeEnv env = SmokeEnv.create("select-sdk-mvnd").recordMaven(false).withMvndFromSdkEnv();
        SmokeEnv.Result result = env.run(env.other, SmokeEnv.vars("JUDO_SDKMAN", null, "JUDO_MVN", null),
                judoSh(env.project, CHEAP_BUILD));
        assertEquals(0, result.exit(), SmokeEnv.describe(result));
        assertEquals(List.of(), mavenCalls(env), "mvnw never called");
        List<String> calls = env.log("mvnd.log");
        assertTrue(calls.stream().anyMatch(l -> l.contains("--purge") && l.contains("--stop")), calls.toString());
        assertTrue(calls.stream().anyMatch(l -> l.contains("install") && l.contains("-f")), calls.toString());
        assertEquals(1, env.log("sdk.log").size(), env.log("sdk.log").toString());
        assertFalse(result.all().contains("JUDO_MVN"), "no notice: " + SmokeEnv.describe(result));
    }

    // TP-25 (update resolves after sdkman): update refreshes sdkman first, then resolves: mvnd that sdk env provides only after the selfupdate is used
    @Test
    void updateResolvesAfterTheSdkmanRefresh() throws Exception {
        SmokeEnv env = SmokeEnv.create("select-update").recordMaven(false).withMvndFromSdkEnv(true);
        SmokeEnv.Result result = env.run(env.other, SmokeEnv.vars("JUDO_SDKMAN", null, "JUDO_MVN", null),
                judoSh(env.project, "update"));
        assertEquals(0, result.exit(), SmokeEnv.describe(result));
        List<String> sdk = env.log("sdk.log");
        assertTrue(sdk.size() >= 2 && sdk.get(sdk.size() - 2).endsWith("args=selfupdate") && sdk.get(sdk.size() - 1).endsWith("args=env"),
                "selfupdate, then the pins again: " + sdk);
        assertEquals(List.of(), mavenCalls(env), "mvnw never called");
        assertTrue(env.log("mvnd.log").stream().anyMatch(l -> l.contains("clean compile") && l.contains("-DupdateJudoVersions=true")),
                env.log("mvnd.log").toString());
        assertFalse(result.all().contains("JUDO_MVN"), "no notice: " + SmokeEnv.describe(result));
    }

    // TP-25 (wrapper switch): JUDO_MVN=mvnw (also mvnw.cmd and the root's own path) with mvnd available: wrapper, no mvnd, one notice
    @Test
    void wrapperSwitchUsesMvnw() throws Exception {
        for (String value : java.util.Arrays.asList("mvnw", "mvnw.cmd", null)) {
            SmokeEnv env = SmokeEnv.create("select-mvnw").recordMaven(false);
            String selected = value != null ? value : env.project.resolve("mvnw").toString();
            SmokeEnv.Result result = env.run(env.other, SmokeEnv.vars("JUDO_MVN", selected), judoSh(env.project, CHEAP_BUILD));
            assertEquals(0, result.exit(), selected + ": " + SmokeEnv.describe(result));
            assertEquals(1, mavenCalls(env).size(), selected + ": " + mavenCalls(env));
            assertTrue(mavenCalls(env).get(0).contains("install"), mavenCalls(env).get(0));
            assertFalse(mavenCalls(env).get(0).contains("--stop"), "no daemon command with the wrapper: " + mavenCalls(env));
            assertEquals(List.of(), env.log("mvnd.log"), selected + ": no mvnd command");
            assertEquals(1, notices(result).size(), selected + ": exactly one notice on stderr: " + SmokeEnv.describe(result));
            assertFalse(result.out().contains("JUDO_MVN"), selected + ": never on stdout: " + SmokeEnv.describe(result));
        }
    }

    // TP-25 (mvnd explicit): JUDO_MVN=mvnd (on PATH) and an absolute path: build and daemon stop/purge go to mvnd; notice once, on stderr
    @Test
    void mvndOptIn() throws Exception {
        for (String mvnd : java.util.Arrays.asList("mvnd", null)) {
            SmokeEnv env = SmokeEnv.create("select-mvnd").recordMaven(false);
            String value = mvnd != null ? mvnd : env.work.resolve("mvnd-home/bin/mvnd").toString();
            SmokeEnv.Result result = env.run(env.other, SmokeEnv.vars("JUDO_MVN", value), judoSh(env.project, CHEAP_BUILD));
            assertEquals(0, result.exit(), value + ": " + SmokeEnv.describe(result));
            List<String> calls = env.log("mvnd.log");
            assertTrue(calls.stream().anyMatch(l -> l.contains("--purge") && l.contains("--stop")),
                    value + ": daemon stop/purge on mvnd: " + calls);
            assertTrue(calls.stream().anyMatch(l -> l.contains("install") && l.contains("-f")),
                    value + ": build on mvnd: " + calls);
            assertEquals(List.of(), mavenCalls(env), value + ": mvnw never called");
            long notices = SmokeEnv.nonEmptyLines(result.err()).stream()
                    .filter(l -> l.contains("JUDO_MVN") && l.contains("mvnd")).count();
            assertEquals(1, notices, value + ": notice exactly once on stderr: " + SmokeEnv.describe(result));
            assertFalse(result.out().contains("JUDO_MVN"), value + ": no notice on stdout: " + SmokeEnv.describe(result));
        }
    }

    // TP-25 (explicit mvnd missing): an explicit mvnd that cannot be executed fails, naming the wrapper switch; no Maven runs
    @Test
    void explicitMvndMissingFails() throws Exception {
        for (String value : List.of("mvnd", "/nonexistent/bin/mvnd")) {
            SmokeEnv env = SmokeEnv.create("select-mvnd-missing").recordMaven(false).withoutMvnd();
            SmokeEnv.Result result = env.run(env.other, SmokeEnv.vars("JUDO_MVN", value), judoSh(env.project, CHEAP_BUILD));
            assertNotEquals(0, result.exit(), value + ": " + SmokeEnv.describe(result));
            assertTrue(result.err().contains("JUDO_MVN=mvnw"), value + ": stderr names JUDO_MVN=mvnw: " + SmokeEnv.describe(result));
            assertEquals(List.of(), mavenCalls(env), value + ": no Maven");
            assertEquals(List.of(), env.log("mvnd.log"), value + ": no mvnd");
        }
    }

    // TP-25 (empty JUDO_MVN): an empty JUDO_MVN is unset (mvnd when there is one, else the fallback)
    @Test
    void emptyJudoMvnIsUnset() throws Exception {
        SmokeEnv env = SmokeEnv.create("select-empty").recordMaven(false);
        SmokeEnv.Result result = env.run(env.other, SmokeEnv.vars("JUDO_MVN", ""), judoSh(env.project, CHEAP_BUILD));
        assertEquals(0, result.exit(), SmokeEnv.describe(result));
        assertEquals(List.of(), mavenCalls(env), "mvnd is used when there is one");
        assertFalse(env.log("mvnd.log").isEmpty(), "mvnd called");
        assertFalse(result.all().contains("JUDO_MVN"), SmokeEnv.describe(result));

        SmokeEnv without = SmokeEnv.create("select-empty-fallback").recordMaven(false).withoutMvnd();
        SmokeEnv.Result fallback = without.run(without.other, SmokeEnv.vars("JUDO_MVN", ""), judoSh(without.project, CHEAP_BUILD));
        assertEquals(0, fallback.exit(), SmokeEnv.describe(fallback));
        assertEquals(1, mavenCalls(without).size(), mavenCalls(without).toString());
        assertEquals(List.of(), without.log("mvnd.log"));
        assertEquals(1, notices(fallback).size(), SmokeEnv.describe(fallback));
    }

    // TP-25 (rejected values): any other value (also a wrapper of another directory) is rejected before anything runs
    @Test
    void otherJudoMvnValuesAreRejected() throws Exception {
        SmokeEnv probe = SmokeEnv.create("select-rejected-values");
        for (String value : List.of("mvn", "/usr/bin/true", "/opt/maven/bin/mvn", "/other/project/mvnw",
                probe.other.resolve("mvnw").toString(), probe.other.resolve("mvnw.cmd").toString())) {
            SmokeEnv env = SmokeEnv.create("select-rejected").recordMaven(false);
            SmokeEnv.Result result = env.run(env.other, SmokeEnv.vars("JUDO_MVN", value, "JUDO_SDKMAN", null),
                    judoSh(env.project, CHEAP_BUILD));
            assertNotEquals(0, result.exit(), value + ": " + SmokeEnv.describe(result));
            assertTrue(result.err().contains("JUDO_MVN"), value + ": stderr names JUDO_MVN: " + SmokeEnv.describe(result));
            assertEquals(List.of(), mavenCalls(env), value + ": no Maven");
            assertEquals(List.of(), env.log("mvnd.log"), value + ": no mvnd");
            assertEquals(List.of(), env.log("sdk.log"), value + ": no sdk call before validation");
        }
    }

    // TP-25 (validation before usage): the value is validated before the no-argument usage and before any command (also one that runs no Maven)
    @Test
    void invalidJudoMvnIsRejectedBeforeUsageAndVersion() throws Exception {
        SmokeEnv env = SmokeEnv.create("select-rejected-early").recordMaven(false);
        for (String[] arguments : new String[][] {{}, {"version"}, {"status"}}) {
            SmokeEnv.Result result = env.run(env.other, SmokeEnv.vars("JUDO_MVN", "mvn", "JUDO_SDKMAN", null),
                    judoSh(env.project, arguments));
            assertNotEquals(0, result.exit(), String.join(" ", arguments) + ": " + SmokeEnv.describe(result));
            assertTrue(result.err().contains("JUDO_MVN"), SmokeEnv.describe(result));
            assertFalse(result.out().contains("USAGE"), "no usage text: " + SmokeEnv.describe(result));
        }
        assertEquals(List.of(), mavenCalls(env));
        assertEquals(List.of(), env.log("sdk.log"));
    }

    // TP-25 (version resolves nothing): commands that run no build do not resolve the selection: no mvnd needed, no notice
    @Test
    void versionResolvesNothing() throws Exception {
        // the real wrapper evaluates the version (the recorder only answers the exact help:evaluate goal)
        SmokeEnv env = SmokeEnv.create("select-version").withoutMvnd();
        for (String value : List.of("mvnd", "mvnw")) {
            SmokeEnv.Result result = env.run(env.other, SmokeEnv.vars("JUDO_MVN", value), judoSh(env.project, "version"));
            assertEquals(0, result.exit(), value + ": " + SmokeEnv.describe(result));
            assertEquals(SmokeEnv.projectVersion() + "\n", result.out(), value + ": stdout is exactly the version: " + SmokeEnv.describe(result));
            assertEquals(List.of(), notices(result), value + ": no selection notice: " + SmokeEnv.describe(result));
        }
        assertEquals(List.of(), env.log("mvnd.log"), "no mvnd call");
    }

    // TP-25 (version resolves nothing, recorder): with a recording wrapper the only Maven call of "version" is the version
    // evaluation (maven-help-plugin evaluate), whatever JUDO_MVN says; no mvnd, no notice. The recorder prints the version
    // only for a goal spelled help:evaluate, so the output is not compared here (the real-wrapper test above does).
    @Test
    void versionRunsOnlyTheVersionEvaluation() throws Exception {
        SmokeEnv env = SmokeEnv.create("select-version-recorded").recordMaven(false).withoutMvnd();
        for (String value : List.of("mvnd", "mvnw")) {
            SmokeEnv.Result result = env.run(env.other, SmokeEnv.vars("JUDO_MVN", value), judoSh(env.project, "version"));
            assertEquals(0, result.exit(), value + ": " + SmokeEnv.describe(result));
            assertEquals(List.of(), notices(result), value + ": no selection notice: " + SmokeEnv.describe(result));
        }
        assertEquals(List.of(), env.log("mvnd.log"), "no mvnd call");
        assertEquals(2, mavenCalls(env).size(), "one version evaluation per run: " + mavenCalls(env));
        assertTrue(mavenCalls(env).stream().allMatch(l -> l.matches(".*maven-help-plugin:[^ ]*:evaluate .*")),
                "only the version evaluation (help:evaluate): " + mavenCalls(env));
    }

    // TP-27: version from another directory, on first use of the wrapper (Maven not downloaded yet)
    @Test
    void versionFromAnotherDirectoryOnFirstUse() throws Exception {
        SmokeEnv env = SmokeEnv.create("version");
        assertEquals(0, env.mavenUserHome.toFile().list().length, "Maven is not downloaded yet");
        SmokeEnv.Result result = env.run(env.other, judoSh(env.project, "version"));
        assertEquals(0, result.exit(), SmokeEnv.describe(result));
        assertEquals(SmokeEnv.projectVersion() + "\n", result.out(), "stdout is exactly the version: " + SmokeEnv.describe(result));
        assertTrue(Files.isDirectory(env.mavenUserHome.resolve("wrapper/dists")), "the wrapper downloaded Maven during the call");
    }

    static String cwdOf(String sdkLogLine) {
        return sdkLogLine.replaceFirst("^cwd=(.*) args=.*$", "$1");
    }

    // TP-34 (sdk env from the project root): sdkman is applied from the project root, once, without installing anything
    @Test
    void sdkmanFromProjectRootWithoutInstall() throws Exception {
        SmokeEnv env = SmokeEnv.create("sdk-root").recordMaven(false);
        SmokeEnv.Result result = env.run(env.other, SmokeEnv.vars("JUDO_SDKMAN", null), judoSh(env.project, CHEAP_BUILD));
        assertEquals(0, result.exit(), SmokeEnv.describe(result));
        List<String> sdk = env.log("sdk.log");
        assertEquals(1, sdk.size(), sdk.toString());
        assertTrue(sdk.get(0).endsWith("args=env"), sdk.get(0));
        assertEquals(env.project.toRealPath(), Path.of(cwdOf(sdk.get(0))).toRealPath(), "sdk env runs in the project root");
        assertFalse(sdk.stream().anyMatch(l -> l.contains("install") || l.contains("selfupdate")), sdk.toString());
    }

    // TP-34 (missing candidate): a missing candidate is installed, judo.sh continues
    @Test
    void missingCandidateIsInstalled() throws Exception {
        SmokeEnv env = SmokeEnv.create("sdk-missing").recordMaven(false).withoutMvnd();
        SmokeEnv.Result result = env.run(env.other,
                SmokeEnv.vars("JUDO_SDKMAN", null, "SMOKE_SDK_ENV_FAILS_ONCE", "1"), judoSh(env.project, CHEAP_BUILD));
        assertEquals(0, result.exit(), SmokeEnv.describe(result));
        List<String> sdk = env.log("sdk.log");
        assertEquals(2, sdk.size(), sdk.toString());
        assertTrue(sdk.get(0).endsWith("args=env"), sdk.toString());
        assertTrue(sdk.get(1).endsWith("args=env install"), sdk.toString());
        for (String line : sdk) {
            assertEquals(env.project.toRealPath(), Path.of(cwdOf(line)).toRealPath(), line);
        }
        assertEquals(1, mavenCalls(env).size(), "judo.sh continued: " + mavenCalls(env));
    }

    // TP-34 (JUDO_SDKMAN=0): JUDO_SDKMAN=0 skips every sdkman call, also in update, and never downloads sdkman
    @Test
    void sdkmanCanBeSwitchedOff() throws Exception {
        SmokeEnv env = SmokeEnv.create("sdk-off").recordMaven(false).withoutMvnd().withoutSdkman();
        Path curl = env.bin.resolve("curl");
        Files.deleteIfExists(curl);
        SmokeEnv.script(curl, "echo \"curl $*\" >> \"$SMOKE_LOGS/curl.log\"\nexit 22\n");

        SmokeEnv.Result update = env.run(env.other, SmokeEnv.vars("JUDO_SDKMAN", "0"), judoSh(env.project, "update"));
        assertEquals(0, update.exit(), SmokeEnv.describe(update));
        List<String> calls = mavenCalls(env);
        assertEquals(1, calls.size(), calls.toString());
        assertTrue(calls.get(0).contains("-DgenerateRoot") && calls.get(0).contains("-DupdateJudoVersions=true"), calls.get(0));

        SmokeEnv.Result cheap = env.run(env.other, SmokeEnv.vars("JUDO_SDKMAN", "0"), judoSh(env.project, CHEAP_BUILD));
        assertEquals(0, cheap.exit(), SmokeEnv.describe(cheap));
        assertEquals(List.of(), env.log("sdk.log"), "no sdk call");
        assertEquals(List.of(), env.log("curl.log"), "no sdkman download");
        assertFalse(Files.exists(env.home.resolve(".sdkman")), "no sdkman installed");
        assertEquals(List.of(), env.log("mvnd.log"));
    }

    // update with sdkman present: from the project root, sdkman itself refreshed, candidates installed only when missing
    @Test
    void updateRefreshesSdkmanFromTheProjectRoot() throws Exception {
        SmokeEnv env = SmokeEnv.create("sdk-update").recordMaven(false);
        SmokeEnv.Result update = env.run(env.other, SmokeEnv.vars("JUDO_SDKMAN", null), judoSh(env.project, "update"));
        assertEquals(0, update.exit(), SmokeEnv.describe(update));
        List<String> sdk = env.log("sdk.log");
        assertTrue(sdk.stream().anyMatch(l -> l.endsWith("args=selfupdate")), "sdkman is updated: " + sdk);
        assertTrue(sdk.stream().allMatch(l -> l.endsWith("args=env") || l.endsWith("args=selfupdate")),
                "candidates are installed only when missing, nothing else is called: " + sdk);
        for (String line : sdk) {
            assertEquals(env.project.toRealPath(), Path.of(cwdOf(line)).toRealPath(), line);
        }
    }

    /** The generator block of the project's root .gitignore. */
    static List<String> block(SmokeEnv env) {
        return GeneratedTrees.generatorBlock(GeneratedTrees.read(env.project.resolve(".gitignore")));
    }

    static int count(String text, String needle) {
        String plain = text.replaceAll("\u001B\\[[0-9;]*m", "");
        int count = 0;
        for (int at = plain.indexOf(needle); at >= 0; at = plain.indexOf(needle, at + 1)) {
            count++;
        }
        return count;
    }

    // spec "Later regenerations stay clean" (TP-10 for ESM; JSL has no TP row of its own, same contract): a later change of
    // the template's exclusion list applies in one generate-root, without a stale .gitignore checksum
    @Test
    void laterExclusionChangesApplyInOneRun() throws Exception {
        // real Maven, no recorder: a replaced mvnw would be a modified tracked file. The pom's template and generator
        // versions are set for this run: the in-tree template and the generator plugin of this build.
        SmokeEnv env = SmokeEnv.create("generate-root").withoutMvnd();
        String versions = " -Djudo-jsl-fullstack-karaf-project-template-version=" + SmokeEnv.projectVersion()
                + " -Djudo-meta-jsl-version=" + SmokeEnv.property("smoke.judoMetaJslVersion");
        Map<String, String> extra = SmokeEnv.vars("MAVEN_ARGS", env.env.get("MAVEN_ARGS") + versions);

        SmokeEnv.Result first = env.run(env.other, extra, judoSh(env.project, "generate-root"));
        assertEquals(0, first.exit(), SmokeEnv.describe(first));
        List<String> before = block(env);
        assertTrue(before.contains("README.adoc"), "README.adoc is listed (not on the exclusion list): " + before);
        for (String file : WrapperFilesTest.TOOLCHAIN_FILES) {
            assertFalse(before.contains(file), file + " is committed: " + before);
        }

        // the template now excludes README.adoc as well: a project override of the root pom template stands for it
        Path template = GeneratedTrees.basedir().getParent()
                .resolve("judo-jsl-fullstack-karaf-project-template-root/src/main/resources/pom.xml.hbs");
        String patched = Files.readString(template).replaceFirst("(<ignoredFiles>[^<]*)(</ignoredFiles>)", "$1,README.adoc$2");
        assertNotEquals(Files.readString(template), patched, "ignoredFiles patched");
        Files.writeString(env.project.resolve("generator-overrides/pom.xml.hbs"), patched);

        SmokeEnv.Result second = env.run(env.other, extra, judoSh(env.project, "generate-root"));
        assertEquals(0, second.exit(), SmokeEnv.describe(second));
        // the first Maven run synchronises with the pom it started with, the second one with the regenerated pom
        assertEquals(2, count(second.out(), "synchronizeGitignore (synchronize-root-gitignore)"),
                "generation and one more sync/checksum run: " + SmokeEnv.describe(second));
        assertEquals(1, count(second.out(), "(generate-root)"), "generated once");
        assertFalse(block(env).contains("README.adoc"), "the new exclusion applies in this very run: " + block(env));
        assertTrue(Files.readString(env.project.resolve("pom.xml")).contains("README.adoc</ignoredFiles>"),
                "the regenerated pom carries the new entry");

        // no stale .gitignore checksum: it matches the file and the next run raises no checksum error
        assertEquals(WrapperFilesTest.md5(env.project.resolve(".gitignore")),
                GeneratedTrees.trackedFiles(env.project).get(".gitignore"));
        SmokeEnv.Result third = env.run(env.other, extra, judoSh(env.project, "generate-root"));
        assertEquals(0, third.exit(), SmokeEnv.describe(third));
    }
}
