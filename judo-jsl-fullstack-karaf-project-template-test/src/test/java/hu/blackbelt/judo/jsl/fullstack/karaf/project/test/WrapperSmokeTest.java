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

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Smoke run of the generated {@code mvnw} and {@code pnpmw} of the JSL template (change project-local-toolchain, master
 * D1/D5/D13; test-plan TP-5, TP-46) in the isolated environment of {@link SmokeEnv}.
 */
class WrapperSmokeTest {

    static List<String> provisioningCalls(SmokeEnv env) throws Exception {
        return env.log("maven.log").stream().filter(l -> l.contains("install-node-and-pnpm")).collect(Collectors.toList());
    }

    // TP-5: the wrapper works without any global Maven; the distribution comes from MVNW_REPOURL
    @Test
    void mvnwWorksWithoutGlobalMaven() throws Exception {
        SmokeEnv env = SmokeEnv.create("mvnw");
        SmokeEnv.Result result = env.run(env.project, "./mvnw", "-v");
        assertEquals(0, result.exit(), SmokeEnv.describe(result));
        assertTrue(result.out().contains("Apache Maven " + SmokeEnv.MAVEN_VERSION), SmokeEnv.describe(result));
        Path dists = env.mavenUserHome.resolve("wrapper/dists/apache-maven-" + SmokeEnv.MAVEN_VERSION);
        try (Stream<Path> list = Files.list(dists)) {
            Path distribution = list.findFirst().orElseThrow();
            String url = Files.readString(distribution.resolve("mvnw.url")).trim();
            assertTrue(url.startsWith("file://" + SmokeEnv.localRepository()), "distribution from MVNW_REPOURL: " + url);
        }
    }

    // TP-46 (decoys): the pinned node and pnpm are used despite decoys first on PATH
    @Test
    void pnpmwUsesPinnedVersionsDespiteDecoys() throws Exception {
        SmokeEnv env = SmokeEnv.create("pinned").withProvisionedNodejs();
        Path fixture = env.fixtureModule(null);

        SmokeEnv.Result pnpm = env.run(env.project, "./pnpmw", "-v");
        assertEquals(0, pnpm.exit(), SmokeEnv.describe(pnpm));
        assertEquals(SmokeEnv.PNPM_VERSION, pnpm.out().trim(), SmokeEnv.describe(pnpm));

        SmokeEnv.Result node = env.run(env.project, "./pnpmw", "-C", "fixture", "exec", "node", "-v");
        assertEquals(0, node.exit(), SmokeEnv.describe(node));
        assertEquals("v" + SmokeEnv.NODE_VERSION, node.out().trim(), SmokeEnv.describe(node));
        assertEquals(List.of(), env.log("decoy.log"), "decoy node/pnpm never called");
        assertTrue(Files.isDirectory(fixture));
    }

    // TP-46 (exit code): arguments and exit code pass through, the script runs in the given directory
    @Test
    void exitCodePassesThrough() throws Exception {
        SmokeEnv env = SmokeEnv.create("exit3").withProvisionedNodejs();
        env.fixtureModule(null);
        SmokeEnv.Result result = env.run(env.project, "./pnpmw", "-C", "fixture", "run", "fail3");
        assertEquals(3, result.exit(), SmokeEnv.describe(result));
        SmokeEnv.Result hello = env.run(env.project, "./pnpmw", "-C", "fixture", "run", "hello");
        assertEquals(0, hello.exit(), SmokeEnv.describe(hello));
        assertTrue(hello.out().contains("hello"), SmokeEnv.describe(hello));
        assertEquals(List.of(), env.log("decoy.log"));
    }

    // TP-46 (packageManager): a stale packageManager never makes pnpm download another version
    @Test
    void stalePackageManagerIsIgnored() throws Exception {
        SmokeEnv env = SmokeEnv.create("pkgmgr").withProvisionedNodejs();
        Path fixture = env.fixtureModule("pnpm@9.0.0");

        SmokeEnv.Result dashC = env.run(env.project, "./pnpmw", "-C", "fixture", "-v");
        assertEquals(0, dashC.exit(), SmokeEnv.describe(dashC));
        assertEquals(SmokeEnv.PNPM_VERSION, dashC.out().trim(), SmokeEnv.describe(dashC));

        SmokeEnv.Result cd = env.run(fixture, env.project.resolve("pnpmw").toString(), "-v");
        assertEquals(0, cd.exit(), SmokeEnv.describe(cd));
        assertEquals(SmokeEnv.PNPM_VERSION, cd.out().trim(), SmokeEnv.describe(cd));
        assertEquals(List.of(), env.log("decoy.log"));
    }

    // TP-46 (first use): first use provisions through mvnw, stdout carries only the version
    @Test
    void firstUseProvisionsThroughMaven() throws Exception {
        SmokeEnv env = SmokeEnv.create("first-use").recordMaven(true);
        assertFalse(Files.exists(env.project.resolve(".nodejs")));
        SmokeEnv.Result result = env.run(env.project, "./pnpmw", "-v");
        assertEquals(0, result.exit(), SmokeEnv.describe(result));
        assertEquals(SmokeEnv.PNPM_VERSION + "\n", result.out(), "stdout is exactly the version: " + SmokeEnv.describe(result));
        assertEquals(1, provisioningCalls(env).size(), env.log("maven.log").toString());
        assertTrue(Files.isExecutable(env.project.resolve(".nodejs/node/node")));
        assertEquals(List.of(), env.log("decoy.log"));
    }

    // TP-46 (reuse): a matching toolchain is reused without any Maven call
    @Test
    void matchingToolchainIsReused() throws Exception {
        SmokeEnv env = SmokeEnv.create("reuse").withProvisionedNodejs().recordMaven(true);
        for (int i = 0; i < 2; i++) {
            SmokeEnv.Result result = env.run(env.project, "./pnpmw", "-v");
            assertEquals(0, result.exit(), SmokeEnv.describe(result));
            assertEquals(SmokeEnv.PNPM_VERSION, result.out().trim());
        }
        assertEquals(List.of(), env.log("maven.log"), "no Maven call");
    }

    // TP-46 (stale toolchain): a stale node is reinstalled before pnpm runs
    @Test
    void staleToolchainIsReinstalled() throws Exception {
        SmokeEnv env = SmokeEnv.create("stale").withProvisionedNodejs().recordMaven(true);
        Path node = env.project.resolve(".nodejs/node/node");
        Files.delete(node);
        SmokeEnv.script(node, "case \"$1\" in --version|-v) echo v20.0.0 ;; *) echo stale node >&2; exit 1 ;; esac\n");

        SmokeEnv.Result result = env.run(env.project, "./pnpmw", "-v");
        assertEquals(0, result.exit(), SmokeEnv.describe(result));
        assertEquals(SmokeEnv.PNPM_VERSION, result.out().trim(), SmokeEnv.describe(result));
        assertEquals(1, provisioningCalls(env).size(), env.log("maven.log").toString());
        SmokeEnv.Result version = env.run(env.project, node.toString(), "--version");
        assertEquals("v" + SmokeEnv.NODE_VERSION, version.out().trim());

        // a stale pnpm is replaced as well
        Path pnpmPackage = env.project.resolve(".nodejs/node/node_modules/pnpm/package.json");
        Files.writeString(pnpmPackage, Files.readString(pnpmPackage).replace("\"version\": \"" + SmokeEnv.PNPM_VERSION + "\"",
                "\"version\": \"9.0.0\""));
        SmokeEnv.Result again = env.run(env.project, "./pnpmw", "-v");
        assertEquals(0, again.exit(), SmokeEnv.describe(again));
        assertEquals(SmokeEnv.PNPM_VERSION, again.out().trim(), SmokeEnv.describe(again));
        assertEquals(2, provisioningCalls(env).size(), env.log("maven.log").toString());
    }

    // TP-46 (failures): provisioning failures surface Maven's error / a JDK message, and never fall back to a global pnpm
    @Test
    void provisioningFailures() throws Exception {
        SmokeEnv env = SmokeEnv.create("fail-repo");
        SmokeEnv.Result unreachable = env.run(env.project, SmokeEnv.vars("MVNW_REPOURL", "file:///nonexistent/repo"),
                "./pnpmw", "-v");
        assertNotEquals(0, unreachable.exit(), SmokeEnv.describe(unreachable));
        assertEquals("", unreachable.out(), "nothing on stdout: " + SmokeEnv.describe(unreachable));
        assertTrue(unreachable.err().contains("Failed to fetch"), SmokeEnv.describe(unreachable));
        assertEquals(List.of(), env.log("decoy.log"));

        SmokeEnv noJdk = SmokeEnv.create("fail-jdk");
        SmokeEnv.Result result = noJdk.run(noJdk.project, SmokeEnv.vars("JAVA_HOME", null), "./pnpmw", "-v");
        assertNotEquals(0, result.exit(), SmokeEnv.describe(result));
        assertTrue(result.err().contains("JDK") && result.err().contains("sdk env"), SmokeEnv.describe(result));
        assertEquals(List.of(), noJdk.log("decoy.log"));
    }

    // TP-46 (MAVEN_ARGS): MAVEN_ARGS (settings, offline) reach the provisioning call
    @Test
    void mavenSettingsPassThrough() throws Exception {
        SmokeEnv env = SmokeEnv.create("settings").withWarmLocalRepository().recordMaven(true);
        // the project has no .nodejs: provisioning must be served from the (warmed) local repository, offline
        // the repository is only known through this settings file: the home of the run is empty. It is a copy of the outer
        // build's settings (same mirrors / repository ids as the warm-up, see SmokeEnv.writeSettingsLikeOuter) with the
        // local repository set: a bare settings file makes offline resolution refuse what the warm-up cached
        Path settings = SmokeEnv.writeSettingsLikeOuter(env.work.resolve("smoke-settings.xml"));
        String args = "-o " + SmokeEnv.settingsArgs(settings);
        SmokeEnv.Result result = env.run(env.project, SmokeEnv.vars("MAVEN_ARGS", args), "./pnpmw", "-v");
        assertEquals(0, result.exit(), SmokeEnv.describe(result));
        assertEquals(SmokeEnv.PNPM_VERSION, result.out().trim(), SmokeEnv.describe(result));
        List<String> calls = provisioningCalls(env);
        assertEquals(1, calls.size(), env.log("maven.log").toString());
        assertTrue(calls.get(0).contains("MAVEN_ARGS=" + args), calls.get(0));
        assertTrue(Files.isExecutable(env.project.resolve(".nodejs/node/node")));
    }
}
