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
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Access to the trees the template-test generates in generate-sources (see pom.xml executions):
 * {@code target/test-classes/jsl/<tree>}.
 */
final class GeneratedTrees {

    /** Version stamps such as {@code 20261204_063140_33721664_feature_JNG_6460_X}; normalised to {@code V}. */
    static final Pattern VERSION_STAMP = Pattern.compile("[0-9]{8}_[0-9]{6}_[0-9a-f]{8}_[A-Za-z0-9_]+");

    private GeneratedTrees() {
    }

    static Path basedir() {
        return Paths.get(System.getProperty("basedir", ".")).toAbsolutePath().normalize();
    }

    static Path tree(String name) {
        Path tree = basedir().resolve("target/test-classes/jsl").resolve(name);
        assertTrue(Files.isDirectory(tree), "generated tree missing: " + tree);
        return tree;
    }

    static Path root() {
        return tree("root");
    }

    static Path application() {
        return root().resolve("application");
    }

    static String read(Path file) {
        assertTrue(Files.isRegularFile(file), "file missing: " + file);
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Bytes decoded 1:1 (ISO-8859-1) so binary files survive; version stamps replaced by {@code V}. */
    static String normalised(Path file) {
        return normalised(raw(file));
    }

    /** Version stamps replaced by {@code V}. */
    static String normalised(String content) {
        return VERSION_STAMP.matcher(content).replaceAll("V");
    }

    /** The file's bytes. */
    static byte[] bytes(Path file) {
        assertTrue(Files.isRegularFile(file), "file missing: " + file);
        try {
            return Files.readAllBytes(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Relative paths tracked in the tree's own {@code .generated-files} (generator checksum file), path -> md5. */
    static Map<String, String> trackedFiles(Path tree) {
        Map<String, String> result = new TreeMap<>();
        for (String line : read(tree.resolve(".generated-files")).split("\\R")) {
            int comma = line.lastIndexOf(',');
            if (comma > 0) {
                result.put(line.substring(0, comma), line.substring(comma + 1).trim());
            }
        }
        return result;
    }

    /** The entries between {@code # JUDO GENERATOR BLOCK START} and {@code # JUDO GENERATOR BLOCK END} (empty without block). */
    static List<String> generatorBlock(String gitignore) {
        List<String> block = new java.util.ArrayList<>();
        boolean inside = false;
        for (String line : gitignore.split("\\R")) {
            if (line.trim().equals("# JUDO GENERATOR BLOCK START")) {
                inside = true;
            } else if (line.trim().equals("# JUDO GENERATOR BLOCK END")) {
                inside = false;
            } else if (inside && !line.isBlank()) {
                block.add(line.trim());
            }
        }
        return block;
    }

    /** Bytes decoded 1:1 (ISO-8859-1). */
    static String raw(Path file) {
        try {
            return new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Relative path -> file, without the derived {@code .generated-files*} checksum files. */
    static Map<String, Path> files(Path tree) {
        try (Stream<Path> walk = Files.walk(tree)) {
            return walk.filter(Files::isRegularFile)
                    .filter(p -> !p.getFileName().toString().startsWith(".generated-files"))
                    .collect(Collectors.toMap(p -> tree.relativize(p).toString().replace('\\', '/'), p -> p,
                            (a, b) -> a, TreeMap::new));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Actor directory names (frontend-react/<actorPath>), from the generated application tree; empty when the tree
     * has no {@code frontend-react} directory (no frontend actor, JNG-6466).
     */
    static List<String> frontendActors(Path application) {
        Path frontend = application.resolve("frontend-react");
        if (!Files.isDirectory(frontend)) {
            return List.of();
        }
        try (Stream<Path> list = Files.list(frontend)) {
            return list.filter(Files::isDirectory)
                    .map(p -> p.getFileName().toString())
                    .filter(n -> !n.equals("model") && !n.equals("generator-overrides"))
                    .sorted()
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
