package com.paicli.cli;

import org.jline.keymap.BindingReader;
import org.jline.keymap.KeyMap;
import org.jline.reader.LineReader;
import org.jline.terminal.Terminal;
import org.jline.utils.InfoCmp.Capability;

import java.io.PrintWriter;
import java.util.List;

/**
 * 斜杠命令弹出菜单。纯 ANSI 自绘，不依赖 JLine capability 检测。
 */
final class SlashCommandMenu {

    private static final int MAX_VISIBLE = 10;
    // 直接用 ANSI 序列，绕过 JLine 的 capability 检测（ConPTY 下经常误报 dumb）
    private static final String CLR_EOL  = "\033[K";
    private static final String CUR_UP   = "\033[A";

    private final Terminal terminal;

    SlashCommandMenu(LineReader lineReader) {
        this.terminal = lineReader.getTerminal();
    }

    /**
     * 弹出菜单。返回选中命令字符串，或 null 表示取消/降级。
     */
    String show(String initialPrefix) {
        if (isDumb()) return null;

        String filter = initialPrefix == null ? "/" : initialPrefix;
        List<Main.SlashCommandHint> all = Main.slashCommandHints();
        List<Main.SlashCommandHint> visible = filtered(all, filter);
        if (visible.isEmpty()) return null;

        int selected = 0;
        int prevCount = printMenu(visible, selected, filter, 0);

        BindingReader bindingReader = new BindingReader(terminal.reader());
        KeyMap<String> keys = buildKeyMap();

        try {
            while (true) {
                String binding = bindingReader.readBinding(keys, null, true);
                boolean changed = false;

                if (binding == null) {
                    // 未匹配任何绑定，忽略
                    continue;
                }
                int sz = Math.max(1, visible.size());
                switch (binding) {
                    case "UP" -> { selected = (selected - 1 + sz) % sz; changed = true; }
                    case "DOWN" -> { selected = (selected + 1) % sz; changed = true; }
                    case "ACCEPT" -> {
                        clearMenu(prevCount);
                        return visible.isEmpty() ? null : visible.get(selected).insertText();
                    }
                    case "CANCEL" -> { clearMenu(prevCount); return null; }
                    case "BACKSPACE" -> {
                        if (filter.length() > 1) {
                            filter = filter.substring(0, filter.length() - 1);
                        } else {
                            clearMenu(prevCount);
                            return null;
                        }
                        visible = filtered(all, filter);
                        selected = 0;
                        changed = true;
                    }
                    case "INSERT" -> {
                        String typed = bindingReader.getLastBinding();
                        if (typed != null && !typed.isEmpty() && typed.charAt(0) >= 32) {
                            filter += typed.charAt(0);
                            visible = filtered(all, filter);
                            selected = 0;
                            changed = true;
                        }
                    }
                    default -> { /* 忽略 */ }
                }
                if (changed) {
                    prevCount = printMenu(visible, selected, filter, prevCount);
                }
            }
        } catch (Exception e) {
            clearMenu(prevCount);
            return null;
        }
    }

    // ── 私有辅助 ────────────────────────────────────────────────────────────

    /**
     * 判断是否为哑终端（非交互环境）。
     * System.console() != null 优先：Windows Terminal / ConPTY 下必定非 null。
     */
    private boolean isDumb() {
        if (System.console() != null) return false;   // 明确是交互终端
        String term = System.getenv("TERM");
        if ("dumb".equalsIgnoreCase(term)) return true;
        String type = terminal.getType();
        return "dumb".equalsIgnoreCase(type) || "dumb-color".equalsIgnoreCase(type);
    }

    private static List<Main.SlashCommandHint> filtered(List<Main.SlashCommandHint> all, String prefix) {
        String p = prefix.toLowerCase();
        return all.stream()
                .filter(h -> h.insertText().toLowerCase().startsWith(p))
                .filter(h -> !h.insertText().trim().substring(1).contains(" "))
                .distinct()
                .limit(MAX_VISIBLE)
                .toList();
    }

    /**
     * 绘制（或重绘）菜单。
     * 光标从输入行出发，向下画 max(prevCount, newCount) 行，再回到输入行。
     *
     * @param prevCount 上次绘制的行数（用于清除多余旧行）
     * @return 本次绘制的行数
     */
    private int printMenu(List<Main.SlashCommandHint> items, int selected,
                          String filter, int prevCount) {
        PrintWriter out = terminal.writer();
        int termWidth = Math.max(40, terminal.getWidth());
        int newCount  = Math.min(Math.max(items.size(), 1), MAX_VISIBLE);
        int lines     = Math.max(prevCount, newCount);

        // 向下移动到菜单区第一行，然后逐行清除 + 绘制
        out.print("\r\n");
        for (int i = 0; i < lines; i++) {
            out.print(CLR_EOL);
            if (i < newCount) {
                if (i < items.size()) {
                    drawItem(out, items.get(i), i == selected, termWidth);
                }
            }
            if (i < lines - 1) out.print("\r\n");
        }

        // 回到输入行（共向下了 lines 行）
        for (int i = 0; i < lines; i++) out.print(CUR_UP);

        // 重绘输入行（展示当前 filter；JLine REDRAW_LINE 之前的临时显示）
        out.print("\r" + CLR_EOL + "* " + filter);
        out.flush();
        return newCount;
    }

    private void drawItem(PrintWriter out, Main.SlashCommandHint hint,
                          boolean selected, int termWidth) {
        String cmd  = hint.display()      != null ? hint.display()      : hint.insertText().trim();
        String desc = hint.description()  != null ? hint.description()  : "";
        int available = termWidth - cmd.length() - 6;
        if (desc.length() > available && available > 3) {
            desc = desc.substring(0, available - 1) + "…";
        }
        if (selected) {
            out.print("\033[7m  " + cmd + "  \033[27m\033[2m" + desc + "\033[0m");
        } else {
            out.print("  " + cmd + "  \033[90m" + desc + "\033[0m");
        }
    }

    /** 清除菜单区域，光标回到输入行 */
    private void clearMenu(int prevCount) {
        if (prevCount <= 0) return;
        PrintWriter out = terminal.writer();
        out.print("\r\n");
        for (int i = 0; i < prevCount; i++) {
            out.print(CLR_EOL);
            if (i < prevCount - 1) out.print("\r\n");
        }
        for (int i = 0; i < prevCount; i++) out.print(CUR_UP);
        out.print("\r" + CLR_EOL);   // 清输入行，JLine REDRAW_LINE 会重绘
        out.flush();
    }

    private KeyMap<String> buildKeyMap() {
        KeyMap<String> map = new KeyMap<>();
        // 先把所有可打印 ASCII 绑成 INSERT（过滤输入），方向键/控制键再覆盖
        map.bind("INSERT", KeyMap.range(" -~"));
        // 硬编码常见序列兜底（ConPTY 下 capability 可能返回 null）
        map.bind("UP",        "\033[A", "\033OA");
        map.bind("DOWN",      "\033[B", "\033OB");
        map.bind("ACCEPT",    "\r", "\n");
        map.bind("CANCEL",    "\033", "\003", "\004");
        map.bind("BACKSPACE", "\177", "\010");
        // 额外用 capability 补充（若 terminal 知道则加入）
        bindCap(map, "UP",        Capability.key_up);
        bindCap(map, "DOWN",      Capability.key_down);
        bindCap(map, "BACKSPACE", Capability.key_backspace);
        return map;
    }

    private void bindCap(KeyMap<String> map, String action, Capability cap) {
        try {
            String seq = KeyMap.key(terminal, cap);
            if (seq != null && !seq.isEmpty()) map.bind(action, seq);
        } catch (Exception ignored) {}
    }
}
