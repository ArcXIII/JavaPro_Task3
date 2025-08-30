package org.arcsoft;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Slf4j
public class Main {
    public static void main(String[] args) throws InterruptedException {

        final var poolSize = Runtime.getRuntime().availableProcessors();
        var exec = new VeryPrimitiveExecutorService(poolSize, "MyWorker");

        for (int i = 1; i <= 1000; ++i) {
            exec.execute(getTask(i));
        }

        exec.shutdown();

        exec.awaitTermination();

        log.info("Completed.");
    }

    private static Runnable getTask(final int id) {
        return () -> {
            log.info("Task {} started by {}.", id, Thread.currentThread().getName());
            final var timeout = ThreadLocalRandom.current().nextInt(50, 1000);
            try {
                TimeUnit.MILLISECONDS.sleep(timeout);
            } catch (InterruptedException ignored) {
                log.info("Task {} interrupted because sleep call error emerged.", id);
            }
            log.info("Task {} finished after {}ms.", id, timeout);
        };
    }
}
