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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Smoke run of the generated JSL {@code judo.sh} (change project-local-toolchain, master D3/D4/D13; test-plan
 * TP-25, TP-27, TP-34): Maven selection through {@code JUDO_MVN}, version evaluation, sdkman calls.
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

    // TP-25 (default selection): default selection: every Maven call hits the project's mvnw, mvnd is never called
    @Test
    void defaultSelectionUsesMvnw() throws Exception {
        SmokeEnv env = SmokeEnv.create("select-default").recordMaven(false);
        SmokeEnv.Result result = env.run(env.other, judoSh(env.project, CHEAP_BUILD));
        assertEquals(0, result.exit(), SmokeEnv.describe(result));
        assertEquals(1, mavenCalls(env).size(), mavenCalls(env).toString());
        assertTrue(mavenCalls(env).get(0).contains("install"), mavenCalls(env).get(0));
        assertEquals(List.of(), env.log("mvnd.log"), "mvnd never called");
        assertFalse(result.all().contains("JUDO_MVN"), "no notice without JUDO_MVN: " + SmokeEnv.describe(result));
    }

    // TP-25 (mvnd opt-in): JUDO_MVN=mvnd (on PATH) and an absolute path: build and daemon stop/purge go to mvnd; notice once, on stderr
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

    // TP-25 (empty JUDO_MVN): an empty JUDO_MVN is unset
    @Test
    void emptyJudoMvnIsUnset() throws Exception {
        SmokeEnv env = SmokeEnv.create("select-empty").recordMaven(false);
        SmokeEnv.Result result = env.run(env.other, SmokeEnv.vars("JUDO_MVN", ""), judoSh(env.project, CHEAP_BUILD));
        assertEquals(0, result.exit(), SmokeEnv.describe(result));
        assertEquals(1, mavenCalls(env).size(), mavenCalls(env).toString());
        assertEquals(List.of(), env.log("mvnd.log"));
        assertFalse(result.all().contains("JUDO_MVN"), SmokeEnv.describe(result));
    }

    // TP-25 (rejected values): any other value is rejected before anything runs
    @Test
    void otherJudoMvnValuesAreRejected() throws Exception {
        for (String value : List.of("mvn", "/usr/bin/true", "mvnw", "/opt/maven/bin/mvn")) {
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
        SmokeEnv env = SmokeEnv.create("sdk-missing").recordMaven(false);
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
        SmokeEnv env = SmokeEnv.create("sdk-off").recordMaven(false).withoutSdkman();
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
}
