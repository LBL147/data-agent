package com.pangruixin.llm.mentor.agentx.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MschemaCacheSamplePolicyTest {

    @Test
    void cacheServiceIsConditionalOnMschemaProvider() {
        ConditionalOnProperty condition =
                MschemaCacheService.class.getAnnotation(ConditionalOnProperty.class);

        assertNotNull(condition);
        assertArrayEquals(
                new String[]{"data-agent.schema.provider"}, condition.name());
        assertEquals("mschema", condition.havingValue());
        assertTrue(condition.matchIfMissing());
    }

    @Test
    void refreshPassesCollectExamplesFalseByDefault() {
        Fixture fixture = fixture(false);

        fixture.service().refresh();

        verify(fixture.introspector()).readSchema(
                isNull(), isNull(), eq(List.of()), eq(false));
        verify(fixture.valueOperations()).set(
                eq("data-agent:mschema:schema"),
                anyString(),
                eq(7L),
                eq(TimeUnit.DAYS));
    }

    @Test
    void refreshCanUseExplicitCompatibilityTrue() {
        Fixture fixture = fixture(true);

        fixture.service().refresh();

        verify(fixture.introspector()).readSchema(
                isNull(), isNull(), eq(List.of()), eq(true));
    }

    private static Fixture fixture(boolean collectExamples) {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ValueOperations<String, String> valueOperations =
                mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(valueOperations);

        MschemaIntrospector introspector = mock(MschemaIntrospector.class);
        Mschema schema = new Mschema(
                "dodo_agentx",
                Map.of("customer", new Mschema.TableDef("", Map.of())),
                List.of());
        when(introspector.readSchema(
                isNull(), isNull(), eq(List.of()), eq(collectExamples)))
                .thenReturn(schema);

        MschemaCacheService service = new MschemaCacheService(
                redis,
                introspector,
                new ObjectMapper(),
                collectExamples);
        return new Fixture(service, introspector, valueOperations);
    }

    private record Fixture(
            MschemaCacheService service,
            MschemaIntrospector introspector,
            ValueOperations<String, String> valueOperations) {
    }
}
