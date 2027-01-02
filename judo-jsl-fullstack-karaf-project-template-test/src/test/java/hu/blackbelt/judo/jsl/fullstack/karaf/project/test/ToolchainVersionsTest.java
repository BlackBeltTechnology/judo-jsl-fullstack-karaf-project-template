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
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * One source for the node/pnpm/frontend-maven-plugin versions of the JSL template (change project-local-toolchain,
 * master D6/D8; test-plan TP-36): every pin of a generated project comes from the {@code nodeVersion}/{@code pnpmVersion}
 * parameters, with one default; the e2e module keeps its own install directory {@code .nodejs/e2e} (JNG-6459).
 */
class ToolchainVersionsTest {

    static final String NODE_DEFAULT = SmokeEnv.NODE_VERSION;
    static final String PNPM_DEFAULT = SmokeEnv.PNPM_VERSION;
    static final String PLUGIN_DEFAULT = "1.12.1";
    /** The parameter values of the {@code toolchain} variant (not the defaults, so a literal cannot pass). */
    static final String NODE_VARIANT = "22.14.0";
    static final String PNPM_VARIANT = "9.15.9";

    static String pomProperty(Path pom, String name) {
        return Poms.text(Poms.parse(pom), "/project/properties/" + name);
    }

    /** {@code PNPMW_<name>=<value>} of pnpmw / pnpmw.cmd. */
    static String pnpmwValue(Path script, String name) {
        Matcher m = Pattern.compile("PNPMW_" + name + "=[\"']?([^\"'\\s]+)").matcher(GeneratedTrees.read(script));
        assertTrue(m.find(), "PNPMW_" + name + " in " + script);
        return m.group(1);
    }

    /** All pins of a generated project (root = the root of the tree). */
    static Map<String, String> pins(Path root, String key) {
        Path app = root.resolve("application");
        Map<String, String> result = new LinkedHashMap<>();
        String property = key.equals("NODE") ? "node-version" : key.equals("PNPM") ? "pnpm-version"
                : "frontend-maven-plugin-version";
        result.put("frontend-react/pom.xml", pomProperty(app.resolve("frontend-react/pom.xml"), property));
        result.put("e2e/pom.xml", pomProperty(app.resolve("e2e/pom.xml"), property));
        String pnpmwKey = key.equals("PLUGIN") ? "FRONTEND_PLUGIN_VERSION" : key + "_VERSION";
        result.put("pnpmw", pnpmwValue(root.resolve("pnpmw"), pnpmwKey));
        result.put("pnpmw.cmd", pnpmwValue(root.resolve("pnpmw.cmd"), pnpmwKey));
        return result;
    }

    static void assertAll(String what, String expected, Map<String, String> pins) {
        pins.forEach((file, value) -> assertEquals(expected, value, what + " in " + file));
    }

    // TP-36: parameter values reach every pin
    @Test
    void parametersReachEveryPin() {
        Path root = GeneratedTrees.tree("variants/toolchain");
        assertAll("node", NODE_VARIANT, pins(root, "NODE"));
        assertAll("pnpm", PNPM_VARIANT, pins(root, "PNPM"));
        assertAll("frontend-maven-plugin", PLUGIN_DEFAULT, pins(root, "PLUGIN"));
        assertE2eGeneratorParameters(root.resolve("application"));
    }

    // TP-36: defaults are identical across all generated files (one default per template)
    @Test
    void defaultsAreIdenticalEverywhere() {
        Path root = GeneratedTrees.root();
        assertAll("node", NODE_DEFAULT, pins(root, "NODE"));
        assertAll("pnpm", PNPM_DEFAULT, pins(root, "PNPM"));
        assertAll("frontend-maven-plugin", PLUGIN_DEFAULT, pins(root, "PLUGIN"));
        assertE2eGeneratorParameters(root.resolve("application"));
    }

    // TP-36: the JSL e2e module keeps its own install directory (JNG-6459: no race under -T / mvnd), the others use .nodejs
    @Test
    void installDirectoriesStayIsolated() {
        for (String tree : List.of("root", "variants/toolchain")) {
            Path app = GeneratedTrees.tree(tree).resolve("application");
            assertEquals("${maven.multiModuleProjectDirectory}/.nodejs/e2e",
                    pomProperty(app.resolve("e2e/pom.xml"), "node-install-dir"), tree);
            assertEquals("${maven.multiModuleProjectDirectory}/.nodejs",
                    pomProperty(app.resolve("frontend-react/pom.xml"), "node-install-dir"), tree);
        }
        // pnpmw provisions the shared root directory, not the isolated e2e one
        String pnpmw = GeneratedTrees.read(GeneratedTrees.root().resolve("pnpmw"));
        assertTrue(pnpmw.contains("NODEJS_DIR=\"$PROJECT_ROOT/.nodejs\""), "pnpmw uses the root .nodejs");
        assertFalse(pnpmw.contains(".nodejs/e2e"), "pnpmw leaves .nodejs/e2e to the e2e module");
    }

    // JNG-6592: the base images of all Docker images have the Java version of .sdkmanrc
    @Test
    void dockerImagesFollowSdkmanJava() {
        assertJavaImages("root", "21");
        assertJavaImages("variants/toolchain", "25");
    }

    private static void assertJavaImages(String tree, String major) {
        Path root = GeneratedTrees.tree(tree);
        assertTrue(GeneratedTrees.read(root.resolve(".sdkmanrc")).startsWith("java=" + major + "."), tree + "/.sdkmanrc");
        String image = "azul/zulu-openjdk-debian:" + major + "-latest";
        Path app = root.resolve("application");
        assertEquals(List.of(image, image, image), Poms.texts(Poms.parse(app.resolve("docker/pom.xml")), "//from/image"), tree);
        assertEquals(List.of(image), Poms.texts(Poms.parse(app.resolve("schema/pom.xml")), "//from/image"), tree);
    }

    /** One plugin version literal across all generated poms of the tree (no module keeps its own). */
    @Test
    void oneFrontendPluginVersion() {
        TreeSet<String> versions = new TreeSet<>();
        GeneratedTrees.files(GeneratedTrees.application()).forEach((name, file) -> {
            if (name.endsWith("pom.xml") && !name.startsWith("web-root/src")) {
                Matcher m = Pattern.compile("<frontend-maven-plugin-version>([^<\\s]+)<").matcher(GeneratedTrees.read(file));
                while (m.find()) {
                    versions.add(m.group(1));
                }
            }
        });
        assertEquals(new TreeSet<>(List.of(PLUGIN_DEFAULT)), versions);
    }

    /** The ui-e2e generator of every e2e actor gets nodeVersion / pnpmVersion from the module's properties. */
    static void assertE2eGeneratorParameters(Path application) {
        List<String> actors = GeneratedTrees.frontendActors(application);
        assertFalse(actors.isEmpty(), "frontend actors in the test model");
        for (String actor : actors) {
            Document pom = Poms.parse(application.resolve("e2e/" + actor + "/pom.xml"));
            Node execution = Poms.nodes(pom, "//execution[id='execute-ui-e2e-template-generation']").get(0);
            assertEquals("${node-version}", Poms.text(execution, "configuration/templateParameters/nodeVersion"), actor);
            assertEquals("${pnpm-version}", Poms.text(execution, "configuration/templateParameters/pnpmVersion"), actor);
        }
    }
}
