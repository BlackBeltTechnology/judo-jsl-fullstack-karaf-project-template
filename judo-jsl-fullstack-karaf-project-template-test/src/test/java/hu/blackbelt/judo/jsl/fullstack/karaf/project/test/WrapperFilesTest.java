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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Generated toolchain files of the JSL project root (change project-local-toolchain, master D1/D2/D4/D14/D8; test-plan
 * TP-3, TP-7, TP-12, TP-15, TP-30): the Maven wrapper, committed toolchain files, line endings, the
 * {@code .gitattributes} fragment hook, the template repository's own line-ending rules and {@code .sdkmanrc}.
 */
class WrapperFilesTest {

    static final String CENTRAL = "https://repo.maven.apache.org/maven2";
    static final List<String> TOOLCHAIN_FILES = List.of("mvnw", "mvnw.cmd", ".mvn/wrapper/maven-wrapper.properties",
            "pnpmw", "pnpmw.cmd", ".sdkmanrc", ".gitattributes");

    static String distributionUrl(String repo, String version) {
        return repo + "/org/apache/maven/apache-maven/" + version + "/apache-maven-" + version + "-bin.zip";
    }

    static Path variant(String name) {
        return GeneratedTrees.tree("variants/" + name);
    }

    static String property(Path file, String key) {
        return GeneratedTrees.read(file).lines()
                .filter(l -> l.startsWith(key + "="))
                .map(l -> l.substring(key.length() + 1).trim())
                .findFirst().orElse(null);
    }

    static String md5(Path file) throws Exception {
        StringBuilder hex = new StringBuilder();
        for (byte b : MessageDigest.getInstance("MD5").digest(GeneratedTrees.bytes(file))) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    // TP-3: wrapper files and the default URL (JSL test model, defaults)
    @Test
    void wrapperFilesAndDefaultUrl() throws IOException {
        Path root = GeneratedTrees.root();
        Path mvnw = root.resolve("mvnw");
        assertTrue(Files.isRegularFile(mvnw), "mvnw");
        assertTrue(Files.isRegularFile(root.resolve("mvnw.cmd")), "mvnw.cmd");
        Path properties = root.resolve(".mvn/wrapper/maven-wrapper.properties");
        assertTrue(Files.isRegularFile(properties), "maven-wrapper.properties");
        assertEquals(distributionUrl(CENTRAL, "3.9.10"), property(properties, "distributionUrl"));
        assertEquals("only-script", property(properties, "distributionType"));
        assertFalse(Files.exists(root.resolve(".mvn/wrapper/maven-wrapper.jar")), "no wrapper jar");
        assertEquals(null, property(properties, "wrapperUrl"), "script-only: no wrapperUrl");

        Map<String, String> tracked = GeneratedTrees.trackedFiles(root);
        for (String file : List.of("mvnw", "mvnw.cmd", ".mvn/wrapper/maven-wrapper.properties")) {
            assertTrue(tracked.containsKey(file), file + " is tracked in .generated-files: " + tracked.keySet());
        }
        // last: the POSIX permission check skips the test on Windows (the other assertions have run by then)
        assumeFalse(System.getProperty("os.name", "").toLowerCase().startsWith("windows"), "POSIX permissions: not on Windows");
        assertTrue(Files.getPosixFilePermissions(mvnw).contains(PosixFilePermission.OWNER_EXECUTE), "mvnw is executable");
    }

    // TP-3: mavenVersion / mavenRepoUrl parameters (the TP-2 variant)
    @Test
    void mavenVersionAndMirrorParameters() {
        Path properties = variant("toolchain").resolve(".mvn/wrapper/maven-wrapper.properties");
        assertEquals("https://nexus.example/maven2/org/apache/maven/apache-maven/3.9.11/apache-maven-3.9.11-bin.zip",
                property(properties, "distributionUrl"));
    }

    static String ignoredFiles(Path root) {
        return Poms.text(Poms.parse(root.resolve("pom.xml")),
                "//execution[id='synchronize-root-gitignore']/configuration/ignoredFiles");
    }

    // TP-7: the seven toolchain files are committed, .nodejs stays ignored
    @Test
    void toolchainFilesAreCommitted() {
        Path root = GeneratedTrees.root();
        Set<String> ignored = Stream.of(ignoredFiles(root).split(",")).map(String::trim).collect(Collectors.toSet());
        for (String file : TOOLCHAIN_FILES) {
            assertTrue(ignored.contains(file), file + " in ignoredFiles " + ignored);
        }
        assertTrue(ignored.containsAll(Set.of("pom.xml", "**/pom.xml", "judo.sh", ".mvn/jvm.config")),
                "existing entries stay: " + ignored);

        // the generator block (written by synchronizeGitignore) lists none of the files; .nodejs is ignored
        String content = GeneratedTrees.read(root.resolve(".gitignore"));
        List<String> gitignore = content.lines().map(String::trim).collect(Collectors.toList());
        assertTrue(gitignore.contains(".nodejs"), ".nodejs ignored");
        List<String> block = GeneratedTrees.generatorBlock(content);
        for (String file : TOOLCHAIN_FILES) {
            assertFalse(gitignore.contains(file) || gitignore.contains("/" + file), file + " in .gitignore");
            assertFalse(block.contains(file), file + " in the generator block " + block);
        }
    }

    static List<String> lines(byte[] bytes) {
        return List.of(new String(bytes, StandardCharsets.ISO_8859_1).split("\n", -1));
    }

    // TP-12: line endings and the four attribute rules
    @Test
    void generatedLineEndings() {
        Path root = GeneratedTrees.root();
        for (String cmd : List.of("mvnw.cmd", "pnpmw.cmd")) {
            byte[] bytes = GeneratedTrees.bytes(root.resolve(cmd));
            List<String> lines = lines(bytes);
            assertTrue(lines.size() > 5, cmd);
            for (int i = 0; i < lines.size() - 1; i++) {
                assertTrue(lines.get(i).endsWith("\r"), cmd + " line " + (i + 1) + " is not CRLF: " + lines.get(i));
            }
            assertEquals("", lines.get(lines.size() - 1), cmd + " ends with a line break");
        }
        for (String script : List.of("mvnw", "pnpmw", "judo.sh")) {
            assertFalse(GeneratedTrees.raw(root.resolve(script)).contains("\r"), script + " contains \\r");
        }
        List<String> rules = GeneratedTrees.read(root.resolve(".gitattributes")).lines().map(String::trim)
                .collect(Collectors.toList());
        for (String rule : List.of("*.cmd text eol=crlf", "mvnw text eol=lf", "pnpmw text eol=lf", "*.sh text eol=lf")) {
            assertTrue(rules.contains(rule), rule + " in " + rules);
        }
    }

    // the .gitattributes extra fragment hook is rendered (project rules go into generator-overrides, no tracked-file edit)
    @Test
    void gitattributesFragmentHook() throws Exception {
        String content = GeneratedTrees.read(GeneratedTrees.root().resolve(".gitattributes"));
        assertTrue(content.lines().anyMatch(l -> l.contains("gitattributes.extra-rules.fragment.hbs")
                && l.contains("generator-overrides")), "hook comment rendered:\n" + content);
        assertFalse(content.contains("lfs"), "no project rule in the default tree");
        assertEquals(md5(GeneratedTrees.root().resolve(".gitattributes")),
                GeneratedTrees.trackedFiles(GeneratedTrees.root()).get(".gitattributes"));
    }

    // TP-15: the template repository keeps the template bytes (CRLF .cmd.hbs, LF scripts)
    @Test
    void templateRepositoryLineEndings() throws Exception {
        Path repo = GeneratedTrees.basedir().getParent();
        assumeTrue(Files.isDirectory(repo.resolve(".git")) || Files.isRegularFile(repo.resolve(".git")),
                "not a git work tree: " + repo);
        Process process = new ProcessBuilder("git", "ls-files", "--eol").directory(repo.toFile())
                .redirectErrorStream(true).start();
        String listing = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(0, process.waitFor(), listing);

        List<String> problems = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String line : listing.split("\\R")) {
            int tab = line.indexOf('\t');
            if (tab < 0) {
                continue;
            }
            String path = line.substring(tab + 1);
            String name = path.substring(path.lastIndexOf('/') + 1);
            String index = line.substring(0, tab).trim().split("\\s+")[0];
            boolean cmdTemplate = name.endsWith(".cmd.hbs");
            boolean scriptTemplate = name.equals("judo.sh.hbs") || name.equals("pnpmw.hbs") || name.equals("mvnw.hbs")
                    || name.endsWith(".sh.hbs");
            if (cmdTemplate) {
                seen.add(name);
                if (!index.equals("i/crlf")) {
                    problems.add(path + " is " + index + ", expected i/crlf");
                }
            } else if (scriptTemplate) {
                seen.add(name);
                if (!index.equals("i/lf")) {
                    problems.add(path + " is " + index + ", expected i/lf");
                }
            }
        }
        assertTrue(seen.containsAll(Set.of("mvnw.cmd.hbs", "pnpmw.cmd.hbs", "mvnw.hbs", "pnpmw.hbs", "judo.sh.hbs")),
                "template sources tracked in git: " + seen);
        assertTrue(problems.isEmpty(), String.join("\n", problems));

        List<String> rules = Files.readAllLines(repo.resolve(".gitattributes")).stream().map(String::trim)
                .collect(Collectors.toList());
        for (String rule : List.of("*.cmd text eol=crlf", "*.cmd.hbs -text", "mvnw.hbs text eol=lf",
                "pnpmw.hbs text eol=lf", "judo.sh.hbs text eol=lf", "*.sh.hbs text eol=lf", "*.sh text eol=lf")) {
            assertTrue(rules.contains(rule), rule + " in repo .gitattributes " + rules);
        }
    }

    static List<Path> sdkmanrcFiles(Path tree) {
        return GeneratedTrees.files(tree).entrySet().stream()
                .filter(e -> e.getKey().endsWith("sdkmanrc"))
                .map(Map.Entry::getValue).collect(Collectors.toList());
    }

    // TP-30: .sdkmanrc content: java + mvnd from parameters, never maven; the unregistered application sdkmanrc is gone
    @Test
    void sdkmanrcContent() {
        Path rootRc = GeneratedTrees.root().resolve(".sdkmanrc");
        assertEquals(List.of(rootRc), sdkmanrcFiles(GeneratedTrees.root()), "exactly the root .sdkmanrc");
        assertEquals("21.0.7-zulu", property(rootRc, "java"));
        assertEquals("1.0.2", property(rootRc, "mvnd"));
        assertFalse(GeneratedTrees.read(rootRc).lines().anyMatch(l -> l.startsWith("maven")),
                "pins no maven:\n" + GeneratedTrees.read(rootRc));

        Path variantRc = variant("toolchain").resolve(".sdkmanrc");
        assertEquals(List.of(variantRc), sdkmanrcFiles(variant("toolchain")), "no application sdkmanrc");
        assertEquals("21.0.8-tem", property(variantRc, "java"));
        assertEquals("1.0.3", property(variantRc, "mvnd"));
        assertFalse(GeneratedTrees.read(variantRc).lines().anyMatch(l -> l.startsWith("maven")));
    }
}
