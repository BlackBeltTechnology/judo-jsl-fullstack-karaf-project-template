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
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Static contract of the generated JSL {@code judo.sh}, usage text, READMEs and helper script
 * (change project-local-toolchain, master D3/D11; test-plan TP-20, TP-66): wrapper-only commands, {@code mvnd}
 * by default with the wrapper as {@code JUDO_MVN} switch and fallback (change mvnd-default), validation before sdkman,
 * lazy resolution after it. Runtime behaviour is checked by the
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

    /** The lines of a script that call (not define) {@code name}, with their 0-based indexes. */
    static List<Integer> callLines(String script, String name) {
        List<String> lines = script.lines().collect(Collectors.toList());
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.trim().equals(name) || line.trim().startsWith(name + " ") && !line.contains("()")) {
                result.add(i);
            }
        }
        return result;
    }

    /** The first line (0-based) of the script that contains {@code needle}, outside comments. */
    static int firstLine(String script, String needle) {
        List<String> lines = script.lines().collect(Collectors.toList());
        for (int i = 0; i < lines.size(); i++) {
            if (!lines.get(i).trim().startsWith("#") && lines.get(i).contains(needle)) {
                return i;
            }
        }
        throw new AssertionError("no line with " + needle);
    }

    /** The top-level block {@code if [ $flag -eq 1 ]; then ... fi} of the main program. */
    static String block(String script, String flag) {
        java.util.regex.Matcher m = Pattern.compile("(?s)\nif \\[ \\$" + flag + " -eq 1 \\]; then\n(.*?)\nfi\n").matcher(script);
        assertTrue(m.find(), "top-level block of " + flag);
        return m.group(1);
    }

    // TP-20 (mvnd default: change mvnd-default)
    @Test
    void noGlobalMvnAndMvndOnlyInTheSelection() {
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
        // mvnd is named only where JUDO_MVN is validated and resolved (the two selection functions)
        List<String> selection = new ArrayList<>(function(script, "validate_judo_mvn"));
        selection.addAll(function(script, "resolve_maven"));
        List<String> outside = stray.stream().filter(l -> {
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

        // helpers stay on the project's wrapper: version evaluation and the gitignore/checksum refresh
        for (String helper : List.of("project_version", "refresh_root_gitignore")) {
            String body = String.join("\n", function(script, helper));
            assertTrue(body.contains("\"$PROJECT_ROOT/mvnw\""), helper + " uses the project's mvnw: " + body);
            assertFalse(body.contains("$MVN\""), helper + " does not use the selected Maven: " + body);
        }
    }

    // M1: JUDO_MVN is validated (syntax only) before the no-argument usage, the profile and sdkman
    @Test
    void judoMvnValidationComesFirst() {
        String script = judoSh();
        int validate = topLevelCall(script, "validate_judo_mvn");
        int help = firstLine(script, "[ $# -eq 0 ] && print-help");
        int envArgs = topLevelCall(script, "parse_env_args");
        int profile = firstLine(script, "source ${MODEL_DIR}/${profile}.properties");
        int parse = topLevelCall(script, "parse_command_args");
        int sdkman = topLevelCall(script, "setup_sdkman");
        assertTrue(validate < help, "validate_judo_mvn before the no-argument usage");
        assertTrue(validate < envArgs && validate < profile, "validate_judo_mvn before the profile is read");
        assertTrue(validate < sdkman, "validate_judo_mvn before setup_sdkman");
        assertTrue(parse < sdkman, "parse_command_args before setup_sdkman");
        List<String> validation = function(script, "validate_judo_mvn");
        assertTrue(validation.stream().noneMatch(l -> l.contains("command -v") || l.contains("-x ")),
                "validation is syntax only, it looks for no executable: " + validation);
        List<String> sdkmanFunction = function(script, "setup_sdkman");
        assertTrue(sdkmanFunction.stream().anyMatch(l -> l.contains("JUDO_SDKMAN")), "JUDO_SDKMAN switch");
        assertTrue(sdkmanFunction.stream().anyMatch(l -> l.contains("sdk env")), "sdk env");
        assertFalse(sdkmanFunction.stream().anyMatch(l -> l.contains("sdk selfupdate")), "no selfupdate");
    }

    // M1: resolve_maven is lazy and printed once; it runs only right before the first Maven invocation, after sdkman
    @Test
    void mavenIsResolvedLazilyAfterSdkman() {
        String script = judoSh();
        assertTrue(function(script, "resolve_maven").stream().anyMatch(l -> l.contains("MVN_RESOLVED")),
                "resolve_maven has a once-only guard");
        assertTrue(script.lines().noneMatch(l -> l.equals("resolve_maven")), "no top-level resolution");
        assertFalse(block(script, "versionOnly").contains("resolve_maven"), "version resolves nothing");

        // every function and block that runs Maven resolves first
        for (String function : List.of("build", "upgrade_postgresql_schema")) {
            List<String> body = function(script, function);
            int resolve = IntStream.range(0, body.size()).filter(i -> body.get(i).trim().equals("resolve_maven")).findFirst().orElse(-1);
            int use = IntStream.range(0, body.size())
                    .filter(i -> body.get(i).contains("\"$MVN\"") || body.get(i).trim().equals("stop_maven_daemon")).findFirst().orElse(-1);
            assertTrue(resolve >= 0 && use > resolve, function + ": resolve_maven before the first Maven invocation");
        }
        // install_bundles (a Maven invocation) is only reached from build
        assertEquals(1, callLines(script, "install_bundles").size());
        assertTrue(function(script, "build").stream().anyMatch(l -> l.trim().equals("install_bundles")));
        int sdkman = script.indexOf("\nsetup_sdkman\n");
        assertTrue(sdkman > 0, "top-level setup_sdkman");
        for (String flag : List.of("update", "generateRoot", "generate")) {
            String block = block(script, flag);
            assertTrue(script.indexOf(block) > sdkman, flag + ": handled after setup_sdkman");
            int resolve = block.indexOf("resolve_maven\n");
            assertTrue(resolve >= 0, flag + " resolves");
            assertTrue(resolve < block.indexOf("stop_maven_daemon") && resolve < block.indexOf("\"$MVN\""),
                    flag + ": resolve_maven before the daemon stop and the first Maven invocation");
        }
        // update: sdkman refreshed first, then resolve (mvnd may have been installed by the refresh)
        String update = block(script, "update");
        assertTrue(update.indexOf("sdkman_selfupdate") >= 0 && update.indexOf("sdkman_selfupdate") < update.indexOf("resolve_maven"),
                "update: sdkman_selfupdate before resolve_maven");
    }

    // M1/M4: the selection itself
    @Test
    void selectionFollowsTheDesign() {
        String resolve = String.join("\n", function(judoSh(), "resolve_maven"));
        assertTrue(resolve.contains("command -v mvnd"), "unset: mvnd when available: " + resolve);
        assertTrue(resolve.contains("mvnd.cmd"), "MSYS: mvnd.cmd");
        assertTrue(resolve.contains("cygpath -u"), "MSYS: backslash paths are normalised");
        // an explicit bare JUDO_MVN=mvnd also finds mvnd.cmd under MSYS/Cygwin, as the default branch does
        String explicit = resolve.substring(resolve.indexOf("mvnd | mvnd.cmd | mvnd.exe)"), resolve.indexOf("*)\n            local candidate"));
        assertTrue(explicit.contains("msys*") && explicit.contains("command -v \"$MVN.cmd\""),
                "explicit mvnd: mvnd.cmd is tried under MSYS before failing: " + explicit);
        assertTrue(resolve.contains("JUDO_MVN=mvnw"), "failure and fallback name the wrapper switch");
        assertTrue(resolve.contains("\"$PROJECT_ROOT/mvnw\""), "the wrapper is the project root's");
        resolve.lines().filter(l -> l.contains("echo") && l.contains("JUDO_MVN") && !l.contains(">&2")).forEach(l -> {
            throw new AssertionError("a JUDO_MVN message not on stderr: " + l);
        });
    }

    // JUDO_MVN is validated before anything else runs: before judo.properties / profile files are sourced and before sdkman
    @Test
    void judoMvnValidationPrecedesPropertiesAndSdkman() {
        String script = judoSh();
        int validate = topLevelCall(script, "validate_judo_mvn");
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
        assertTrue(validate < envArgs, "validate_judo_mvn before parse_env_args");
        assertTrue(validate < firstSource, "validate_judo_mvn before the properties / profile are sourced");
        assertTrue(validate < parse && validate < sdkman, "validate_judo_mvn before parse_command_args and setup_sdkman");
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

    // spec scenario "Help text documents the selection" (TP-28 for ESM; change mvnd-default: mvnd default, embedded Maven,
    // ./mvnw fallback, JUDO_MVN=mvnw)
    @Test
    void usageDocumentsJudoMvn() {
        String usage = String.join("\n", function(judoSh(), "print-help"));
        assertTrue(usage.contains("JUDO_MVN"), usage);
        assertTrue(usage.contains("mvnd"), "mvnd named");
        assertTrue(usage.toLowerCase().contains("default"), "mvnd named as the default");
        assertTrue(usage.contains("./mvnw"), "./mvnw named");
        assertTrue(usage.toLowerCase().contains("falls back") || usage.toLowerCase().contains("fallback"), "the ./mvnw fallback");
        assertTrue(usage.contains("JUDO_MVN=mvnw"), "the wrapper switch");
        assertTrue(usage.toLowerCase().contains("embedded maven"), "mvnd uses its own embedded Maven");
        assertFalse(usage.contains("JUDO_MVN=mvnd") && usage.contains("instead of the project's Maven wrapper"),
                "the opt-in wording of JNG-6469 is gone");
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

    // change mvnd-default: the generated docs name mvnd as the judo.sh default and JUDO_MVN=mvnw as the wrapper switch
    @Test
    void docsDescribeTheMvndDefaultAndTheWrapperSwitch() throws Exception {
        for (String name : List.of("README.adoc", "application/README.adoc")) {
            List<String> lines = Files.readAllLines(GeneratedTrees.root().resolve(name));
            assertTrue(lines.stream().anyMatch(l -> MVND.matcher(l).find() && l.contains("JUDO_MVN") && l.toLowerCase().contains("default")),
                    name + ": a line names mvnd as the judo.sh default together with JUDO_MVN");
            assertTrue(lines.stream().anyMatch(l -> l.contains("JUDO_MVN=mvnw") && l.contains("./mvnw")),
                    name + ": a line names JUDO_MVN=mvnw and ./mvnw");
            assertTrue(lines.stream().noneMatch(l -> l.contains("JUDO_MVN=mvnd") && l.contains("instead of")),
                    name + ": no opt-in wording");
        }
    }
}
