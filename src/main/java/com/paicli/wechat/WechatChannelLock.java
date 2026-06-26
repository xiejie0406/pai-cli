package com.paicli.wechat;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * 微信通道单实例文件锁：保证「一个微信号只能对应一个正在收消息的 CLI 进程」。
 *
 * <p>同一时间只允许一个进程持有 {@link WechatPaths#lockFile()} 的独占锁；其余进程
 * 抢锁失败后应放弃 long-poll，避免多进程用同一 token 并发 getupdates 互相抢消息
 * （cursor 竞争导致消息丢失 / 行为错乱）。
 *
 * <p>锁随 {@link #release()} 或 JVM 退出（channel 关闭）自动释放，进程崩溃也不会留下死锁。
 */
public final class WechatChannelLock implements AutoCloseable {
    private final FileChannel channel;
    private final FileLock lock;

    private WechatChannelLock(FileChannel channel, FileLock lock) {
        this.channel = channel;
        this.lock = lock;
    }

    /**
     * 尝试获取微信通道独占锁。
     *
     * @return 抢到锁返回持有者；已被其它进程占用返回 {@code null}
     */
    public static WechatChannelLock tryAcquire() {
        Path lockFile = WechatPaths.lockFile();
        try {
            Files.createDirectories(lockFile.getParent());
            FileChannel channel = FileChannel.open(lockFile,
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            FileLock lock;
            try {
                lock = channel.tryLock();
            } catch (OverlappingFileLockException e) {
                // 同一 JVM 内已持有（重复启动），视为占用
                channel.close();
                return null;
            }
            if (lock == null) {
                channel.close();
                return null;
            }
            return new WechatChannelLock(channel, lock);
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    public void close() {
        release();
    }

    public void release() {
        try {
            if (lock != null && lock.isValid()) {
                lock.release();
            }
        } catch (IOException ignored) {
        }
        try {
            channel.close();
        } catch (IOException ignored) {
        }
    }
}
