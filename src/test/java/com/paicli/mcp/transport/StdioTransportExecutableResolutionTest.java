package com.paicli.mcp.transport;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 针对 {@link StdioTransport#resolveExecutable(String)} 的纯逻辑测试。
 *
 * <p>核心修复场景：Windows 下 {@code npx} 这类无扩展名命令会被 {@code CreateProcess} 当成
 * {@code npx}/{@code npx.exe} 查找而失败（error=2），解析后应返回 PATH 里真实文件（如 npx.cmd）的绝对路径。
 *
 * <p>仅在 Windows 跑：逻辑本身是 Windows-only，非 Windows 平台一律原样返回。
 */
@EnabledOnOs(OS.WINDOWS)
class StdioTransportExecutableResolutionTest {

    @Test
    void resolvesBareNpxToRealExecutableOnPath() {
        String resolved = StdioTransport.resolveExecutable("npx");
        // 若机器上装了 Node，应解析成绝对路径且文件存在；否则（未装）原样返回 "npx"
        if (!resolved.equals("npx")) {
            File file = new File(resolved);
            assertTrue(file.isAbsolute(), "应解析成绝对路径: " + resolved);
            assertTrue(file.isFile(), "解析出的文件应真实存在: " + resolved);
            assertTrue(resolved.toLowerCase().contains("npx"), "应仍指向 npx: " + resolved);
        }
    }

    @Test
    void leavesCommandWithExtensionUntouched() {
        assertEquals("npx.cmd", StdioTransport.resolveExecutable("npx.cmd"));
        assertEquals("node.exe", StdioTransport.resolveExecutable("node.exe"));
    }

    @Test
    void leavesPathLikeCommandUntouched() {
        assertEquals("C:\\tools\\foo", StdioTransport.resolveExecutable("C:\\tools\\foo"));
        assertEquals("./foo", StdioTransport.resolveExecutable("./foo"));
        assertEquals("dir/bar", StdioTransport.resolveExecutable("dir/bar"));
    }

    @Test
    void returnsOriginalWhenNotFoundOnPath() {
        String missing = "paicli-definitely-not-a-real-binary-xyz";
        assertEquals(missing, StdioTransport.resolveExecutable(missing));
    }

    @Test
    void handlesNullAndBlankGracefully() {
        assertNull(StdioTransport.resolveExecutable(null));
        assertEquals("", StdioTransport.resolveExecutable(""));
        assertEquals("   ", StdioTransport.resolveExecutable("   "));
    }
}
