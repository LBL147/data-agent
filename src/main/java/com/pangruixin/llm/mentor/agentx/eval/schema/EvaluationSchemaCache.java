package com.pangruixin.llm.mentor.agentx.eval.schema;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Evaluation-only in-memory cache. It never shares keys with business caches.
 */
public final class EvaluationSchemaCache {

    private final ConcurrentHashMap<EvaluationSchemaCacheKey, EvaluationSchemaSnapshot> snapshots =
            new ConcurrentHashMap<>();

    public Optional<EvaluationSchemaSnapshot> find(EvaluationSchemaCacheKey key) {
        return Optional.ofNullable(snapshots.get(Objects.requireNonNull(key, "key 不能为空")));
    }

    public EvaluationSchemaSnapshot put(EvaluationSchemaSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot 不能为空");
        return snapshots.put(snapshot.cacheKey(), snapshot);
    }

    public Optional<EvaluationSchemaSnapshot> remove(EvaluationSchemaCacheKey key) {
        return Optional.ofNullable(snapshots.remove(Objects.requireNonNull(key, "key 不能为空")));
    }

    public int size() {
        return snapshots.size();
    }

    public void clear() {
        snapshots.clear();
    }
}
