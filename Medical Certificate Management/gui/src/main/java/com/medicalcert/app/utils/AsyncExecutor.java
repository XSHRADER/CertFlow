package com.medicalcert.app.utils;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

public final class AsyncExecutor {

    private static final AtomicInteger THREAD_COUNTER = new AtomicInteger(1);

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(
            8,
            new ThreadFactory() {
                @Override
                public Thread newThread(Runnable runnable) {
                    Thread thread = new Thread(runnable, "medical-cert-worker-" + THREAD_COUNTER.getAndIncrement());
                    thread.setDaemon(true);
                    return thread;
                }
            }
    );

    private AsyncExecutor() {
    }

    public static ExecutorService getExecutor() {
        return EXECUTOR;
    }

    public static void shutdown() {
        EXECUTOR.shutdownNow();
    }
}
