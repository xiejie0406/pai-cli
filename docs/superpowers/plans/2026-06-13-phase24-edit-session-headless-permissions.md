# Phase 24: edit_file + Session Recovery + Headless Mode + Permission Persistence

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Close four daily-usability gaps vs Claude Code: precise string-replacement editing, `-p` headless one-shot mode, `--continue`/`--resume` session recovery, and persistent allow/deny permission rules.

**Architecture:** Four independent modules, each building on existing hooks.
- `edit_file` plugs into the existing `write_file` side-effect chain (PathGuard → writeFileObserver → LspHook → AuditLog).
- Headless mode (`-p`) reuses the existing `runHeadlessTask` with a new `NonInteractiveHitlHandler`.
- Session store serialises `List<LlmClient.Message>` to JSONL in `~/.paicli/history/`, wired into `Agent` via `exportHistory`/`importHistory`.
- `PermissionStore` reads/writes `~/.paicli/settings.json`; `SwitchableHitlHandler` consults it before popping the approval dialog.

**Tech Stack:** Java 17, Jackson (already a dep), JUnit 5, existing `PathGuard`/`ApprovalPolicy`/`ToolRegistry`/`Agent` infrastructure.

---

## File Map

### New files
| File | Responsibility |
|------|---------------|
| `src/main/java/com/paicli/hitl/NonInteractiveHitlHandler.java` | Headless HITL: write_file/edit_file allow, execute_command/MCP deny, no stdin |
| `src/main/java/com/paicli/hitl/PermissionStore.java` | Load/save `~/.paicli/settings.json`; match tool+arg-prefix rules |
| `src/main/java/com/paicli/cli/SessionStore.java` | Serialise/deserialise `List<LlmClient.Message>` ↔ JSONL; list/load sessions |
| `src/test/java/com/paicli/hitl/NonInteractiveHitlHandlerTest.java` | Tests for headless handler |
| `src/test/java/com/paicli/hitl/PermissionStoreTest.java` | Tests for settings.json round-trip and rule matching |
| `src/test/java/com/paicli/cli/SessionStoreTest.java` | Tests for save/load round-trip |
| `src/test/java/com/paicli/tool/EditFileToolTest.java` | Tests for edit_file uniqueness, success, LSP hook |

### Modified files
| File | What changes |
|------|-------------|
| `src/main/java/com/paicli/tool/ToolRegistry.java` | Add `edit_file` tool registration in `registerFileTools()`; add `"edit_file"` to `DANGEROUS_TOOLS` and `AUDIT_TOOLS` |
| `src/main/java/com/paicli/hitl/ApprovalPolicy.java` | Add `"edit_file"` to `DANGEROUS_TOOLS` set |
| `src/main/java/com/paicli/hitl/TerminalHitlHandler.java` | Add `[A] 永久允许 / [D] 永久拒绝` options; write to `PermissionStore` |
| `src/main/java/com/paicli/hitl/SwitchableHitlHandler.java` | Inject `PermissionStore`; check persistent rules before delegating |
| `src/main/java/com/paicli/agent/Agent.java` | Add `importHistory(List<Message>)` and wire session-save after each `run()` |
| `src/main/java/com/paicli/cli/Main.java` | Parse `-p`/`--print`, `--continue`, `--resume` args before Terminal init |
| `src/main/java/com/paicli/cli/CliCommandParser.java` | (No changes — args are pre-Terminal, not slash commands) |
| `src/main/resources/prompts/base.md` | Prefer `edit_file` over `write_file` for existing files |
| `AGENTS.md` | Update tool list, add `-p`/`--continue`/`--resume` docs |

---

## Task 1: `edit_file` tool — core logic

**Files:**
- Modify: `src/main/java/com/paicli/tool/ToolRegistry.java` (inside `registerFileTools()`)
- Create: `src/test/java/com/paicli/tool/EditFileToolTest.java`

- [ ] **Step 1.1: Write the failing test for single-match replacement**

```java
// src/test/java/com/paicli/tool/EditFileToolTest.java
package com.paicli.tool;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EditFileToolTest {

    @TempDir Path tempDir;

    private ToolRegistry registryFor(Path root) {
        ToolRegistry r = new ToolRegistry();
        r.setProjectPath(root.toString());
        return r;
    }

    @Test
    void singleOccurrenceReplaced() throws IOException {
        Path file = tempDir.resolve("hello.txt");
        Files.writeString(file, "hello world\n");
        ToolRegistry r = registryFor(tempDir);

        String result = r.executeTool("edit_file",
                "{\"path\":\"hello.txt\",\"old_string\":\"world\",\"new_string\":\"java\"}");

        assertEquals("hello java\n", Files.readString(file));
        assertTrue(result.contains("已编辑"), "Expected success message, got: " + result);
    }

    @Test
    void oldStringNotFoundReturnsError() throws IOException {
        Path file = tempDir.resolve("hello.txt");
        Files.writeString(file, "hello world\n");
        ToolRegistry r = registryFor(tempDir);

        String result = r.executeTool("edit_file",
                "{\"path\":\"hello.txt\",\"old_string\":\"MISSING\",\"new_string\":\"x\"}");

        assertTrue(result.contains("未找到"), "Expected not-found error, got: " + result);
        assertEquals("hello world\n", Files.readString(file), "File must not be modified");
    }

    @Test
    void duplicateOccurrenceReturnsErrorWithLineNumbers() throws IOException {
        Path file = tempDir.resolve("dup.txt");
        Files.writeString(file, "foo\nfoo\n");
        ToolRegistry r = registryFor(tempDir);

        String result = r.executeTool("edit_file",
                "{\"path\":\"dup.txt\",\"old_string\":\"foo\",\"new_string\":\"bar\"}");

        assertTrue(result.contains("出现 2 次"), "Expected duplicate error with count, got: " + result);
        assertEquals("foo\nfoo\n", Files.readString(file), "File must not be modified");
    }

    @Test
    void replaceAllOccurrences() throws IOException {
        Path file = tempDir.resolve("dup.txt");
        Files.writeString(file, "foo\nfoo\n");
        ToolRegistry r = registryFor(tempDir);

        String result = r.executeTool("edit_file",
                "{\"path\":\"dup.txt\",\"old_string\":\"foo\",\"new_string\":\"bar\",\"occurrence\":-1}");

        assertEquals("bar\nbar\n", Files.readString(file));
        assertTrue(result.contains("已编辑"), "Expected success, got: " + result);
    }
}
```

- [ ] **Step 1.2: Run to confirm all four tests fail**

```
mvn test -Dtest=EditFileToolTest -DskipTests=false
```
Expected: 4 failures — `edit_file` not registered.

- [ ] **Step 1.3: Implement `edit_file` in `ToolRegistry.registerFileTools()`**

Add immediately after the `grep_code` tool registration (around line 347), still inside `registerFileTools()`:

```java
tools.put("edit_file", new Tool(
        "edit_file",
        "在文件中精确替换字符串片段（仅限项目根目录之内）。old_string 必须在文件中唯一存在，否则报错并提示扩展上下文；occurrence=-1 可替换全部匹配。优先用此工具代替 write_file 整文件覆盖。",
        createParameters(
                new Param("path", "string", "文件路径", true),
                new Param("old_string", "string", "要被替换的原始字符串，必须在文件中精确存在", true),
                new Param("new_string", "string", "替换后的新字符串", true),
                new Param("occurrence", "integer",
                        "替换第几次出现（1=仅替换第一次，-1=替换全部，默认 1）", false)
        ),
        args -> {
            String path = args.get("path");
            String oldString = args.get("old_string");
            String newString = args.get("new_string") == null ? "" : args.get("new_string");
            int occurrence = parseInt(args.get("occurrence"), 1);

            if (oldString == null || oldString.isEmpty()) {
                return "edit_file 失败: old_string 不能为空";
            }

            Path safe = pathGuard.resolveSafe(path);
            try {
                if (!Files.isRegularFile(safe)) {
                    return "edit_file 失败: 文件不存在或不是普通文件: " + path;
                }
                String before = Files.readString(safe);

                // 统计出现次数
                int count = 0;
                int idx = 0;
                while ((idx = before.indexOf(oldString, idx)) != -1) {
                    count++;
                    idx += oldString.length();
                }

                if (count == 0) {
                    return "edit_file 失败: 未找到 old_string，请检查内容是否正确（包括空白符和换行符）";
                }
                if (count > 1 && occurrence != -1) {
                    // 收集出现的行号
                    List<Integer> lineNumbers = new ArrayList<>();
                    String[] lines = before.split("\n", -1);
                    int charPos = 0;
                    for (int i = 0; i < lines.length; i++) {
                        int lineEnd = charPos + lines[i].length() + 1; // +1 for \n
                        if (before.indexOf(oldString, charPos) < lineEnd
                                && before.indexOf(oldString, charPos) >= charPos) {
                            lineNumbers.add(i + 1);
                        }
                        charPos = lineEnd;
                    }
                    return "edit_file 失败: old_string 出现 " + count + " 次（行号: "
                            + lineNumbers + "），请扩展 old_string 的上下文使其唯一，"
                            + "或传入 occurrence=-1 替换全部";
                }

                String after;
                if (occurrence == -1) {
                    after = before.replace(oldString, newString);
                } else {
                    // 替换第一次出现
                    int pos = before.indexOf(oldString);
                    after = before.substring(0, pos) + newString
                            + before.substring(pos + oldString.length());
                }

                Files.writeString(safe, after);
                try {
                    writeFileObserver.accept(path, new String[]{before, after});
                } catch (Exception ignored) {}
                runPostEditLspHook(path, safe);
                return "已编辑: " + path + "（替换 " + (occurrence == -1 ? count : 1) + " 处）";
            } catch (com.paicli.policy.PolicyException e) {
                throw e;
            } catch (Exception e) {
                return "edit_file 失败: " + e.getMessage();
            }
        }
));
```

- [ ] **Step 1.4: Run tests to confirm they pass**

```
mvn test -Dtest=EditFileToolTest -DskipTests=false
```
Expected: BUILD SUCCESS, 4 tests pass.

- [ ] **Step 1.5: Commit**

```bash
git add src/main/java/com/paicli/tool/ToolRegistry.java \
        src/test/java/com/paicli/tool/EditFileToolTest.java
git commit -m "feat(tool): add edit_file str-replace tool with uniqueness guard"
```

---

## Task 2: Register `edit_file` in security and audit systems

**Files:**
- Modify: `src/main/java/com/paicli/hitl/ApprovalPolicy.java`
- Modify: `src/main/java/com/paicli/tool/ToolRegistry.java` (constants at top)
- Modify: `src/test/java/com/paicli/hitl/ApprovalPolicyTest.java`

- [ ] **Step 2.1: Write the failing test**

Open `src/test/java/com/paicli/hitl/ApprovalPolicyTest.java` and add:

```java
@Test
void editFileRequiresApproval() {
    assertTrue(ApprovalPolicy.requiresApproval("edit_file"));
}

@Test
void editFileIsMediumDanger() {
    assertEquals("🟡 中危", ApprovalPolicy.getDangerLevel("edit_file"));
}
```

- [ ] **Step 2.2: Run to confirm failures**

```
mvn test -Dtest=ApprovalPolicyTest -DskipTests=false
```
Expected: 2 new failures.

- [ ] **Step 2.3: Add `edit_file` to `ApprovalPolicy.DANGEROUS_TOOLS`**

In `src/main/java/com/paicli/hitl/ApprovalPolicy.java`, change:

```java
private static final Set<String> DANGEROUS_TOOLS = Set.of(
        "write_file",
        "execute_command",
        "create_project",
        "revert_turn"
);
```

to:

```java
private static final Set<String> DANGEROUS_TOOLS = Set.of(
        "write_file",
        "edit_file",
        "execute_command",
        "create_project",
        "revert_turn"
);
```

Also add the `edit_file` case to `getDangerLevel()`:

```java
case "edit_file" -> "🟡 中危";
```

And to `getRiskDescription()`:

```java
case "edit_file" -> "将替换文件中的特定字符串片段，原有内容将被修改";
```

- [ ] **Step 2.4: Add `edit_file` to `ToolRegistry.AUDIT_TOOLS`**

In `src/main/java/com/paicli/tool/ToolRegistry.java`, change:

```java
private static final Set<String> AUDIT_TOOLS = Set.of("write_file", "execute_command", "create_project", "revert_turn");
```

to:

```java
private static final Set<String> AUDIT_TOOLS = Set.of("write_file", "edit_file", "execute_command", "create_project", "revert_turn");
```

- [ ] **Step 2.5: Run tests**

```
mvn test -Dtest=ApprovalPolicyTest,EditFileToolTest -DskipTests=false
```
Expected: all pass.

- [ ] **Step 2.6: Commit**

```bash
git add src/main/java/com/paicli/hitl/ApprovalPolicy.java \
        src/main/java/com/paicli/tool/ToolRegistry.java \
        src/test/java/com/paicli/hitl/ApprovalPolicyTest.java
git commit -m "feat(hitl): register edit_file as medium-danger audited tool"
```

---

## Task 3: `NonInteractiveHitlHandler` for headless mode

**Files:**
- Create: `src/main/java/com/paicli/hitl/NonInteractiveHitlHandler.java`
- Create: `src/test/java/com/paicli/hitl/NonInteractiveHitlHandlerTest.java`

- [ ] **Step 3.1: Write the failing tests**

```java
// src/test/java/com/paicli/hitl/NonInteractiveHitlHandlerTest.java
package com.paicli.hitl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NonInteractiveHitlHandlerTest {

    private final NonInteractiveHitlHandler handler = new NonInteractiveHitlHandler();

    @Test
    void writeFileIsAllowed() {
        ApprovalRequest req = ApprovalRequest.of("write_file",
                "{\"path\":\"x.txt\",\"content\":\"hi\"}", null);
        assertTrue(handler.requestApproval(req).isApproved());
    }

    @Test
    void editFileIsAllowed() {
        ApprovalRequest req = ApprovalRequest.of("edit_file",
                "{\"path\":\"x.txt\",\"old_string\":\"a\",\"new_string\":\"b\"}", null);
        assertTrue(handler.requestApproval(req).isApproved());
    }

    @Test
    void executeCommandIsRejected() {
        ApprovalRequest req = ApprovalRequest.of("execute_command",
                "{\"command\":\"echo hi\"}", null);
        assertTrue(handler.requestApproval(req).isRejected());
        assertNotNull(handler.requestApproval(req).reason());
    }

    @Test
    void mcpToolIsRejected() {
        ApprovalRequest req = ApprovalRequest.of("mcp__filesystem__read_file",
                "{\"path\":\"/tmp/x\"}", null);
        assertTrue(handler.requestApproval(req).isRejected());
    }

    @Test
    void alwaysEnabled() {
        assertTrue(handler.isEnabled());
    }
}
```

- [ ] **Step 3.2: Run to confirm failures**

```
mvn test -Dtest=NonInteractiveHitlHandlerTest -DskipTests=false
```
Expected: compilation failure — class not found.

- [ ] **Step 3.3: Implement `NonInteractiveHitlHandler`**

```java
// src/main/java/com/paicli/hitl/NonInteractiveHitlHandler.java
package com.paicli.hitl;

import java.util.Set;

/**
 * HITL handler for non-interactive (headless) mode (-p / CI).
 *
 * Policy:
 *   write_file / edit_file → APPROVED  (file mutations expected in scripted tasks)
 *   execute_command        → REJECTED  (shell execution unsafe without human oversight)
 *   MCP tools (mcp__*)    → REJECTED  (external side-effects, unknown environment)
 *   anything else          → APPROVED  (read-only tools are safe)
 */
public class NonInteractiveHitlHandler implements HitlHandler {

    private static final Set<String> REJECT_TOOLS = Set.of("execute_command", "create_project", "revert_turn");

    @Override
    public ApprovalResult requestApproval(ApprovalRequest request) {
        String tool = request.toolName();
        if (REJECT_TOOLS.contains(tool)) {
            return ApprovalResult.reject("无头模式下 " + tool + " 不允许执行（安全限制）");
        }
        if (ApprovalPolicy.isMcpTool(tool)) {
            return ApprovalResult.reject("无头模式下 MCP 工具 " + tool + " 不允许执行（安全限制）");
        }
        return ApprovalResult.approve();
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public void setEnabled(boolean enabled) {
        // no-op: headless handler is always on
    }
}
```

- [ ] **Step 3.4: Run tests**

```
mvn test -Dtest=NonInteractiveHitlHandlerTest -DskipTests=false
```
Expected: 5 tests pass.

- [ ] **Step 3.5: Commit**

```bash
git add src/main/java/com/paicli/hitl/NonInteractiveHitlHandler.java \
        src/test/java/com/paicli/hitl/NonInteractiveHitlHandlerTest.java
git commit -m "feat(hitl): add NonInteractiveHitlHandler for headless -p mode"
```

---

## Task 4: `-p` headless one-shot mode in `Main`

**Files:**
- Modify: `src/main/java/com/paicli/cli/Main.java`
- Modify: `src/test/java/com/paicli/cli/MainInputNormalizationTest.java` (or new test class)

- [ ] **Step 4.1: Write the failing test**

Create `src/test/java/com/paicli/cli/MainHeadlessModeTest.java`:

```java
package com.paicli.cli;

import com.paicli.hitl.NonInteractiveHitlHandler;
import com.paicli.hitl.HitlToolRegistry;
import com.paicli.llm.LlmClient;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MainHeadlessModeTest {

    @Test
    void detectsPFlag() {
        assertTrue(Main.isHeadlessPrintCommand(new String[]{"-p", "say hi"}));
        assertTrue(Main.isHeadlessPrintCommand(new String[]{"--print", "say hi"}));
        assertFalse(Main.isHeadlessPrintCommand(new String[]{"serve", "--http"}));
        assertFalse(Main.isHeadlessPrintCommand(new String[]{}));
        assertFalse(Main.isHeadlessPrintCommand(null));
    }

    @Test
    void extractsPromptFromPFlag() {
        assertEquals("say hi", Main.extractHeadlessPrompt(new String[]{"-p", "say hi"}));
        assertEquals("say hi", Main.extractHeadlessPrompt(new String[]{"--print", "say hi"}));
        // multiple words after flag
        assertEquals("say hi there", Main.extractHeadlessPrompt(new String[]{"-p", "say", "hi", "there"}));
    }
}
```

- [ ] **Step 4.2: Run to confirm failures**

```
mvn test -Dtest=MainHeadlessModeTest -DskipTests=false
```
Expected: compilation failure.

- [ ] **Step 4.3: Add `isHeadlessPrintCommand` and `extractHeadlessPrompt` static helpers to `Main`**

Add these two `static` methods to `Main.java` (near the existing `isRuntimeServeCommand`):

```java
static boolean isHeadlessPrintCommand(String[] args) {
    if (args == null || args.length < 2) return false;
    return "-p".equals(args[0]) || "--print".equals(args[0]);
}

static String extractHeadlessPrompt(String[] args) {
    if (args == null || args.length < 2) return "";
    // Join all args after the flag as the prompt
    StringBuilder sb = new StringBuilder();
    for (int i = 1; i < args.length; i++) {
        if (i > 1) sb.append(' ');
        sb.append(args[i]);
    }
    return sb.toString();
}
```

- [ ] **Step 4.4: Wire headless mode into `main()`**

In `Main.main()`, add the headless branch **before** the `isRuntimeServeCommand` check:

```java
public static void main(String[] args) {
    configureAwtForCli();
    if (WechatCommandMain.isWechatCommand(args)) {
        configureLogging();
        int code = WechatCommandMain.run(args);
        if (code != 0) System.exit(code);
        return;
    }
    // NEW: headless -p mode
    if (isHeadlessPrintCommand(args)) {
        configureLogging();
        runHeadlessMode(args);
        return;
    }
    if (isRuntimeServeCommand(args)) {
        // ... existing code unchanged
```

Add `runHeadlessMode` static method:

```java
private static void runHeadlessMode(String[] args) {
    String prompt = extractHeadlessPrompt(args);
    if (prompt.isBlank()) {
        System.err.println("❌ -p: 请提供 prompt，例如 java -jar paicli.jar -p \"帮我...\"");
        System.exit(1);
    }
    PaiCliConfig config = PaiCliConfig.load();
    LlmClient client = LlmClientFactory.createFromConfig(config);
    if (client == null) {
        System.err.println("❌ 错误: 未找到可用的 API Key");
        System.exit(1);
    }
    com.paicli.tool.ToolRegistry registry = new com.paicli.tool.ToolRegistry();
    registry.setProjectPath(Path.of(".").toAbsolutePath().normalize().toString());
    com.paicli.hitl.HitlToolRegistry hitlRegistry =
            new com.paicli.hitl.HitlToolRegistry(new com.paicli.hitl.NonInteractiveHitlHandler(), registry);
    Agent agent = new Agent(client, hitlRegistry);
    try {
        String result = agent.run(prompt);
        if (result != null && !result.isBlank()) {
            System.out.println(result);
        }
    } catch (Exception e) {
        System.err.println("❌ 执行失败: " + e.getMessage());
        System.exit(1);
    }
}
```

Note: `HitlToolRegistry` has a two-arg constructor — check the signature. If only a single-arg constructor exists, pass `registry` differently. The constructor in `HitlToolRegistry` is:

```java
public HitlToolRegistry(HitlHandler hitlHandler) // existing — wraps new ToolRegistry()
```

So use:
```java
com.paicli.hitl.HitlToolRegistry hitlRegistry = new com.paicli.hitl.HitlToolRegistry(
        new com.paicli.hitl.NonInteractiveHitlHandler());
hitlRegistry.setProjectPath(Path.of(".").toAbsolutePath().normalize().toString());
Agent agent = new Agent(client, hitlRegistry);
```

- [ ] **Step 4.5: Run tests**

```
mvn test -Dtest=MainHeadlessModeTest -DskipTests=false
```
Expected: 2 tests pass.

- [ ] **Step 4.6: Run quick regression**

```
mvn test -Pquick
```
Expected: BUILD SUCCESS.

- [ ] **Step 4.7: Commit**

```bash
git add src/main/java/com/paicli/cli/Main.java \
        src/test/java/com/paicli/cli/MainHeadlessModeTest.java
git commit -m "feat(cli): add -p/--print headless one-shot mode"
```

---

## Task 5: Check `HitlToolRegistry` constructor signature

**Files:**
- Read: `src/main/java/com/paicli/hitl/HitlToolRegistry.java`

- [ ] **Step 5.1: Read the constructor**

```
# Just read the file to verify constructor signature before Task 4.4 wiring
```

Read `src/main/java/com/paicli/hitl/HitlToolRegistry.java` and confirm whether it accepts an external `ToolRegistry` or creates its own. Adjust Task 4.4's `runHeadlessMode` accordingly — the goal is `Agent` gets a `HitlToolRegistry` backed by a `NonInteractiveHitlHandler`.

_(This is a read-only verification step — no code to write. Adjust Task 4 if the constructor signature differs.)_

---

## Task 6: `SessionStore` — persist and recover conversation history

**Files:**
- Create: `src/main/java/com/paicli/cli/SessionStore.java`
- Create: `src/test/java/com/paicli/cli/SessionStoreTest.java`

- [ ] **Step 6.1: Write failing tests**

```java
// src/test/java/com/paicli/cli/SessionStoreTest.java
package com.paicli.cli;

import com.paicli.llm.LlmClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SessionStoreTest {

    @TempDir Path tempDir;

    @Test
    void roundTrip_textMessages() throws IOException {
        SessionStore store = new SessionStore(tempDir);
        List<LlmClient.Message> original = List.of(
                LlmClient.Message.system("sys"),
                LlmClient.Message.user("hello"),
                LlmClient.Message.assistant("hi")
        );
        String id = store.save(original);

        List<LlmClient.Message> loaded = store.load(id);
        assertEquals(3, loaded.size());
        assertEquals("system", loaded.get(0).role());
        assertEquals("user", loaded.get(1).role());
        assertEquals("hi", loaded.get(2).content());
    }

    @Test
    void listSessions_returnsMostRecentFirst() throws IOException {
        SessionStore store = new SessionStore(tempDir);
        store.save(List.of(LlmClient.Message.user("first")));
        Thread.sleep(5); // ensure different timestamps
        String secondId = store.save(List.of(LlmClient.Message.user("second")));

        List<SessionStore.SessionInfo> sessions = store.listSessions();
        assertFalse(sessions.isEmpty());
        assertEquals(secondId, sessions.get(0).sessionId());
    }

    @Test
    void loadNonExistentReturnsEmpty() throws IOException {
        SessionStore store = new SessionStore(tempDir);
        List<LlmClient.Message> result = store.load("nonexistent");
        assertTrue(result.isEmpty());
    }

    @Test
    void latestSession_returnsNewest() throws IOException {
        SessionStore store = new SessionStore(tempDir);
        store.save(List.of(LlmClient.Message.user("old")));
        Thread.sleep(5);
        String latestId = store.save(List.of(LlmClient.Message.user("new")));

        SessionStore.SessionInfo latest = store.latestSession().orElseThrow();
        assertEquals(latestId, latest.sessionId());
    }
}
```

- [ ] **Step 6.2: Run to confirm failures**

```
mvn test -Dtest=SessionStoreTest -DskipTests=false
```
Expected: compilation failure.

- [ ] **Step 6.3: Implement `SessionStore`**

```java
// src/main/java/com/paicli/cli/SessionStore.java
package com.paicli.cli;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.paicli.llm.LlmClient;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

/**
 * Persists and restores Agent conversation history.
 *
 * <p>Each session is one JSONL file: {@code session_<timestamp>.jsonl}.
 * Each line is a serialised {@link MessageRecord} (thin DTO wrapping LlmClient.Message fields).
 *
 * <p>Thread safety: save() is called fire-and-forget from the main thread after each run();
 * no concurrent writers expected on a single store instance.
 */
public class SessionStore {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final Path historyDir;

    /** Uses the default directory {@code ~/.paicli/history/}. */
    public static SessionStore createDefault() {
        return new SessionStore(
                Path.of(System.getProperty("user.home"), ".paicli", "history"));
    }

    public SessionStore(Path historyDir) {
        this.historyDir = historyDir;
    }

    /**
     * Serialise and persist messages. Returns the new session ID (file stem).
     */
    public String save(List<LlmClient.Message> messages) throws IOException {
        Files.createDirectories(historyDir);
        String sessionId = "session_" + System.currentTimeMillis();
        Path file = historyDir.resolve(sessionId + ".jsonl");
        try (BufferedWriter w = Files.newBufferedWriter(file,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (LlmClient.Message msg : messages) {
                MAPPER.writeValue(w, MessageRecord.from(msg));
                w.newLine();
            }
        }
        return sessionId;
    }

    /**
     * Load messages from a session file. Returns empty list if file does not exist.
     */
    public List<LlmClient.Message> load(String sessionId) throws IOException {
        Path file = historyDir.resolve(sessionId + ".jsonl");
        if (!Files.exists(file)) return List.of();
        List<LlmClient.Message> result = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(file)) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.isBlank()) continue;
                MessageRecord rec = MAPPER.readValue(line, MessageRecord.class);
                result.add(rec.toMessage());
            }
        }
        return result;
    }

    /** Returns sessions sorted newest-first. */
    public List<SessionInfo> listSessions() throws IOException {
        if (!Files.isDirectory(historyDir)) return List.of();
        List<SessionInfo> sessions = new ArrayList<>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(historyDir, "session_*.jsonl")) {
            for (Path p : ds) {
                String name = p.getFileName().toString();
                String id = name.substring(0, name.length() - ".jsonl".length());
                long lastMod = Files.getLastModifiedTime(p).toMillis();
                sessions.add(new SessionInfo(id, lastMod));
            }
        }
        sessions.sort(Comparator.comparingLong(SessionInfo::lastModified).reversed());
        return sessions;
    }

    /** The most recent session, if any. */
    public Optional<SessionInfo> latestSession() throws IOException {
        return listSessions().stream().findFirst();
    }

    public record SessionInfo(String sessionId, long lastModified) {}

    // DTO that survives Jackson round-trip for the fields we need.
    @JsonIgnoreProperties(ignoreUnknown = true)
    record MessageRecord(
            String role,
            String content,
            String reasoningContent,
            String toolCallId
    ) {
        static MessageRecord from(LlmClient.Message m) {
            return new MessageRecord(m.role(), m.content(), m.reasoningContent(), m.toolCallId());
        }

        LlmClient.Message toMessage() {
            return new LlmClient.Message(role, content, reasoningContent, null, toolCallId);
        }
    }
}
```

- [ ] **Step 6.4: Run tests**

```
mvn test -Dtest=SessionStoreTest -DskipTests=false
```
Expected: 4 tests pass.

- [ ] **Step 6.5: Commit**

```bash
git add src/main/java/com/paicli/cli/SessionStore.java \
        src/test/java/com/paicli/cli/SessionStoreTest.java
git commit -m "feat(cli): add SessionStore for conversation history persistence"
```

---

## Task 7: Wire session save/load into `Agent` and `Main`

**Files:**
- Modify: `src/main/java/com/paicli/agent/Agent.java`
- Modify: `src/main/java/com/paicli/cli/Main.java`
- Create: `src/test/java/com/paicli/agent/AgentSessionImportTest.java`

- [ ] **Step 7.1: Write failing test for `importHistory`**

```java
// src/test/java/com/paicli/agent/AgentSessionImportTest.java
package com.paicli.agent;

import com.paicli.llm.LlmClient;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AgentSessionImportTest {

    /** Minimal stub client. */
    static class StubClient implements LlmClient {
        @Override public ChatResponse chat(List<Message> messages, List<Tool> tools) { return new ChatResponse("hi", null, null, null); }
        @Override public ChatResponse chat(List<Message> messages, List<Tool> tools, StreamListener l) { return chat(messages, tools); }
        @Override public String getModelName() { return "stub"; }
        @Override public String getProviderName() { return "stub"; }
    }

    @Test
    void importHistoryRestoresMessages() {
        Agent agent = new Agent(new StubClient());
        List<LlmClient.Message> toImport = List.of(
                LlmClient.Message.system("old-sys"),
                LlmClient.Message.user("previous task"),
                LlmClient.Message.assistant("done")
        );
        agent.importHistory(toImport);

        List<LlmClient.Message> history = agent.getConversationHistory();
        // system prompt is always rebuilt as [0]; imported system msgs are skipped
        assertEquals("system", history.get(0).role());
        // user + assistant should appear after system
        assertTrue(history.stream().anyMatch(m -> "user".equals(m.role()) && "previous task".equals(m.content())));
        assertTrue(history.stream().anyMatch(m -> "assistant".equals(m.role()) && "done".equals(m.content())));
    }

    @Test
    void importHistorySkipsSystemMessages() {
        Agent agent = new Agent(new StubClient());
        List<LlmClient.Message> toImport = List.of(
                LlmClient.Message.system("ignored"),
                LlmClient.Message.user("hello")
        );
        agent.importHistory(toImport);

        long systemCount = agent.getConversationHistory().stream()
                .filter(m -> "system".equals(m.role())).count();
        assertEquals(1, systemCount, "Should have exactly one system message (rebuilt)");
    }
}
```

- [ ] **Step 7.2: Run to confirm failures**

```
mvn test -Dtest=AgentSessionImportTest -DskipTests=false
```
Expected: compilation failure — `importHistory` not found.

- [ ] **Step 7.3: Add `importHistory` to `Agent`**

In `src/main/java/com/paicli/agent/Agent.java`, add this method after `clearHistory()`:

```java
/**
 * Restore conversation from a persisted session.
 * System messages in the import are skipped — the current system prompt is always rebuilt.
 * Called by Main when --continue / --resume is used.
 */
public void importHistory(List<LlmClient.Message> importedMessages) {
    conversationHistory.clear();
    conversationHistory.add(LlmClient.Message.system(buildSystemPrompt("")));
    for (LlmClient.Message msg : importedMessages) {
        if (!"system".equals(msg.role())) {
            conversationHistory.add(msg);
        }
    }
}
```

- [ ] **Step 7.4: Wire session save after `Agent.run()` in `Main`**

In `Main.main()`, find where `response = runWithCancelSupport(...)` is called (around line 833). After it, add a fire-and-forget save:

```java
String response = runWithCancelSupport(terminal, ui,
        () -> snapshotService.runTurn(snapshotMode, taskInput, runTask::call));
// Session persistence (fire-and-forget)
saveSessionAsync(reactAgent, sessionStore);
```

Add the `sessionStore` field near the top of the try block (after `reactAgent` is created):

```java
SessionStore sessionStore = SessionStore.createDefault();
```

Add the helper method to `Main`:

```java
private static void saveSessionAsync(Agent agent, SessionStore store) {
    Thread t = new Thread(() -> {
        try {
            store.save(agent.getConversationHistory());
        } catch (Exception ignored) {
            // session save is best-effort; never crash the UI
        }
    }, "paicli-session-save");
    t.setDaemon(true);
    t.start();
}
```

- [ ] **Step 7.5: Add `--continue` and `--resume` args to `Main.main()`**

Add detection helpers (same area as `isHeadlessPrintCommand`):

```java
static boolean isContinueCommand(String[] args) {
    if (args == null) return false;
    for (String a : args) if ("--continue".equals(a)) return true;
    return false;
}

static boolean isResumeCommand(String[] args) {
    if (args == null) return false;
    for (String a : args) if ("--resume".equals(a)) return true;
    return false;
}
```

In `main()`, after `reactAgent` is created and before the prompt loop, add:

```java
// Session recovery
SessionStore sessionStore = SessionStore.createDefault();
if (isContinueCommand(args)) {
    try {
        SessionStore.SessionInfo latest = sessionStore.latestSession().orElse(null);
        if (latest != null) {
            List<LlmClient.Message> history = sessionStore.load(latest.sessionId());
            reactAgent.importHistory(history);
            ui.println("📂 已恢复会话: " + latest.sessionId()
                    + "（" + history.size() + " 条消息）\n");
        } else {
            ui.println("📭 没有找到可恢复的会话，从新对话开始\n");
        }
    } catch (Exception e) {
        ui.println("⚠️ 会话恢复失败: " + e.getMessage() + "\n");
    }
}
// --resume: list sessions and let user pick (simplified: pick latest for now, show list)
if (isResumeCommand(args)) {
    try {
        List<SessionStore.SessionInfo> sessions = sessionStore.listSessions();
        if (sessions.isEmpty()) {
            ui.println("📭 没有找到历史会话\n");
        } else {
            ui.println("📋 历史会话（最近 5 个）:");
            int limit = Math.min(5, sessions.size());
            for (int i = 0; i < limit; i++) {
                SessionStore.SessionInfo s = sessions.get(i);
                ui.println("  " + (i + 1) + ". " + s.sessionId());
            }
            ui.println("  自动加载最近一个: " + sessions.get(0).sessionId());
            List<LlmClient.Message> history = sessionStore.load(sessions.get(0).sessionId());
            reactAgent.importHistory(history);
            ui.println("✅ 已恢复\n");
        }
    } catch (Exception e) {
        ui.println("⚠️ 会话恢复失败: " + e.getMessage() + "\n");
    }
}
```

- [ ] **Step 7.6: Run tests**

```
mvn test -Dtest=AgentSessionImportTest,SessionStoreTest -DskipTests=false
```
Expected: all pass.

- [ ] **Step 7.7: Run quick regression**

```
mvn test -Pquick
```
Expected: BUILD SUCCESS.

- [ ] **Step 7.8: Commit**

```bash
git add src/main/java/com/paicli/agent/Agent.java \
        src/main/java/com/paicli/cli/Main.java \
        src/test/java/com/paicli/agent/AgentSessionImportTest.java
git commit -m "feat(session): persist and restore conversation history (--continue/--resume)"
```

---

## Task 8: `PermissionStore` — persistent allow/deny rules

**Files:**
- Create: `src/main/java/com/paicli/hitl/PermissionStore.java`
- Create: `src/test/java/com/paicli/hitl/PermissionStoreTest.java`

- [ ] **Step 8.1: Write failing tests**

```java
// src/test/java/com/paicli/hitl/PermissionStoreTest.java
package com.paicli.hitl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PermissionStoreTest {

    @TempDir Path tempDir;

    private PermissionStore store() {
        return new PermissionStore(tempDir.resolve("settings.json"));
    }

    @Test
    void exactToolNameMatches() throws IOException {
        PermissionStore s = store();
        s.addAllow("write_file");
        assertTrue(s.isAllowed("write_file", "{}"));
        assertFalse(s.isDenied("write_file", "{}"));
    }

    @Test
    void toolWithArgPrefixMatches() throws IOException {
        PermissionStore s = store();
        s.addAllow("execute_command(mvn test)");
        assertTrue(s.isAllowed("execute_command", "{\"command\":\"mvn test -Pquick\"}"));
        assertFalse(s.isAllowed("execute_command", "{\"command\":\"rm -rf /\"}"));
    }

    @Test
    void wildcardToolNameMatches() throws IOException {
        PermissionStore s = store();
        s.addAllow("mcp__chrome-devtools__*");
        assertTrue(s.isAllowed("mcp__chrome-devtools__navigate_page", "{}"));
        assertFalse(s.isAllowed("mcp__filesystem__read_file", "{}"));
    }

    @Test
    void denyRuleBlocks() throws IOException {
        PermissionStore s = store();
        s.addDeny("execute_command(rm *)");
        assertTrue(s.isDenied("execute_command", "{\"command\":\"rm -rf /\"}"));
        assertFalse(s.isDenied("execute_command", "{\"command\":\"mvn test\"}"));
    }

    @Test
    void persistsAndLoadsRoundTrip() throws IOException {
        PermissionStore s1 = store();
        s1.addAllow("write_file");
        s1.addDeny("execute_command(rm *)");
        s1.save();

        PermissionStore s2 = new PermissionStore(tempDir.resolve("settings.json"));
        s2.load();
        assertTrue(s2.isAllowed("write_file", "{}"));
        assertTrue(s2.isDenied("execute_command", "{\"command\":\"rm -rf /\"}"));
    }

    @Test
    void noRuleReturnsNeitherAllowedNorDenied() throws IOException {
        PermissionStore s = store();
        assertFalse(s.isAllowed("execute_command", "{\"command\":\"mvn test\"}"));
        assertFalse(s.isDenied("execute_command", "{\"command\":\"mvn test\"}"));
    }
}
```

- [ ] **Step 8.2: Run to confirm failures**

```
mvn test -Dtest=PermissionStoreTest -DskipTests=false
```
Expected: compilation failure.

- [ ] **Step 8.3: Implement `PermissionStore`**

```java
// src/main/java/com/paicli/hitl/PermissionStore.java
package com.paicli.hitl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads and saves persistent HITL allow/deny rules from {@code ~/.paicli/settings.json}.
 *
 * <p>Rule format (strings in the JSON arrays):
 * <ul>
 *   <li>{@code "write_file"}                  — exact tool name match</li>
 *   <li>{@code "execute_command(mvn test)"}    — tool name + arg-prefix match (checks "command" field)</li>
 *   <li>{@code "mcp__chrome-devtools__*"}      — tool name glob (trailing * only)</li>
 * </ul>
 *
 * Deny rules take precedence over allow rules.
 */
public class PermissionStore {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final Path settingsFile;
    private final List<String> allowRules = new ArrayList<>();
    private final List<String> denyRules = new ArrayList<>();

    public static PermissionStore createDefault() {
        Path f = Path.of(System.getProperty("user.home"), ".paicli", "settings.json");
        PermissionStore store = new PermissionStore(f);
        try { store.load(); } catch (IOException ignored) {}
        return store;
    }

    public PermissionStore(Path settingsFile) {
        this.settingsFile = settingsFile;
    }

    public void load() throws IOException {
        if (!Files.exists(settingsFile)) return;
        Settings s = MAPPER.readValue(settingsFile.toFile(), Settings.class);
        if (s.permissions() != null) {
            if (s.permissions().allow() != null) allowRules.addAll(s.permissions().allow());
            if (s.permissions().deny()  != null) denyRules.addAll(s.permissions().deny());
        }
    }

    public void save() throws IOException {
        Files.createDirectories(settingsFile.getParent());
        Settings s = new Settings(new Permissions(new ArrayList<>(allowRules), new ArrayList<>(denyRules)));
        MAPPER.writerWithDefaultPrettyPrinter().writeValue(settingsFile.toFile(), s);
    }

    public void addAllow(String rule) { allowRules.add(rule); }
    public void addDeny(String rule)  { denyRules.add(rule); }

    /** Returns true if any allow rule matches and no deny rule matches. */
    public boolean isAllowed(String toolName, String argumentsJson) {
        return matchesAny(allowRules, toolName, argumentsJson);
    }

    /** Returns true if any deny rule matches. */
    public boolean isDenied(String toolName, String argumentsJson) {
        return matchesAny(denyRules, toolName, argumentsJson);
    }

    private static boolean matchesAny(List<String> rules, String toolName, String argumentsJson) {
        for (String rule : rules) {
            if (matches(rule, toolName, argumentsJson)) return true;
        }
        return false;
    }

    static boolean matches(String rule, String toolName, String argumentsJson) {
        // Parse rule: "toolPart(argPrefix)" or "toolPart"
        String toolPart;
        String argPrefix = null;
        int parenOpen = rule.indexOf('(');
        if (parenOpen >= 0 && rule.endsWith(")")) {
            toolPart = rule.substring(0, parenOpen);
            argPrefix = rule.substring(parenOpen + 1, rule.length() - 1);
        } else {
            toolPart = rule;
        }

        // Match tool name (support trailing glob *)
        boolean toolMatches;
        if (toolPart.endsWith("*")) {
            toolMatches = toolName.startsWith(toolPart.substring(0, toolPart.length() - 1));
        } else {
            toolMatches = toolName.equals(toolPart);
        }
        if (!toolMatches) return false;

        // Match arg prefix if specified
        if (argPrefix == null) return true;
        // Extract the "command" field (or any string value) and check prefix
        return extractFirstStringValue(argumentsJson).startsWith(argPrefix);
    }

    /**
     * Naively extracts the first string value from a JSON object.
     * Good enough for single-arg tools like execute_command.
     */
    private static String extractFirstStringValue(String json) {
        if (json == null) return "";
        try {
            com.fasterxml.jackson.databind.JsonNode node = MAPPER.readTree(json);
            for (com.fasterxml.jackson.databind.JsonNode v : node) {
                if (v.isTextual()) return v.asText();
            }
        } catch (Exception ignored) {}
        return "";
    }

    // Jackson DTOs
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Settings(Permissions permissions) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Permissions(List<String> allow, List<String> deny) {}
}
```

- [ ] **Step 8.4: Run tests**

```
mvn test -Dtest=PermissionStoreTest -DskipTests=false
```
Expected: all 6 tests pass.

- [ ] **Step 8.5: Commit**

```bash
git add src/main/java/com/paicli/hitl/PermissionStore.java \
        src/test/java/com/paicli/hitl/PermissionStoreTest.java
git commit -m "feat(hitl): add PermissionStore for persistent allow/deny rules"
```

---

## Task 9: Wire `PermissionStore` into `SwitchableHitlHandler` and `TerminalHitlHandler`

**Files:**
- Modify: `src/main/java/com/paicli/hitl/SwitchableHitlHandler.java`
- Modify: `src/main/java/com/paicli/hitl/TerminalHitlHandler.java`
- Modify: `src/main/java/com/paicli/cli/Main.java`
- Modify: `src/test/java/com/paicli/hitl/SwitchableHitlHandlerTest.java`

- [ ] **Step 9.1: Write failing tests for `SwitchableHitlHandler` with rules**

Add to `src/test/java/com/paicli/hitl/SwitchableHitlHandlerTest.java`:

```java
@Test
void persistentAllowSkipsDialog() throws IOException {
    @TempDir Path tempDir = // use JUnit @TempDir in the class
    PermissionStore store = new PermissionStore(tempDir.resolve("settings.json"));
    store.addAllow("write_file");

    // delegate would throw if called
    HitlHandler neverCalled = new HitlHandler() {
        @Override public ApprovalResult requestApproval(ApprovalRequest req) {
            throw new AssertionError("Should not reach delegate");
        }
        @Override public boolean isEnabled() { return true; }
        @Override public void setEnabled(boolean e) {}
    };

    SwitchableHitlHandler h = new SwitchableHitlHandler(neverCalled, store);
    ApprovalRequest req = ApprovalRequest.of("write_file", "{\"path\":\"x.txt\",\"content\":\"hi\"}", null);
    assertTrue(h.requestApproval(req).isApproved());
}
```

Note: the existing `SwitchableHitlHandlerTest` uses `@TempDir` at field level if needed — look at existing test structure.

- [ ] **Step 9.2: Add `PermissionStore` injection to `SwitchableHitlHandler`**

In `SwitchableHitlHandler.java`, add a field and constructor overload:

```java
private final PermissionStore permissionStore;

public SwitchableHitlHandler(HitlHandler delegate) {
    this(delegate, PermissionStore.createDefault());
}

public SwitchableHitlHandler(HitlHandler delegate, PermissionStore permissionStore) {
    this.delegate = Objects.requireNonNull(delegate, "delegate");
    this.permissionStore = permissionStore != null ? permissionStore : new PermissionStore(Path.of("/dev/null"));
}
```

Override `requestApproval` to check rules first:

```java
@Override
public ApprovalResult requestApproval(ApprovalRequest request) {
    if (permissionStore.isDenied(request.toolName(), request.arguments())) {
        return ApprovalResult.reject("永久拒绝规则命中: " + request.toolName());
    }
    if (permissionStore.isAllowed(request.toolName(), request.arguments())) {
        return ApprovalResult.approve();
    }
    return delegate.requestApproval(request);
}
```

- [ ] **Step 9.3: Add `[A] 永久允许 / [D] 永久拒绝` to `TerminalHitlHandler`**

In `TerminalHitlHandler.promptUntilDecision()`, the prompt line currently shows:
```
请选择操作：[y/Enter] 批准  [a] 全部放行  [n] 拒绝  [s] 跳过  [m] 修改参数
```

Change to also show `[A]` and `[D]` options (uppercase to distinguish from `[a]` session-wide):
```
请选择操作：[y/Enter] 批准  [a] 全部放行  [A] 永久允许  [n] 拒绝  [D] 永久拒绝  [s] 跳过  [m] 修改参数
```

Add cases in the switch:
```java
case "A" -> {
    if (permissionStore != null) {
        permissionStore.addAllow(request.toolName());
        try { permissionStore.save(); } catch (Exception ignored) {}
    }
    out.println("  已永久允许 " + request.toolName());
    return ApprovalResult.approve();
}
case "D" -> {
    if (permissionStore != null) {
        permissionStore.addDeny(request.toolName());
        try { permissionStore.save(); } catch (Exception ignored) {}
    }
    out.println("  已永久拒绝 " + request.toolName());
    return ApprovalResult.reject("用户永久拒绝");
}
```

`TerminalHitlHandler` needs a `PermissionStore` field. Add constructor overloads:

```java
private final PermissionStore permissionStore;

public TerminalHitlHandler(boolean enabled) {
    this(enabled,
            new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
            System.out,
            null);
}

TerminalHitlHandler(boolean enabled, BufferedReader in, PrintStream out) {
    this(enabled, in, out, null);
}

TerminalHitlHandler(boolean enabled, BufferedReader in, PrintStream out, PermissionStore permissionStore) {
    this.enabled = enabled;
    this.in = in;
    this.out = out;
    this.permissionStore = permissionStore;
}
```

- [ ] **Step 9.4: Wire `PermissionStore` in `Main.main()`**

Find where `TerminalHitlHandler` and `SwitchableHitlHandler` are constructed:

```java
TerminalHitlHandler terminalHitlHandler = new TerminalHitlHandler(false);
SwitchableHitlHandler hitlHandler = new SwitchableHitlHandler(terminalHitlHandler);
```

Change to:

```java
PermissionStore permissionStore = PermissionStore.createDefault();
TerminalHitlHandler terminalHitlHandler = new TerminalHitlHandler(false,
        new java.io.BufferedReader(new java.io.InputStreamReader(System.in, java.nio.charset.StandardCharsets.UTF_8)),
        System.out,
        permissionStore);
SwitchableHitlHandler hitlHandler = new SwitchableHitlHandler(terminalHitlHandler, permissionStore);
```

- [ ] **Step 9.5: Run tests**

```
mvn test -Dtest=SwitchableHitlHandlerTest,TerminalHitlHandlerTest,PermissionStoreTest -DskipTests=false
```
Expected: all pass.

- [ ] **Step 9.6: Run full regression**

```
mvn test -Pquick
```
Expected: BUILD SUCCESS.

- [ ] **Step 9.7: Commit**

```bash
git add src/main/java/com/paicli/hitl/SwitchableHitlHandler.java \
        src/main/java/com/paicli/hitl/TerminalHitlHandler.java \
        src/main/java/com/paicli/cli/Main.java \
        src/test/java/com/paicli/hitl/SwitchableHitlHandlerTest.java
git commit -m "feat(hitl): wire PermissionStore into HITL flow with [A]/[D] persistent rules"
```

---

## Task 10: Update prompt and docs

**Files:**
- Modify: `src/main/resources/prompts/base.md`
- Modify: `AGENTS.md`

- [ ] **Step 10.1: Update `base.md` to prefer `edit_file`**

Find the section describing file tools in `src/main/resources/prompts/base.md`. Add after the tool listing:

```markdown
## 文件编辑策略
- 修改**已存在**的文件：优先用 `edit_file`（精确替换，省 token，不会误改未触及代码）
- 新建文件 / 需要整体重写：用 `write_file`
- `edit_file` 的 `old_string` 必须在文件中唯一，不唯一时扩展上下文或用 `occurrence=-1` 替换全部
```

- [ ] **Step 10.2: Update `AGENTS.md` tool list and command reference**

In `AGENTS.md`, find the line:

```
核心内置工具 11 个：`read_file` / `write_file` / `list_dir` / ...
```

Change `11 个` to `12 个` and add `edit_file` after `write_file`.

Also add to the "常用命令" section:

```bash
java -jar target/paicli-1.0-SNAPSHOT.jar -p "帮我..."     # 无头一次性模式
java -jar target/paicli-1.0-SNAPSHOT.jar --continue       # 恢复最近会话
java -jar target/paicli-1.0-SNAPSHOT.jar --resume         # 列出并恢复最近会话
```

- [ ] **Step 10.3: Commit docs**

```bash
git add src/main/resources/prompts/base.md AGENTS.md
git commit -m "docs: update base prompt and AGENTS.md for edit_file, -p, --continue"
```

---

## Task 11: Full regression

- [ ] **Step 11.1: Run all tests**

```
mvn test -DskipTests=false
```
Expected: BUILD SUCCESS, no failures.

- [ ] **Step 11.2: Build jar**

```
mvn clean package
```
Expected: BUILD SUCCESS, `target/paicli-1.0-SNAPSHOT.jar` created.

- [ ] **Step 11.3: Smoke-test edit_file tool**

```bash
echo "hello world" > /tmp/test_edit.txt
java -jar target/paicli-1.0-SNAPSHOT.jar -p \
  "用 edit_file 把 /tmp/test_edit.txt 里的 world 换成 java"
cat /tmp/test_edit.txt
```
Expected: file contains `hello java`.

- [ ] **Step 11.4: Commit final state**

```bash
git add -A
git commit -m "feat(phase24): edit_file + session recovery + headless -p + permission persistence"
```
