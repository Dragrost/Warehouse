package com.example.ware;

import com.example.ware.dto.CreateBatchRequest;
import com.example.ware.exception.ConflictException;
import com.example.ware.model.Batch;
import com.example.ware.repository.InMemoryBatchRepositoryImpl;
import com.example.ware.service.WarehouseService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static com.example.ware.model.BatchStatus.EXPIRED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConcurrencyTest {

    private static final int INITIAL_QUANTITY = 1000;
    private static final int THREADS = 50;
    private static final int SELLS_PER_THREAD = 100;

    @Test
    void concurrentSellsDoNotLoseUpdates() throws InterruptedException {
        WarehouseService service = new WarehouseService(new InMemoryBatchRepositoryImpl());
        Batch batch = service.createBatch(new CreateBatchRequest("milk", INITIAL_QUANTITY));
        long batchId = batch.getId();

        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        CountDownLatch startGun = new CountDownLatch(1);
        AtomicInteger successfulSells = new AtomicInteger();
        AtomicInteger conflicts = new AtomicInteger();
        List<Throwable> unexpected = new ArrayList<>();

        for (int t = 0; t < THREADS; t++) {
            pool.submit(() -> {
                try {
                    startGun.await();
                    for (int i = 0; i < SELLS_PER_THREAD; i++) {
                        try {
                            service.sell(batchId, 1);
                            successfulSells.incrementAndGet();
                        } catch (ConflictException e) {
                            conflicts.incrementAndGet();
                        }
                    }
                } catch (Throwable e) {
                    synchronized (unexpected) {
                        unexpected.add(e);
                    }
                }
            });
        }

        startGun.countDown();
        pool.shutdown();
        assertTrue(pool.awaitTermination(60, TimeUnit.SECONDS), "потоки не завершились вовремя");
        assertTrue(unexpected.isEmpty(), "неожиданные ошибки в потоках: " + unexpected);

        int finalQuantity = service.getBatch(batchId).getQuantity();
        System.out.printf("Поступило: %d, продано успешно: %d, отказов (409): %d, остаток: %d%n",
                INITIAL_QUANTITY, successfulSells.get(), conflicts.get(), finalQuantity);

        assertEquals(INITIAL_QUANTITY, successfulSells.get() + finalQuantity,
                "потеряны продажи: продано + остаток != поступившему");
        assertTrue(finalQuantity >= 0, "остаток ушёл в минус: " + finalQuantity);
    }

    @Test
    void sellsRacingWithExpirationKeepInvariants() throws InterruptedException {
        int hugeQuantity = 100_000_000;
        WarehouseService service = new WarehouseService(new InMemoryBatchRepositoryImpl());
        Batch batch = service.createBatch(new CreateBatchRequest("yogurt", hugeQuantity, 1L));
        long batchId = batch.getId();

        int sellers = 20;
        ExecutorService pool = Executors.newFixedThreadPool(sellers + 1);
        CountDownLatch startGun = new CountDownLatch(1);
        AtomicBoolean stop = new AtomicBoolean(false);
        AtomicInteger successfulSells = new AtomicInteger();
        List<Throwable> unexpected = new ArrayList<>();

        for (int t = 0; t < sellers; t++) {
            pool.submit(() -> {
                try {
                    startGun.await();
                    while (!stop.get()) {
                        try {
                            service.sell(batchId, 1);
                            successfulSells.incrementAndGet();
                        } catch (ConflictException e) {
                            // срок истёк / партия списана / товар кончился
                        }
                    }
                } catch (Throwable e) {
                    synchronized (unexpected) {
                        unexpected.add(e);
                    }
                }
            });
        }

        pool.submit(() -> {
            try {
                startGun.await();
                while (!stop.get()) {
                    service.expireOutdated();
                    Thread.sleep(20);
                }
            } catch (Throwable e) {
                synchronized (unexpected) {
                    unexpected.add(e);
                }
            }
        });

        startGun.countDown();
        Thread.sleep(2500);
        stop.set(true);
        pool.shutdown();
        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS), "потоки не завершились вовремя");
        assertTrue(unexpected.isEmpty(), "неожиданные ошибки в потоках: " + unexpected);

        Batch fin = service.getBatch(batchId);
        System.out.printf("Продано до списания: %d, итог: status=%s, quantity=%d%n",
                successfulSells.get(), fin.getStatus(), fin.getQuantity());

        assertTrue(successfulSells.get() <= hugeQuantity,
                "продано больше, чем поступило: " + successfulSells.get());
        assertEquals(EXPIRED, fin.getStatus(), "партия с истёкшим ttl не списана");
        assertEquals(0, fin.getQuantity(), "партия просрочена, но остаток > 0");
    }
}
