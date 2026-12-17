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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Task 3.0.1: the smoke environment itself (an "empty check list"): no global Maven, failing decoys, recording
 * stubs, isolated user home and the locally served Maven distribution. Fails the build when the harness is broken,
 * before any scenario relies on it.
 */
class SmokeHarnessTest {

    @Test
    void environmentIsIsolated() throws Exception {
        SmokeEnv env = SmokeEnv.create("harness");

        SmokeEnv.Result which = env.run(env.project, "sh", "-c", "command -v mvn || echo none");
        assertEquals("none", which.out().trim(), "no global mvn: " + SmokeEnv.describe(which));

        SmokeEnv.Result node = env.run(env.project, "sh", "-c", "node -v; echo \"exit=$?\"");
        assertTrue(node.out().contains("exit=99"), "decoy node fails: " + SmokeEnv.describe(node));
        assertEquals(1, env.log("decoy.log").size(), "decoy call recorded");

        env.run(env.project, "sh", "-c", "mvnd --version");
        env.run(env.project, "bash", "-c", "source \"$HOME/.sdkman/bin/sdkman-init.sh\"; cd \"$MAVEN_USER_HOME\"; sdk env");
        assertEquals(1, env.log("mvnd.log").size(), "mvnd stub records");
        assertTrue(env.log("sdk.log").get(0).contains("args=env"), env.log("sdk.log").toString());
        assertTrue(env.log("sdk.log").get(0).contains("cwd=" + env.mavenUserHome.toRealPath()) || env.log("sdk.log").get(0)
                .contains("cwd=" + env.mavenUserHome), "sdk stub records the working directory");

        assertTrue(Files.isRegularFile(env.project.resolve("pom.xml")), "generated root copied");
        assertTrue(Files.isRegularFile(env.project.resolve("judo.sh")), "judo.sh copied");
        assertFalse(Files.exists(env.project.resolve("application")), "application/ is not copied");
        assertTrue(env.mavenUserHome.toFile().list().length == 0, "isolated, empty MAVEN_USER_HOME");
        assertTrue(env.env.get("MAVEN_ARGS").contains("-Dmaven.repo.local=" + SmokeEnv.localRepository()));
    }

    @Test
    void mvndStubCanBeRemovedOrProvidedBySdkEnv() throws Exception {
        SmokeEnv without = SmokeEnv.create("harness-nomvnd").withoutMvnd();
        assertEquals("none", without.run(without.project, "sh", "-c", "command -v mvnd || echo none").out().trim());

        SmokeEnv viaSdk = SmokeEnv.create("harness-sdkmvnd").withMvndFromSdkEnv();
        String probe = "command -v mvnd || echo none; source \"$HOME/.sdkman/bin/sdkman-init.sh\"; sdk env; command -v mvnd";
        SmokeEnv.Result result = viaSdk.run(viaSdk.project, "bash", "-c", probe);
        List<String> lines = SmokeEnv.nonEmptyLines(result.out());
        assertEquals("none", lines.get(0), "no mvnd before sdk env: " + SmokeEnv.describe(result));
        assertEquals(viaSdk.work.resolve("sdk-candidates/mvnd/bin/mvnd").toString(), lines.get(1),
                "sdk env puts the stub's mvnd on PATH: " + SmokeEnv.describe(result));
    }

    @Test
    void mavenDistributionIsServedFromTheLocalRepository() {
        Path zip = SmokeEnv.localRepository().resolve("org/apache/maven/apache-maven/" + SmokeEnv.MAVEN_VERSION
                + "/apache-maven-" + SmokeEnv.MAVEN_VERSION + "-bin.zip");
        assertTrue(Files.isRegularFile(zip), "resolved into the local repository by the test pom: " + zip);
        assertEquals("file://" + SmokeEnv.localRepository(), SmokeEnv.create("harness-repo").env.get("MVNW_REPOURL"));
    }

    @Test
    void environmentVariablesCanBeOverridden() throws Exception {
        SmokeEnv env = SmokeEnv.create("harness-env");
        SmokeEnv.Result result = env.run(env.project, SmokeEnv.vars("JUDO_SDKMAN", "1", "JAVA_HOME", null), "sh", "-c",
                "echo \"$JUDO_SDKMAN|${JAVA_HOME-unset}\"");
        assertEquals("1|unset", result.out().trim());
    }
}
