package com.pangruixin.llm.mentor.agentx.eval.targets;

import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Function;

/**
 * Owns one lazily created read-only connection pool per benchmark target.
 *
 * <p>This is deliberately a plain Java component rather than a Spring bean:
 * constructing it must not affect application startup or replace the primary
 * DataSource. It is intended to be closed explicitly by the evaluation runner.</p>
 */
public final class EvaluationDataSourceManager implements AutoCloseable {

    private final EvaluationTargetRegistry registry;
    private final Function<EvaluationTarget, HikariDataSource> opener;
    private final ConcurrentMap<String, ManagedPool> pools = new ConcurrentHashMap<>();

    public EvaluationDataSourceManager(EvaluationTargetRegistry registry) {
        this(registry, EvaluationDataSourceFactory::open);
    }

    /** The budgeted runner validates the target through its timed preflight borrow. */
    public static EvaluationDataSourceManager forBudgetedRun(EvaluationTargetRegistry registry) {
        return new EvaluationDataSourceManager(registry, target -> EvaluationDataSourceFactory.open(target, false));
    }

    EvaluationDataSourceManager(
            EvaluationTargetRegistry registry,
            Function<EvaluationTarget, HikariDataSource> opener) {
        this.registry = Objects.requireNonNull(registry, "registry 不能为空");
        this.opener = Objects.requireNonNull(opener, "opener 不能为空");
    }

    /**
     * Returns the pool for a resolved target. The registered target is checked
     * again before any pool is opened, so a forged context cannot redirect an
     * existing target id to another database.
     */
    public DataSource acquire(EvaluationExecutionContext context) {
        Objects.requireNonNull(context, "context 不能为空");
        EvaluationTarget requested = context.target();
        EvaluationTarget registered = registry.requireByTargetId(requested.targetId());
        if (!registered.equals(requested)) {
            throw new IllegalArgumentException(
                    "上下文目标与注册表不一致，拒绝建立连接：" + requested.targetId());
        }
        return pools.computeIfAbsent(
                requested.targetId(),
                ignored -> new ManagedPool(registered, opener.apply(registered)))
                .dataSource();
    }

    /**
     * Closes one target pool. Unknown targets are a no-op.
     */
    public void close(String targetId) {
        if (targetId == null || targetId.isBlank()) {
            throw new IllegalArgumentException("targetId 不能为空");
        }
        ManagedPool removed = pools.remove(targetId.trim());
        if (removed != null) {
            removed.dataSource().close();
        }
    }

    int openPoolCount() {
        return pools.size();
    }

    @Override
    public void close() {
        List<ManagedPool> snapshot = new ArrayList<>(pools.values());
        pools.clear();
        for (ManagedPool pool : snapshot) {
            pool.dataSource().close();
        }
    }

    private record ManagedPool(EvaluationTarget target, HikariDataSource dataSource) {
        private ManagedPool {
            Objects.requireNonNull(target, "target 不能为空");
            Objects.requireNonNull(dataSource, "dataSource 不能为空");
        }
    }
}
