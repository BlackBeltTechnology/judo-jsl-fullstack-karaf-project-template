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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Static completeness of the generated Windows batch files (change project-local-toolchain, master D5; test-plan
 * TP-12 companion; the Windows runtime stays manual-only, TP-18/TP-48): every {@code call :label} / {@code goto label}
 * has its label, {@code pnpmw.cmd} really runs the pinned pnpm with {@code %*} and passes the exit code on, and
 * {@code mvnw.cmd} hands over to Maven with {@code %*}. The {@code pnpmw.cmd} template is byte-identical to the one of
 * judo-esm-fullstack-project-template (ESM is canonical).
 */
class WindowsScriptsTest {

    static List<String> lines(String script) {
        return script.replace("\r", "").lines().collect(Collectors.toList());
    }

    static String pnpmw() {
        return GeneratedTrees.read(GeneratedTrees.root().resolve("pnpmw.cmd"));
    }

    @Test
    void everyCallAndGotoHasItsLabel() {
        for (String name : List.of("pnpmw.cmd", "mvnw.cmd")) {
            List<String> lines = lines(GeneratedTrees.read(GeneratedTrees.root().resolve(name)));
            Set<String> labels = new HashSet<>();
            List<String> duplicates = new ArrayList<>();
            for (String line : lines) {
                Matcher label = Pattern.compile("^:([A-Za-z_][A-Za-z0-9_]*)\\s*$").matcher(line);
                if (label.matches() && !labels.add(label.group(1).toLowerCase())) {
                    duplicates.add(label.group(1));
                }
            }
            assertTrue(duplicates.isEmpty(), name + " duplicate labels " + duplicates);
            Pattern jump = Pattern.compile("(?i)\\b(?:call|goto)\\s+:?([A-Za-z_][A-Za-z0-9_]*)\\b");
            for (String line : lines) {
                String code = line.stripLeading();
                if (code.toLowerCase().startsWith("rem ") || code.startsWith("::")) {
                    continue;
                }
                Matcher m = jump.matcher(code);
                while (m.find()) {
                    String target = m.group(1).toLowerCase();
                    if (target.equals("eof")) {
                        continue;
                    }
                    // "call mvnw.cmd" style calls of files have no leading colon
                    boolean labelCall = code.matches("(?i).*\\b(?:call|goto)\\s+:" + Pattern.quote(m.group(1)) + "\\b.*")
                            || code.matches("(?i).*\\bgoto\\s+" + Pattern.quote(m.group(1)) + "\\b.*");
                    if (labelCall) {
                        assertTrue(labels.contains(target), name + ": label :" + m.group(1) + " is used but missing: " + line);
                    }
                }
            }
        }
    }

    @Test
    void pnpmwCmdRunsThePinnedPnpmAndPassesTheExitCodeOn() {
        List<String> lines = lines(pnpmw());
        String all = String.join("\n", lines);
        assertTrue(lines.stream().anyMatch(l -> l.matches("(?i)^set \"npm_config_manage_package_manager_versions=false\"$")),
                "packageManager switching is off");
        // the final call: pinned node on the pinned pnpm.cjs, the self-switch flag, all arguments
        List<String> run = lines.stream().filter(l -> l.contains("PNPMW_PNPM_CLI") && l.contains("%*")
                && !l.stripLeading().toLowerCase().startsWith("rem")).collect(Collectors.toList());
        assertEquals(1, run.size(), "one line runs pnpm.cjs with %*: " + run);
        assertTrue(run.get(0).contains("\"%PNPMW_NODE%\""), run.get(0));
        assertTrue(run.get(0).contains("--config.manage-package-manager-versions=false"), run.get(0));
        int runIndex = lines.indexOf(run.get(0));
        assertTrue(lines.subList(runIndex + 1, Math.min(lines.size(), runIndex + 4)).stream()
                .anyMatch(l -> l.trim().equalsIgnoreCase("exit /b %ERRORLEVEL%")), "pnpm's exit code is passed on after the run");
        assertTrue(lines.stream().anyMatch(l -> l.matches("(?i)^set \"PATH=%NODEJS_DIR%\\\\node;%PATH%\"$")),
                "scripts started by pnpm resolve node to the pinned one");
        // the installation goes through mvnw.cmd, to stderr, and a failure ends the script
        List<String> install = lines.stream().filter(l -> l.contains("install-node-and-pnpm")).collect(Collectors.toList());
        assertEquals(1, install.size(), install.toString());
        assertTrue(install.get(0).contains("mvnw.cmd") && install.get(0).contains("1>&2"), install.get(0));
        assertTrue(install.get(0).contains("-DinstallDirectory=") && install.get(0).contains("-DnodeVersion=v%PNPMW_NODE_VERSION%")
                && install.get(0).contains("-DpnpmVersion=%PNPMW_PNPM_VERSION%"), install.get(0));
        assertTrue(all.contains("exit /b 1"), "a failed installation / missing JDK exits non-zero");
        assertTrue(all.contains("JDK") && all.contains("sdk env"), "the JDK message");
        assertFalse(lines.stream().anyMatch(l -> l.matches("(?i)^\\s*(call\\s+)?(npx?|pnpm)(\\.cmd)?\\s.*")), "no global pnpm / npm");
        // the toolchain check reads node --version and the pnpm package.json, and chooses between run and install
        assertTrue(all.contains("--version") && all.contains("package.json"), "check compares node and pnpm versions");
        assertTrue(lines.stream().anyMatch(l -> l.matches("(?i)^:check\\s*$")) && lines.stream().anyMatch(l -> l.matches("(?i)^:install\\s*$"))
                && lines.stream().anyMatch(l -> l.matches("(?i)^:run\\s*$")), ":check, :install and :run exist");
    }

    @Test
    void mvnwCmdHandsOverToMavenWithAllArguments() {
        List<String> lines = lines(GeneratedTrees.read(GeneratedTrees.root().resolve("mvnw.cmd")));
        int run = -1;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).contains("%__MVNW_CMD__% %*")) {
                run = i;
            }
        }
        assertTrue(run > 0, "mvnw.cmd runs Maven with %*");
        // Maven is the last command that runs: its exit code is the one of the script. What follows is only the "cannot
        // start" fallback with a non-zero code, then the end of the batch part (the rest is the embedded PowerShell part).
        List<String> rest = lines.subList(run + 1, lines.size()).stream().filter(l -> !l.isBlank()).collect(Collectors.toList());
        assertTrue(rest.size() >= 2, "fallback and end of the batch part follow the Maven call: " + rest);
        assertTrue(rest.get(0).contains("Cannot start maven from wrapper") && rest.get(0).contains("exit /b 1"), rest.get(0));
        assertEquals("@GOTO :EOF", rest.get(1).trim(), "the batch part ends right after the fallback");
    }

    static final Pattern LABEL = Pattern.compile("^:([A-Za-z_][A-Za-z0-9_]*)\\s*$");
    static final Pattern CALL_TARGET = Pattern.compile("(?i)\\bcall\\s+:([A-Za-z_][A-Za-z0-9_]*)");
    static final Pattern FOR_F_COMMAND = Pattern.compile("(?i)\\bfor\\s+/f\\s+\"[^\"]*usebackq[^\"]*\"\\s+%%\\w\\s+in\\s+\\(`([^`]*)`\\)");

    /** The batch lines of a generated .cmd (CR stripped); mvnw.cmd carries a PowerShell part after its batch part. */
    static List<String> batchLines(Path cmd) {
        List<String> batch = new ArrayList<>();
        for (String line : GeneratedTrees.read(cmd).replace("\r", "").split("\n")) {
            if (line.startsWith(": end batch")) {
                break;
            }
            batch.add(line);
        }
        return batch;
    }

    static boolean isCodeLine(String line) {
        String t = line.trim();
        return !(t.isEmpty() || t.regionMatches(true, 0, "rem ", 0, 4) || t.equalsIgnoreCase("rem")
                || t.regionMatches(true, 0, "@rem", 0, 4) || t.startsWith("::"));
    }

    /** The last code line before the line index. */
    static String previousCodeLine(List<String> batch, int index) {
        for (int i = index - 1; i >= 0; i--) {
            if (isCodeLine(batch.get(i))) {
                return batch.get(i).trim();
            }
        }
        return "";
    }

    // for /f runs its command through cmd /c, which strips the outer quotes of a line that starts with a quote and holds
    // more than two; a project path with a space then breaks. "call" keeps the quotes.
    @Test
    void cmdForFCommandsStartingWithAQuoteAreCalled() {
        Path root = GeneratedTrees.root();
        for (String cmd : List.of("mvnw.cmd", "pnpmw.cmd")) {
            int found = 0;
            for (String line : batchLines(root.resolve(cmd))) {
                if (!isCodeLine(line)) {
                    continue;
                }
                Matcher m = FOR_F_COMMAND.matcher(line);
                while (m.find()) {
                    found++;
                    if (m.group(1).startsWith("\"")) {
                        fail(cmd + ": for /f command starts with a quote, it must start with call: " + line);
                    }
                }
            }
            if (cmd.equals("pnpmw.cmd")) {
                assertTrue(found >= 2, "pnpmw.cmd for /f commands recognised: " + found);
            }
        }
    }

    // a subroutine label reached by falling through from the code above runs it by accident
    @Test
    void cmdSubroutineLabelsAreNotReachedByFallThrough() {
        Path root = GeneratedTrees.root();
        for (String cmd : List.of("mvnw.cmd", "pnpmw.cmd")) {
            List<String> batch = batchLines(root.resolve(cmd));
            Set<String> callTargets = new HashSet<>();
            for (String line : batch) {
                if (isCodeLine(line)) {
                    Matcher call = CALL_TARGET.matcher(line.trim());
                    while (call.find()) {
                        callTargets.add(call.group(1).toLowerCase());
                    }
                }
            }
            if (cmd.equals("pnpmw.cmd")) {
                callTargets.addAll(Set.of("install", "run"));
                assertTrue(callTargets.contains("check"), "pnpmw.cmd calls :check: " + callTargets);
            }
            for (int i = 0; i < batch.size(); i++) {
                Matcher label = LABEL.matcher(batch.get(i).trim());
                if (!label.matches() || !callTargets.contains(label.group(1).toLowerCase())) {
                    continue;
                }
                String previous = previousCodeLine(batch, i);
                assertTrue(previous.matches("(?i)(exit\\s+/b\\b.*|goto\\s+.*)"),
                        cmd + ": the code before :" + label.group(1) + " can fall through into it: '" + previous + "'");
            }
        }
        String lastLabel = null;
        for (String line : batchLines(root.resolve("pnpmw.cmd"))) {
            Matcher label = LABEL.matcher(line.trim());
            if (label.matches()) {
                lastLabel = label.group(1);
            }
        }
        assertEquals("run", lastLabel, "pnpmw.cmd: :run is the last label");
    }

    // ESM is the canonical pnpmw.cmd: the JSL template must not drift from it
    @Test
    void pnpmwCmdTemplateIsByteIdenticalToTheEsmOne() throws IOException {
        Path jsl = GeneratedTrees.basedir().getParent()
                .resolve("judo-jsl-fullstack-karaf-project-template-root/src/main/resources/pnpmw.cmd.hbs");
        Path esm = GeneratedTrees.basedir().getParent().getParent()
                .resolve("judo-esm-fullstack-project-template/judo-esm-fullstack-project-template-root/src/main/resources/pnpmw.cmd.hbs");
        assertTrue(Files.isRegularFile(jsl), "JSL template: " + jsl);
        assumeTrue(Files.isRegularFile(esm), "ESM sibling checkout not present, byte comparison skipped: " + esm);
        assertTrue(java.util.Arrays.equals(Files.readAllBytes(esm), Files.readAllBytes(jsl)),
                "pnpmw.cmd.hbs differs from the canonical ESM template " + esm);
    }
}
