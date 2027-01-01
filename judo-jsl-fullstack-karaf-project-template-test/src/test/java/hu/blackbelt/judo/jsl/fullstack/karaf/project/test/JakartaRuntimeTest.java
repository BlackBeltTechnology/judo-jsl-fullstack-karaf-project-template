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

import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Generated projects target Karaf 4.5 and the Jakarta packages (change karaf45-jakarta-runtime). */
class JakartaRuntimeTest {

    static final String SPRING_LEGACY =
            "mvn:hu.blackbelt.judo.platform/judo-platform-karaf-features/${judo-platform-version}/xml/features-spring-legacy";

    static Document pom(String module) {
        return Poms.parse(GeneratedTrees.application().resolve(module).resolve("pom.xml"));
    }

    @Test
    void karafVersion() {
        assertEquals("4.5.1", Poms.text(pom(""), "/project/properties/karaf-version"));
    }

    @Test
    void noOldPackagesOrCoordinates() {
        Pattern old = Pattern.compile("javax\\.(ws\\.rs|servlet|xml\\.bind)(?![\\w-])");
        GeneratedTrees.files(GeneratedTrees.application()).forEach((name, file) -> {
            if (name.endsWith("pom.xml") || name.endsWith("feature.xml") || name.endsWith(".java")) {
                assertFalse(old.matcher(GeneratedTrees.read(file)).find(), "javax package in " + name);
            }
        });
    }

    @Test
    void restModuleUsesJakarta() {
        Document rest = pom("rest");
        assertEquals("4.0.0", Poms.text(rest, "//dependency[groupId='jakarta.ws.rs'][artifactId='jakarta.ws.rs-api']/version"));
        List<String> swagger = Poms.texts(rest, "//*[groupId='io.swagger.core.v3']/artifactId");
        assertTrue(swagger.contains("swagger-jaxrs2-jakarta"), swagger.toString());
        swagger.forEach(artifact -> assertTrue(artifact.endsWith("-jakarta"), artifact));
    }

    /** The generated REST bundle imports io.swagger.v3.oas.annotations and does not resolve without it. */
    @Test
    void swaggerAnnotationsAreInstalled() {
        Document features = Poms.parse(GeneratedTrees.application().resolve("karaf-features/src/main/feature/feature.xml"));
        assertTrue(Poms.texts(features, "//bundle").contains("mvn:io.swagger.core.v3/swagger-annotations/2.2.8"));
    }

    /** Karaf 4.5 has no spring-legacy features, the platform publishes them. */
    @Test
    void springFeaturesComeFromThePlatform() {
        Document offline = pom("karaf-offline");
        assertEquals(List.of(), Poms.nodes(offline, "//dependency[artifactId='spring-legacy']"));
        assertEquals(List.of(SPRING_LEGACY), Poms.texts(offline, "//bootRepositories/repository"));
        assertTrue(Poms.texts(pom("karaf-features"), "//descriptors/descriptor").contains(SPRING_LEGACY));
    }

    /** jre.properties of Karaf 4.5 lists javax.xml.bind, but the system bundle does not contain it. */
    @Test
    void offlineDistributionDoesNotOfferOldJaxb() {
        String replacer = "//plugin[artifactId='replacer']//configuration";
        Document offline = pom("karaf-offline");
        assertEquals("${project.build.directory}/assembly/etc/jre.properties", Poms.text(offline, replacer + "//include"));
        String token = Poms.text(offline, replacer + "//token");
        assertEquals("jre-21 = \\\n java.lang, \\\n javax.xml.crypto\n",
                ("jre-21 = \\\n java.lang, \\\n javax.xml.bind, \\\n javax.xml.bind.annotation;version=\"2.3\", \\\n"
                        + " javax.xml.crypto\n").replaceAll(token, ""));
    }
}
