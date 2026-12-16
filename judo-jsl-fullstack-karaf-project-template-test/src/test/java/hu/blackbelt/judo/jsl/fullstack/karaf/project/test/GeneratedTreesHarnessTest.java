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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Task 4.0.1: the JUnit harness over the generated JSL test-model trees (an "empty check list"): the default tree and
 * the toolchain variant (TP-2 parameters) exist, root and application generation both ran, and the project version the
 * surefire execution hands in is the module's.
 */
class GeneratedTreesHarnessTest {

    @Test
    void defaultTreeIsGenerated() {
        Path root = GeneratedTrees.root();
        for (String file : new String[]{"pom.xml", "judo.sh", ".gitignore", "README.adoc", "judo-version.properties",
                "src/main/model/Test.jsl", ".generated-files"}) {
            assertTrue(Files.isRegularFile(root.resolve(file)), file + " in " + root);
        }
        assertTrue(Files.isRegularFile(GeneratedTrees.application().resolve("pom.xml")), "application generated");
        assertTrue(GeneratedTrees.trackedFiles(root).containsKey("judo.sh"), "judo.sh tracked in .generated-files");
    }

    @Test
    void toolchainVariantTreeIsGenerated() {
        Path variant = GeneratedTrees.tree("variants/toolchain");
        assertTrue(Files.isRegularFile(variant.resolve("pom.xml")), "variant root generated");
        assertTrue(Files.isRegularFile(variant.resolve("application/pom.xml")), "variant application generated");
        assertTrue(Files.isRegularFile(variant.resolve("judo.sh")), "variant judo.sh");
    }

    @Test
    void projectVersionIsHandedIn() {
        assertEquals(System.getProperty("templateTestProjectVersion"), SmokeEnv.projectVersion());
    }
}
