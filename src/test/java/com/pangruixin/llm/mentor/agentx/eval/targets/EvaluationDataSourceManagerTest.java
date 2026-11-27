package com.pangruixin.llm.mentor.agentx.eval.targets;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class EvaluationDataSourceManagerTest {

    @Test
    void reusesOnePoolForTheSameRegisteredTarget() {
        EvaluationTarget target = formula1Target();
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.of(List.of(target));
        EvaluationExecutionContext context = EvaluationExecutionContext.of(target);
        HikariDataSource pool = mock(HikariDataSource.class);
        AtomicInteger opens = new AtomicInteger();
        EvaluationDataSourceManager manager = new EvaluationDataSourceManager(
                registry, opened -> {
                    opens.incrementAndGet();
                    return pool;
                });

        try {
            DataSource first = manager.acquire(context);
            DataSource second = manager.acquire(context);

            assertSame(first, second);
            assertEquals(1, opens.get());
            assertEquals(1, manager.openPoolCount());
        } finally {
            manager.close();
        }

        verify(pool).close();
    }

    @Test
    void keepsDifferentTargetsInDifferentPools() {
        EvaluationTarget first = formula1Target();
        EvaluationTarget second = syntheticTarget("test_b");
        EvaluationTargetRegistry registry =
                EvaluationTargetRegistry.of(List.of(first, second));
        HikariDataSource firstPool = mock(HikariDataSource.class);
        HikariDataSource secondPool = mock(HikariDataSource.class);
        EvaluationDataSourceManager manager = new EvaluationDataSourceManager(
                registry, target -> target.targetId().equals(first.targetId())
                        ? firstPool : secondPool);

        try {
            DataSource firstDataSource =
                    manager.acquire(EvaluationExecutionContext.of(first));
            DataSource secondDataSource =
                    manager.acquire(EvaluationExecutionContext.of(second));

            assertSame(firstPool, firstDataSource);
            assertSame(secondPool, secondDataSource);
            assertNotSame(firstDataSource, secondDataSource);
            assertEquals(2, manager.openPoolCount());
        } finally {
            manager.close();
        }

        verify(firstPool).close();
        verify(secondPool).close();
    }

    @Test
    void rejectsForgedContextBeforeOpeningAPool() {
        EvaluationTarget registered = formula1Target();
        EvaluationTarget forged = new EvaluationTarget(
                registered.targetId(),
                registered.dbId(),
                "forged-profile",
                registered.jdbcUrl(),
                registered.username(),
                registered.passwordFile(),
                registered.expectedDatabase(),
                registered.expectedHost(),
                registered.expectedPort(),
                registered.schema());
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.of(List.of(registered));
        AtomicInteger opens = new AtomicInteger();
        EvaluationDataSourceManager manager = new EvaluationDataSourceManager(
                registry, target -> {
                    opens.incrementAndGet();
                    return mock(HikariDataSource.class);
                });

        assertThrows(IllegalArgumentException.class,
                () -> manager.acquire(EvaluationExecutionContext.of(forged)));
        assertEquals(0, opens.get());
    }

    @Test
    void rejectsUnknownTargetBeforeOpeningAPool() {
        EvaluationTarget registered = formula1Target();
        EvaluationTarget unknown = syntheticTarget("unregistered");
        AtomicInteger opens = new AtomicInteger();
        EvaluationDataSourceManager manager = new EvaluationDataSourceManager(
                EvaluationTargetRegistry.of(List.of(registered)),
                target -> {
                    opens.incrementAndGet();
                    return mock(HikariDataSource.class);
                });

        assertThrows(IllegalArgumentException.class,
                () -> manager.acquire(EvaluationExecutionContext.of(unknown)));
        assertEquals(0, opens.get());
    }

    @Test
    void closesOnlyTheRequestedPoolAndAllowsReopen() {
        EvaluationTarget first = formula1Target();
        EvaluationTarget second = syntheticTarget("test_b");
        EvaluationTargetRegistry registry =
                EvaluationTargetRegistry.of(List.of(first, second));
        HikariDataSource firstPool = mock(HikariDataSource.class);
        HikariDataSource secondPool = mock(HikariDataSource.class);
        AtomicInteger firstOpens = new AtomicInteger();
        EvaluationDataSourceManager manager = new EvaluationDataSourceManager(
                registry, target -> {
                    if (target.targetId().equals(first.targetId())) {
                        firstOpens.incrementAndGet();
                        return firstPool;
                    }
                    return secondPool;
                });

        try {
            manager.acquire(EvaluationExecutionContext.of(first));
            manager.acquire(EvaluationExecutionContext.of(second));

            manager.close(first.targetId());

            verify(firstPool).close();
            verify(secondPool, never()).close();
            assertEquals(1, manager.openPoolCount());

            assertSame(firstPool,
                    manager.acquire(EvaluationExecutionContext.of(first)));
            assertEquals(2, firstOpens.get());
        } finally {
            manager.close();
        }
    }

    @Test
    void concurrentAcquireSharesTheSamePool() throws Exception {
        EvaluationTarget target = formula1Target();
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.of(List.of(target));
        EvaluationExecutionContext context = EvaluationExecutionContext.of(target);
        HikariDataSource pool = mock(HikariDataSource.class);
        AtomicInteger opens = new AtomicInteger();
        EvaluationDataSourceManager manager = new EvaluationDataSourceManager(
                registry, opened -> {
                    opens.incrementAndGet();
                    return pool;
                });
        ExecutorService executor = Executors.newFixedThreadPool(8);
        CountDownLatch ready = new CountDownLatch(8);
        CountDownLatch start = new CountDownLatch(1);

        try {
            List<Future<DataSource>> futures = new ArrayList<>();
            for (int i = 0; i < 8; i++) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();
                    return manager.acquire(context);
                }));
            }
            assertTrue(ready.await(2, TimeUnit.SECONDS));
            start.countDown();

            for (Future<DataSource> future : futures) {
                assertSame(pool, future.get(5, TimeUnit.SECONDS));
            }
            assertEquals(1, opens.get());
        } finally {
            start.countDown();
            executor.shutdownNow();
            manager.close();
        }
    }

    @Test
    void concurrentDifferentTargetsKeepIndependentPools() throws Exception {
        EvaluationTarget first = formula1Target();
        EvaluationTarget second = syntheticTarget("test_b");
        EvaluationTargetRegistry registry =
                EvaluationTargetRegistry.of(List.of(first, second));
        HikariDataSource firstPool = mock(HikariDataSource.class);
        HikariDataSource secondPool = mock(HikariDataSource.class);
        AtomicInteger opens = new AtomicInteger();
        EvaluationDataSourceManager manager = new EvaluationDataSourceManager(
                registry, target -> {
                    opens.incrementAndGet();
                    return target.targetId().equals(first.targetId())
                            ? firstPool : secondPool;
                });
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try {
            Future<DataSource> firstResult = executor.submit(() -> {
                ready.countDown();
                start.await();
                return manager.acquire(EvaluationExecutionContext.of(first));
            });
            Future<DataSource> secondResult = executor.submit(() -> {
                ready.countDown();
                start.await();
                return manager.acquire(EvaluationExecutionContext.of(second));
            });
            assertTrue(ready.await(2, TimeUnit.SECONDS));
            start.countDown();

            assertSame(firstPool, firstResult.get(5, TimeUnit.SECONDS));
            assertSame(secondPool, secondResult.get(5, TimeUnit.SECONDS));
            assertEquals(2, opens.get());
        } finally {
            start.countDown();
            executor.shutdownNow();
            manager.close();
        }
    }

    private static EvaluationTarget formula1Target() {
        return new EvaluationTarget(
                EvaluationTargetRegistry.FORMULA_1_TARGET_ID,
                EvaluationTargetRegistry.FORMULA_1_DB_ID,
                EvaluationTargetRegistry.FORMULA_1_CONNECTION_PROFILE_ID,
                "jdbc:mysql://127.0.0.1:13307/formula_1",
                "bird_ro",
                "unused-password",
                EvaluationTargetRegistry.FORMULA_1_DB_ID,
                "127.0.0.1",
                13307,
                EvaluationTargetRegistry.formula1Schema());
    }

    private static EvaluationTarget syntheticTarget(String dbId) {
        return new EvaluationTarget(
                "bird-mini-dev/" + dbId,
                dbId,
                "bird-mini-dev/synthetic",
                "jdbc:mysql://127.0.0.1:13307/" + dbId,
                "bird_ro",
                "unused-password",
                dbId,
                "127.0.0.1",
                13307,
                new EvaluationSchemaRef(
                        "bird-mini-dev",
                        dbId,
                        "synthetic-test-only",
                        "mysql-8.4.0",
                        Map.of("sample", "sample")));
    }
}
