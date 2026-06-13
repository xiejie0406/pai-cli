package com.paicli.cli;

import org.jline.keymap.BindingReader;
import org.jline.keymap.KeyMap;
import org.jline.reader.LineReader;
import org.jline.terminal.Terminal;
import org.jline.utils.AttributedString;
import org.jline.utils.AttributedStringBuilder;
import org.jline.utils.AttributedStyle;
import org.jline.utils.InfoCmp.Capability;

import java.io.PrintWriter;
import java.util.List;

/**
 * 斜杠命令弹出菜单。
 *
 * <p>在 ANSI 终端下用纯控制码自绘菜单：
 * <ul>
 *   <li>上下键移动选中项（高亮显示）</li>
 *   <li>回车确认，把选中命令写入 JLine buffer</li>
 *   <li>Esc / Ctrl-C 取消，恢复原始输入</li>
 *   <li>任意字符键：追加到过滤前缀，实时缩小候选列表</li>
 *   <li>Backspace：删除过滤前缀最后一个字符</li>
 *   <li>dumb 终端下静默降级，什么都不做（保留 Tab 补全兜底）</li>
 * </ul>
 */
final class SlashCommandMenu {

    /** 每次最多显示多少条候选（避免菜单过长撑满屏幕） */
    private static final int MAX_VISIBLE = 10;

    private final LineReader lineReader;
    private final Terminal terminal;

    SlashCommandMenu(LineReader lineReader) {
        this.lineReader = lineReader;
        this.terminal = lineReader.getTerminal();
    }

    /**
     * 弹出菜单，让用户选择一条斜杠命令。
     *
     * @param initialPrefix 当前 buffer 内容（以 "/" 开头），用作初始过滤前缀
     * @return 用户选中的命令字符串，或 null 表示取消
     */
    String show(String initialPrefix) {
        // dumb 终端不渲染，直接返回 null（让 JLine 自带 Tab 补全兜底）
        if (isDumb()) {
            return null;
        }

        String filter = initialPrefix == null ? "/" : initialPrefix;
        List<Main.SlashCommandHint> all = Main.slashCommandHints();
        List<Main.SlashCommandHint> visible = filtered(all, filter);
        if (visible.isEmpty()) {
            return null;
        }

        int selected = 0;
        // 计算菜单起始行（输入行下方）
        int menuLines = Math.min(visible.size(), MAX_VISIBLE);

        printMenu(visible, selected, filter, menuLines);

        BindingReader bindingReader = new BindingReader(terminal.reader());
        KeyMap<String> keys = buildKeyMap();

        try {
            while (true) {
                String binding = bindingReader.readBinding(keys, null, true);
                if (binding == null) {
                    // 读到未知输入，当作普通字符追加到 filter
                    String lastBinding = bindingReader.getLastBinding();
                    if (lastBinding != null && !lastBinding.isEmpty()) {
                        char c = lastBinding.charAt(0);
                        if (c >= 32) { // 可打印字符
                            filter = filter + c;
                            visible = filtered(all, filter);
                            selected = 0;
                        }
                    }
                } else {
                    switch (binding) {
                        case "UP" -> selected = (selected - 1 + visible.size()) % Math.max(1, visible.size());
                        case "DOWN" -> selected = (selected + 1) % Math.max(1, visible.size());
                        case "ACCEPT" -> {
                            clearMenu(menuLines);
                            if (visible.isEmpty()) return null;
                            return visible.get(selected).insertText();
                        }
                        case "CANCEL" -> {
                            clearMenu(menuLines);
                            return null;
                        }
                        case "BACKSPACE" -> {
                            if (filter.length() > 1) {
                                filter = filter.substring(0, filter.length() - 1);
                            } else {
                                // filter 已经只剩 "/"，再退格就取消
                                clearMenu(menuLines);
                                return null;
                            }
                            visible = filtered(all, filter);
                            selected = 0;
                        }
                        default -> {
                            // 单字符追加
                            if (binding.length() == 1 && binding.charAt(0) >= 32) {
                                filter = filter + binding;
                                visible = filtered(all, filter);
                                selected = 0;
                            }
                        }
                    }
                }
                // 重绘菜单
                menuLines = Math.min(Math.max(visible.size(), 1), MAX_VISIBLE);
                printMenu(visible, selected, filter, menuLines);
            }
        } catch (Exception e) {
            clearMenu(menuLines);
            return null;
        }
    }

    // ── 私有辅助 ────────────────────────────────────────────────────────────

    private boolean isDumb() {
        String type = terminal.getType();
        return "dumb".equalsIgnoreCase(type) || "dumb-color".equalsIgnoreCase(type);
    }

    /** 根据前缀过滤候选，只保留顶层命令（insertText 不含空格，即不是子命令变体） */
    private static List<Main.SlashCommandHint> filtered(List<Main.SlashCommandHint> all, String prefix) {
        String p = prefix.toLowerCase();
        return all.stream()
                .filter(h -> h.insertText().toLowerCase().startsWith(p))
                // 只显示顶层（如 /model 不重复显示 /model glm-5.1 等变体）
                .filter(h -> {
                    String text = h.insertText().trim();
                    // 去掉末尾空格后没有内部空格 → 顶层命令
                    return !text.substring(1).contains(" ");
                })
                .distinct()
                .limit(MAX_VISIBLE)
                .toList();
    }

    /** 在当前光标下方绘制菜单，不移动输入行 */
    private void printMenu(List<Main.SlashCommandHint> items, int selected,
                           String filter, int prevLines) {
        PrintWriter out = terminal.writer();
        int termWidth = Math.max(40, terminal.getWidth());

        // 先把之前绘制的行清掉
        // 向下移动一行到菜单区，然后逐行清除
        out.print("\r\n"); // 到菜单第一行
        for (int i = 0; i < prevLines; i++) {
            terminal.puts(Capability.clr_eol);
            if (i < prevLines - 1) out.print("\r\n");
        }
        // 回到输入行（向上 prevLines 行）
        for (int i = 0; i < prevLines; i++) {
            terminal.puts(Capability.cursor_up);
        }

        if (items.isEmpty()) {
            // 没有候选：显示一行提示
            out.print("\r\n");
            terminal.puts(Capability.clr_eol);
            AttributedString hint = new AttributedStringBuilder()
                    .style(AttributedStyle.DEFAULT.foreground(AttributedStyle.RED))
                    .append("  无匹配命令")
                    .style(AttributedStyle.DEFAULT)
                    .toAttributedString();
            out.print(hint.toAnsi(terminal));
            terminal.puts(Capability.cursor_up);
            out.flush();
            return;
        }

        // 绘制候选行
        out.print("\r\n");
        int count = Math.min(items.size(), MAX_VISIBLE);
        for (int i = 0; i < count; i++) {
            terminal.puts(Capability.clr_eol);
            Main.SlashCommandHint hint = items.get(i);
            AttributedStringBuilder sb = new AttributedStringBuilder();
            if (i == selected) {
                sb.style(AttributedStyle.DEFAULT.inverse());
            } else {
                sb.style(AttributedStyle.DEFAULT);
            }
            // 命令名
            String cmd = hint.display() != null ? hint.display() : hint.insertText().trim();
            sb.append("  ").append(cmd);
            // 描述（灰色，截断到终端宽度）
            sb.style(i == selected
                    ? AttributedStyle.DEFAULT.inverse().faint()
                    : AttributedStyle.DEFAULT.foreground(AttributedStyle.WHITE).faint());
            String desc = hint.description() != null ? "  " + hint.description() : "";
            int available = termWidth - cmd.length() - 4;
            if (desc.length() > available && available > 3) {
                desc = desc.substring(0, available - 1) + "…";
            }
            sb.append(desc);
            sb.style(AttributedStyle.DEFAULT);
            out.print(sb.toAttributedString().toAnsi(terminal));

            if (i < count - 1) out.print("\r\n");
        }

        // 回到输入行
        for (int i = 0; i < count; i++) {
            terminal.puts(Capability.cursor_up);
        }
        // 重绘输入行（光标移到行首，清行，重新输出提示符 + filter）
        out.print("\r");
        terminal.puts(Capability.clr_eol);
        out.print("> " + filter);
        out.flush();
    }

    /** 清除菜单区域，光标回到输入行 */
    private void clearMenu(int menuLines) {
        PrintWriter out = terminal.writer();
        out.print("\r\n");
        for (int i = 0; i < menuLines; i++) {
            terminal.puts(Capability.clr_eol);
            if (i < menuLines - 1) out.print("\r\n");
        }
        for (int i = 0; i < menuLines; i++) {
            terminal.puts(Capability.cursor_up);
        }
        out.flush();
    }

    /** 构建按键绑定表 */
    private KeyMap<String> buildKeyMap() {
        KeyMap<String> map = new KeyMap<>();
        // 上下方向键（capability + 常见 VT 序列兜底）
        bindCap(map, "UP", Capability.key_up, "\033[A", "\033OA");
        bindCap(map, "DOWN", Capability.key_down, "\033[B", "\033OB");
        // 确认
        map.bind("ACCEPT", "\r");
        map.bind("ACCEPT", "\n");
        // 取消
        map.bind("CANCEL", "\033");   // Esc
        map.bind("CANCEL", "\003");   // Ctrl-C
        map.bind("CANCEL", "\004");   // Ctrl-D
        // 退格
        bindCap(map, "BACKSPACE", Capability.key_backspace, "\177", "\010");
        return map;
    }

    private void bindCap(KeyMap<String> map, String action, Capability cap, String... fallbacks) {
        try {
            String seq = KeyMap.key(terminal, cap);
            if (seq != null && !seq.isEmpty()) {
                map.bind(action, seq);
            }
        } catch (Exception ignored) {
        }
        for (String fb : fallbacks) {
            map.bind(action, fb);
        }
    }
}
