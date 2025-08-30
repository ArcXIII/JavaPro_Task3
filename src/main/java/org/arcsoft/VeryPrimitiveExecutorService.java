package org.arcsoft;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

@Slf4j
public class VeryPrimitiveExecutorService {

    private final LinkedList<Runnable> taskQueue = new LinkedList<>();
    private final List<Thread> workers = new ArrayList<>();
    private boolean isShutdown = false;

    public VeryPrimitiveExecutorService(int poolSize, String workerNamePrefix) {
        if (poolSize <= 0) {
            throw new IllegalArgumentException("poolSize must be greater than 0");
        }

        for (int i = 0; i < poolSize; ++i) {
            Thread worker = new Thread(new Worker(), workerNamePrefix + "-" + i);
            workers.add(worker);
            worker.start();
        }
    }

    public VeryPrimitiveExecutorService(int poolSize) {
        this(poolSize, "ServiceWorker");
    }

    public synchronized void execute(Runnable task) {
        if (task == null) {
            throw new NullPointerException("Task cannot be null");
        }

        synchronized (taskQueue) {
            if (isShutdown) {
                throw new IllegalStateException("ThreadPool has been shut down");
            }
            taskQueue.addLast(task);
            taskQueue.notifyAll();
        }
    }

    public void shutdown() {
        synchronized (taskQueue) {
            isShutdown = true;
            taskQueue.notifyAll();
        }
    }

    public void awaitTermination() throws InterruptedException {
        for (Thread t : workers) {
            t.join();
        }
    }

    private class Worker implements Runnable {

        @Override
        public void run() {
            while (true) {
                Runnable task;

                synchronized (taskQueue) {
                    while (!isShutdown && taskQueue.isEmpty()) {
                        try {
                            taskQueue.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }

                    if (taskQueue.isEmpty()) {
                        break;
                    }

                    task = taskQueue.removeFirst();
                }

                try {
                    task.run();
                } catch (Exception t) {
                    log.error("Error executing task.", t);
                }
            }
        }
    }
}

