package org.labs.services;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class BlockedDeveloperFeedingService {

    private final Map<Integer, Long> eatenByDev = new ConcurrentHashMap<>();

    private final Semaphore waiters;
    private final Semaphore developerSlots;
    private final Lock[] spoons;
    private final Thread[] developers;
    private final AtomicLong bowlCount;
    private final CountDownLatch ready;
    private final CountDownLatch flagForStart = new CountDownLatch(1);

    public BlockedDeveloperFeedingService(int developerCount, int waitersCount, long bowlCount) {
        this.ready = new CountDownLatch(developerCount);
        this.waiters = new Semaphore(waitersCount, true);
        this.developerSlots = new Semaphore(developerCount - 1, true);
        this.spoons = new Lock[developerCount];
        Arrays.setAll(spoons, i -> new ReentrantLock(true));
        this.developers = new Thread[developerCount];
        Arrays.setAll(developers, i -> new Thread(() -> {
            try {
                eatenByDev.put(i + 1, 0L);
                ready.countDown();
                flagForStart.await();
                tryEat(i + 1);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }));
        this.bowlCount = new AtomicLong(bowlCount);
    }


    public Map<Integer, Long> startLunch() throws InterruptedException {
        for (Thread thread : developers) {
            thread.start();
        }
        ready.await();
        flagForStart.countDown();
        for (Thread developer : developers) {
            developer.join();
        }

        System.out.printf("Eaten stats: %s%n", eatenByDev);
        return Map.copyOf(eatenByDev);
    }

    private void tryEat(int developerNumber) throws InterruptedException {
        while (askWaiter()) {
            developerSlots.acquire();
            Lock leftSpoon = spoons[developerNumber - 1];
            Lock rightSpoon = spoons[developerNumber < spoons.length ? developerNumber : 0];
            leftSpoon.lock();
            rightSpoon.lock();
            eatenByDev.put(developerNumber, eatenByDev.get(developerNumber) + 1);
            leftSpoon.unlock();
            rightSpoon.unlock();
            developerSlots.release();
        }
    }

    private boolean askWaiter() throws InterruptedException {
        waiters.acquire();
        try {
            return bowlCount.decrementAndGet() >= 0;
        } finally {
            waiters.release();
        }
    }
}
