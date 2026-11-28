package com.pangruixin.llm.mentor.agentx.service;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * MSchema 缓存服务。
 * 启动时自省数据库并缓存到 Redis，定时刷新，Redis 不可用时降级到内存。
 */
@Slf4j
@Service
@EnableScheduling
@ConditionalOnProperty(
        name = "data-agent.schema.provider",
        havingValue = "mschema",
        matchIfMissing = true)
public class MschemaCacheService {

    private static final String REDIS_KEY = "data-agent:mschema:schema";

    private final StringRedisTemplate redis;
    private final MschemaIntrospector introspector;
    private final ObjectMapper objectMapper;
    private final boolean collectExamples;

    @Value("${data-agent.schema.mschema.exclude-tables:}")
    private String excludeTablesConfig;

    /**
     * 内存兜底（Redis 不可用时使用）。
     */
    private volatile Mschema fallback;

    public MschemaCacheService(StringRedisTemplate redis,
                               MschemaIntrospector introspector,
                               ObjectMapper objectMapper,
                               @Value("${data-agent.schema.mschema.collect-examples:false}")
                               boolean collectExamples) {
        this.redis = redis;
        this.introspector = introspector;
        this.objectMapper = objectMapper;
        this.collectExamples = collectExamples;
    }

    @PostConstruct
    public void init() {
        refresh();
    }

    /**
     * 定时刷新
     */
    @Scheduled(cron = "${data-agent.schema.mschema.refresh-cron:0 0 3 * * *}")
    public void refresh() {
        try {
            List<String> excludeTables = parseExcludeTables();
            if (collectExamples) {
                log.warn("[dodo-agentx] MSchema 样例采集已显式开启；当前不包含行级授权，"
                        + "不能用于受数据范围保护的业务表");
            }
            Mschema schema = introspector.readSchema(
                    null, null, excludeTables, collectExamples);
            String json = objectMapper.writeValueAsString(schema);
            redis.opsForValue().set(REDIS_KEY, json, 7, TimeUnit.DAYS);
            this.fallback = schema;
            log.info("[dodo-agentx] MSchema 刷新成功：{} 表 (排除: {}), 已缓存至 Redis",
                    schema.tables().size(),
                    excludeTables.isEmpty() ? "无" : String.join(",", excludeTables));
        } catch (Exception e) {
            log.error("[dodo-agentx] MSchema 刷新失败，将继续使用缓存", e);
        }
    }

    /**
     * 获取当前 schema（优先 Redis，不可用时降级内存）。
     */
    public Mschema get() {
        try {
            String json = redis.opsForValue().get(REDIS_KEY);
            if (json != null && !json.isEmpty()) {
                return objectMapper.readValue(json, Mschema.class);
            }
        } catch (Exception e) {
            log.debug("[dodo-agentx] Redis 读取 MSchema 失败，降级到内存缓存");
        }
        if (fallback != null) {
            return fallback;
        }
        // 最后兜底：同步刷新
        refresh();
        if (fallback != null) {
            return fallback;
        }
        throw new IllegalStateException("MSchema 不可用：Redis 和内存缓存均为空，请检查数据库连接");
    }

    /**
     * 解析 exclude-tables 配置为 List。
     */
    private List<String> parseExcludeTables() {
        if (excludeTablesConfig == null || excludeTablesConfig.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(excludeTablesConfig.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
