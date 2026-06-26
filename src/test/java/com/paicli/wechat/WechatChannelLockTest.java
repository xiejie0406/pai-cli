package com.paicli.wechat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class WechatChannelLockTest {
    @TempDir
    Path tempDir;
    private String previous;

    @BeforeEach
    void setUp() {
        previous = System.getProperty("paicli.wechat.dir");
        System.setProperty("paicli.wechat.dir", tempDir.toString());
    }

    @AfterEach
    void tearDown() {
        if (previous == null) {
            System.clearProperty("paicli.wechat.dir");
        } else {
            System.setProperty("paicli.wechat.dir", previous);
        }
    }

    @Test
    void secondAcquireFailsWhileFirstHeld() {
        WechatChannelLock first = WechatChannelLock.tryAcquire();
        assertNotNull(first, "首个进程应抢到锁");
        try {
            assertNull(WechatChannelLock.tryAcquire(), "锁被占用时第二次应失败");
        } finally {
            first.release();
        }
    }

    @Test
    void acquireSucceedsAfterRelease() {
        WechatChannelLock first = WechatChannelLock.tryAcquire();
        assertNotNull(first);
        first.release();

        WechatChannelLock second = WechatChannelLock.tryAcquire();
        assertNotNull(second, "释放后应能重新获取");
        second.release();
    }

    @Test
    void closeReleasesLock() {
        try (WechatChannelLock lock = WechatChannelLock.tryAcquire()) {
            assertNotNull(lock);
        }
        WechatChannelLock again = WechatChannelLock.tryAcquire();
        assertNotNull(again, "try-with-resources 关闭后锁应已释放");
        again.release();
    }
}
