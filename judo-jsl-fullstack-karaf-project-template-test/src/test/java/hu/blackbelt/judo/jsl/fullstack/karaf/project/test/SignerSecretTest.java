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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JNG-6595: a generated project has no fixed identifier signer secret. Runs {@code load_signer_secret} of the generated
 * {@code judo.sh} with {@code bash} in a temporary directory.
 */
class SignerSecretTest {

    static final String VARIABLE = "JUDO_PLATFORM_IDENTIFIER_SIGNER_SECRET";
    static final Pattern FIXED_VALUE = Pattern.compile(VARIABLE + "\\s*[=:]\\s*[\"']?[A-Za-z0-9+/]{20,}");

    @TempDir
    Path project;
    String function;

    @BeforeEach
    void readFunction() {
        String judoSh = GeneratedTrees.read(GeneratedTrees.root().resolve("judo.sh"));
        function = String.join("\n", JudoShContractTest.function(judoSh, "load_signer_secret"));
    }

    @Test
    @DisabledOnOs(OS.WINDOWS)
    void firstStartCreatesARandomSecretAndLaterStartsKeepIt() throws Exception {
        String first = secret(project, null);
        assertEquals(128, java.util.Base64.getDecoder().decode(first).length);
        assertEquals(first, secret(project, null));
        assertEquals("rw-------", PosixFilePermissions.toString(Files.getPosixFilePermissions(secretFile(project))));

        Path other = Files.createDirectory(project.resolve("other project"));
        assertNotEquals(first, secret(other, null));
    }

    @Test
    @DisabledOnOs(OS.WINDOWS)
    void valueOfJudoKarafEnvIsKept() throws Exception {
        Files.writeString(project.resolve("judo-karaf.env"), VARIABLE + "=ofTheProject==\n");
        assertEquals("ofTheProject==", secret(project, null));
        assertEquals("ofTheProject==", secret(project, "ofTheEnvironment=="), "like every other setting of judo-karaf.env");
        assertFalse(Files.exists(secretFile(project)));
    }

    @Test
    @DisabledOnOs(OS.WINDOWS)
    void valueOfTheEnvironmentIsKept() throws Exception {
        Files.writeString(project.resolve("judo-karaf.env"), "JUDO_PLATFORM_FILESTORE=rdbms\n");
        assertEquals("ofTheEnvironment==", secret(project, "ofTheEnvironment=="));
        assertFalse(Files.exists(secretFile(project)));
    }

    @Test
    @DisabledOnOs(OS.WINDOWS)
    void fileWithoutSecretStopsTheStart() throws Exception {
        Files.writeString(secretFile(project), "# empty\n");
        Process process = start(project, null);
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(1, process.waitFor());
        assertFalse(output.contains("secret=["), output);
    }

    @Test
    @DisabledOnOs(OS.WINDOWS)
    void emptySecretFileIsReplacedByAPrivateOne() throws Exception {
        Files.createFile(secretFile(project));
        Files.setPosixFilePermissions(secretFile(project), PosixFilePermissions.fromString("rw-r--r--"));
        secret(project, null);
        assertEquals("rw-------", PosixFilePermissions.toString(Files.getPosixFilePermissions(secretFile(project))));
    }

    @Test
    void secretIsLoadedBeforeTheStart() {
        String judoSh = GeneratedTrees.read(GeneratedTrees.root().resolve("judo.sh"));
        assertOrder(String.join("\n", JudoShContractTest.function(judoSh, "start_karaf")), "source ${MODEL_DIR}/judo-karaf.env", "load_signer_secret", "tar xzf");
        assertOrder(String.join("\n", JudoShContractTest.function(judoSh, "start_compose")), "load_signer_secret", "docker compose -f");
    }

    private static void assertOrder(String function, String... parts) {
        int position = -1;
        for (String part : parts) {
            int next = function.indexOf(part, position + 1);
            assertTrue(next > position, part + " in this order in\n" + function);
            position = next;
        }
    }

    @Test
    void secretFileIsIgnoredByGit() {
        assertTrue(GeneratedTrees.raw(GeneratedTrees.root().resolve(".gitignore")).lines().anyMatch(".judo-signer.env"::equals));
    }

    @Test
    void noGeneratedFileHasAFixedSecret() throws IOException {
        List<Path> files = new ArrayList<>();
        files.add(GeneratedTrees.root().resolve("judo-karaf.env"));
        try (Stream<Path> docker = Files.walk(GeneratedTrees.root().resolve("application/docker"))) {
            docker.filter(Files::isRegularFile).filter(f -> f.toString().endsWith(".yml")).forEach(files::add);
        }
        assertTrue(files.size() > 1, files.toString());
        int required = 0;
        for (Path file : files) {
            String content = Files.readString(file);
            assertFalse(FIXED_VALUE.matcher(content).find(), file.toString());
            required += content.contains(VARIABLE + "=${" + VARIABLE + ":?") ? 1 : 0;
        }
        assertTrue(required > 0, "a compose file that requires the secret");
    }

    private static Path secretFile(Path dir) {
        return dir.resolve(".judo-signer.env");
    }

    /** The secret that a child process of {@code judo.sh} gets. */
    private String secret(Path dir, String fromEnvironment) throws Exception {
        Process process = start(dir, fromEnvironment);
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(0, process.waitFor(), output);
        return output.substring(output.indexOf("secret=[") + "secret=[".length(), output.lastIndexOf(']'));
    }

    private Process start(Path dir, String fromEnvironment) throws IOException {
        ProcessBuilder builder = new ProcessBuilder("bash", "-c",
                function + "\nload_signer_secret\nbash -c 'echo \"secret=[$" + VARIABLE + "]\"'").redirectErrorStream(true);
        builder.environment().put("MODEL_DIR", dir.toString());
        builder.environment().remove(VARIABLE);
        if (fromEnvironment != null) {
            builder.environment().put(VARIABLE, fromEnvironment);
        }
        return builder.start();
    }
}
