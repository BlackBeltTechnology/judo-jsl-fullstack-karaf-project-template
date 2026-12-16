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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Static contract of the generated JSL {@code judo.sh}, usage text, READMEs and helper script
 * (change project-local-toolchain, master D3/D11; test-plan TP-20, TP-66): wrapper-only commands, {@code mvnd}
 * only as the {@code JUDO_MVN} opt-in, parsing and validation before sdkman. Runtime behaviour is checked by the
 * smoke run ({@code JudoShSmokeTest}).
 */
class JudoShContractTest {

    /** A bare Maven/pnpm/npm/npx command: at a command position or inside backticks. */
    static final Pattern BARE_COMMAND = Pattern.compile(
            "(^|[`;&|(]|\\$\\(|\\$ |\\bthen |\\bdo )\\s*(mvn|pnpm|npm|npx)(\\s|$|`)");
    static final Pattern MVND = Pattern.compile("(?<![\\w./-])mvnd(?![\\w-])");

    static String judoSh() {
        return GeneratedTrees.read(GeneratedTrees.root().resolve("judo.sh"));
    }

    /** The body of the shell function {@code name}: from its header line to the closing {@code }} in column 0. */
    static List<String> function(String script, String name) {
        List<String> lines = script.lines().collect(Collectors.toList());
        int start = -1;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).matches("^" + Pattern.quote(name) + " ?\\(\\) ?\\{.*")) {
                start = i;
                break;
            }
        }
        assertTrue(start >= 0, "function " + name + " in judo.sh");
        List<String> body = new ArrayList<>();
        for (int i = start; i < lines.size(); i++) {
            body.add(lines.get(i));
            if (i > start && lines.get(i).equals("}")) {
                return body;
            }
        }
        throw new AssertionError("function " + name + " not closed");
    }

    /** Script lines outside the usage function and comments, with their 1-based numbers. */
    static Map<Integer, String> codeLines(String script) {
        List<String> all = script.lines().collect(Collectors.toList());
        List<String> usage = function(script, "print-help");
        int usageStart = all.indexOf(usage.get(0));
        Map<Integer, String> result = new java.util.LinkedHashMap<>();
        for (int i = 0; i < all.size(); i++) {
            boolean inUsage = i >= usageStart && i < usageStart + usage.size();
            String line = all.get(i);
            if (!inUsage && !line.trim().startsWith("#")) {
                result.put(i + 1, line);
            }
        }
        return result;
    }

    /** First top-level (column 0, no function header) line that is exactly the call {@code name}. */
    static int topLevelCall(String script, String name) {
        List<String> lines = script.lines().collect(Collectors.toList());
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).equals(name) || lines.get(i).startsWith(name + " ") && !lines.get(i).contains("()")) {
                return i;
            }
        }
        throw new AssertionError("no top-level call of " + name);
    }

    // TP-20
    @Test
    void noGlobalMvnAndMvndOnlyInTheOptInBranch() {
        String script = judoSh();
        assertFalse(script.contains("install_maven_wrapper"), "dead install_maven_wrapper removed");

        List<String> bare = new ArrayList<>();
        List<String> stray = new ArrayList<>();
        codeLines(script).forEach((number, line) -> {
            if (BARE_COMMAND.matcher(line).find() && !line.contains("JUDO_MVN")) {
                bare.add(number + ": " + line.trim());
            }
            if (MVND.matcher(line).find() && !line.contains("JUDO_MVN")) {
                stray.add(number + ": " + line.trim());
            }
        });
        assertTrue(bare.isEmpty(), "bare mvn/pnpm/npm/npx command:\n" + String.join("\n", bare));
        // mvnd is named only where JUDO_MVN is validated (the case pattern of the selection function)
        List<String> selection = function(script, "resolve_maven");
        List<String> outside = stray.stream().filter(l -> {
            int n = Integer.parseInt(l.substring(0, l.indexOf(':')));
            String text = l.substring(l.indexOf(':') + 2);
            return selection.stream().map(String::trim).noneMatch(s -> s.equals(text));
        }).collect(Collectors.toList());
        assertTrue(outside.isEmpty(), "mvnd outside the JUDO_MVN selection:\n" + String.join("\n", outside));

        // daemon commands exist only inside the mvnd-mode guard
        List<String> daemon = function(script, "stop_maven_daemon");
        assertTrue(daemon.stream().anyMatch(l -> l.contains("MVN_IS_MVND")), "daemon commands are guarded: " + daemon);
        codeLines(script).forEach((number, line) -> {
            if ((line.contains("--purge") || line.contains("--stop")) && !daemon.stream().anyMatch(l -> l.equals(line))) {
                throw new AssertionError("daemon command outside stop_maven_daemon at line " + number + ": " + line);
            }
        });
    }

    @Test
    void parsingAndJudoMvnValidationPrecedeSdkman() {
        String script = judoSh();
        int parse = topLevelCall(script, "parse_command_args");
        int resolve = topLevelCall(script, "resolve_maven");
        int sdkman = topLevelCall(script, "setup_sdkman");
        assertTrue(parse < sdkman, "parse_command_args before setup_sdkman");
        assertTrue(resolve < sdkman, "resolve_maven (JUDO_MVN validation) before setup_sdkman");
        List<String> sdkmanFunction = function(script, "setup_sdkman");
        assertTrue(sdkmanFunction.stream().anyMatch(l -> l.contains("JUDO_SDKMAN")), "JUDO_SDKMAN switch");
        assertTrue(sdkmanFunction.stream().anyMatch(l -> l.contains("sdk env")), "sdk env");
        assertFalse(sdkmanFunction.stream().anyMatch(l -> l.contains("sdk selfupdate")), "no selfupdate");
    }

    // JUDO_MVN is validated before anything else runs: before judo.properties / profile files are sourced and before sdkman
    @Test
    void judoMvnValidationPrecedesPropertiesAndSdkman() {
        String script = judoSh();
        int resolve = topLevelCall(script, "resolve_maven");
        int envArgs = topLevelCall(script, "parse_env_args");
        int parse = topLevelCall(script, "parse_command_args");
        int sdkman = topLevelCall(script, "setup_sdkman");
        List<String> lines = script.lines().collect(Collectors.toList());
        int firstSource = -1;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).trim().startsWith("source ") && lines.get(i).contains("properties")) {
                firstSource = i;
                break;
            }
        }
        assertTrue(firstSource > 0, "judo.properties / profile is sourced at top level");
        assertTrue(resolve < envArgs, "resolve_maven before parse_env_args");
        assertTrue(resolve < firstSource, "resolve_maven before the properties / profile are sourced");
        assertTrue(resolve < parse && resolve < sdkman, "resolve_maven before parse_command_args and setup_sdkman");
    }

    // a failure of a command substitution must not be masked by "local": declaration and assignment are separate
    @Test
    void noLocalDeclarationMasksACommandFailure() {
        List<String> masked = new ArrayList<>();
        codeLines(judoSh()).forEach((number, line) -> {
            if (line.matches("^\\s*(local|export|readonly)\\s+\\w+=\\$\\(.*\\)\\s*(\\|\\||&&).*")) {
                masked.add(number + ": " + line.trim());
            }
        });
        assertTrue(masked.isEmpty(), "local/export X=$(cmd) || ... masks the status of cmd:\n" + String.join("\n", masked));
    }

    // spec scenario "Help text documents the opt-in" (TP-28 for ESM)
    @Test
    void usageDocumentsJudoMvn() {
        String usage = String.join("\n", function(judoSh(), "print-help"));
        assertTrue(usage.contains("JUDO_MVN"), usage);
        assertTrue(usage.contains("mvnw"), "mvnw default named");
        assertTrue(usage.toLowerCase().contains("embedded maven"), "mvnd uses its own embedded Maven");
        assertTrue(usage.contains("JUDO_SDKMAN"), "JUDO_SDKMAN named");
        assertTrue(usage.contains("version"), "version command documented");
    }

    // TP-66
    @Test
    void docsAndScriptsAreWrapperOnly() throws Exception {
        Path root = GeneratedTrees.root();
        List<Path> files = new ArrayList<>();
        for (String name : List.of("README.adoc", "application/README.adoc",
                "application/frontend-react/README.adoc", "application/schema/README.adoc",
                "application/keycloak-theme/README.adoc", "application/keycloak-theme/test-theme-with-compose.sh")) {
            Path file = root.resolve(name);
            assertTrue(Files.isRegularFile(file), name + " generated");
            files.add(file);
        }
        files.addAll(GeneratedTrees.files(root).entrySet().stream()
                .filter(e -> e.getKey().endsWith("README.adoc") && e.getKey().startsWith("application/"))
                .map(Map.Entry::getValue).filter(p -> !files.contains(p)).collect(Collectors.toList()));

        List<String> problems = new ArrayList<>();
        for (Path file : files) {
            String relative = root.relativize(file).toString();
            int number = 0;
            for (String line : Files.readAllLines(file)) {
                number++;
                if (BARE_COMMAND.matcher(line).find()) {
                    problems.add(relative + ":" + number + ": bare command: " + line.trim());
                }
                if (MVND.matcher(line).find() && !line.contains("JUDO_MVN")) {
                    problems.add(relative + ":" + number + ": mvnd without JUDO_MVN: " + line.trim());
                }
            }
        }
        // the usage text of judo.sh
        function(judoSh(), "print-help").forEach(line -> {
            if (BARE_COMMAND.matcher(line).find()) {
                problems.add("judo.sh usage: bare command: " + line.trim());
            }
            if (MVND.matcher(line).find() && !line.contains("JUDO_MVN") && !line.toLowerCase().contains("embedded")) {
                problems.add("judo.sh usage: mvnd without JUDO_MVN: " + line.trim());
            }
        });
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }
}
