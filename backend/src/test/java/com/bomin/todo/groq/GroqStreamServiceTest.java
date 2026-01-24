package com.bomin.todo.groq;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class GroqStreamServiceTest {
    @Test
    void extractsDeltaContentWhenPresent() throws Exception {
        GroqStreamService service = new GroqStreamService(new ObjectMapper());
        String payload = "{\"choices\":[{\"delta\":{\"content\":\"Hello\"}}]}";

        String result = extractDelta(service, payload);

        assertEquals("Hello", result);
    }

    @Test
    void returnsNullWhenDeltaContentMissing() throws Exception {
        GroqStreamService service = new GroqStreamService(new ObjectMapper());
        String payload = "{\"choices\":[{\"delta\":{}}]}";

        String result = extractDelta(service, payload);

        assertNull(result);
    }

    @Test
    void returnsNullOnInvalidJson() throws Exception {
        GroqStreamService service = new GroqStreamService(new ObjectMapper());

        String result = extractDelta(service, "not-json");

        assertNull(result);
    }

    @Test
    void extractsUsageTokensWhenPresent() throws Exception {
        GroqStreamService service = new GroqStreamService(new ObjectMapper());
        String payload = "{\"choices\":[],\"usage\":{\"prompt_tokens\":5,\"completion_tokens\":7,\"total_tokens\":12}}";

        GroqStreamService.UsageTokens usage = extractUsage(service, payload);

        assertNotNull(usage);
        assertEquals(5, usage.promptTokens());
        assertEquals(7, usage.completionTokens());
        assertEquals(12, usage.totalTokens());
    }

    @Test
    void returnsNullWhenUsageMissing() throws Exception {
        GroqStreamService service = new GroqStreamService(new ObjectMapper());
        String payload = "{\"choices\":[{\"delta\":{\"content\":\"Hi\"}}]}";

        GroqStreamService.UsageTokens usage = extractUsage(service, payload);

        assertNull(usage);
    }

    @Test
    void filtersThinkBlocksWithinChunk() {
        GroqStreamService.ThinkTagFilter filter = new GroqStreamService.ThinkTagFilter();

        String out = filter.filter("hi<think>secret</think>bye");

        assertEquals("hibye", out);
        assertEquals("", filter.finish());
    }

    @Test
    void filtersThinkBlocksAcrossChunks() {
        GroqStreamService.ThinkTagFilter filter = new GroqStreamService.ThinkTagFilter();

        String out1 = filter.filter("hi<think>sec");
        String out2 = filter.filter("ret</think>bye");

        assertEquals("hi", out1);
        assertEquals("bye", out2);
        assertEquals("", filter.finish());
    }

    @Test
    void flushesPartialThinkTagAtStreamEnd() {
        GroqStreamService.ThinkTagFilter filter = new GroqStreamService.ThinkTagFilter();

        String out = filter.filter("tail<thi");

        assertEquals("tail", out);
        assertEquals("<thi", filter.finish());
    }

    private String extractDelta(GroqStreamService service, String payload) throws Exception {
        Method method = GroqStreamService.class.getDeclaredMethod("extractDeltaContent", String.class);
        method.setAccessible(true);
        return (String) method.invoke(service, payload);
    }

    private GroqStreamService.UsageTokens extractUsage(GroqStreamService service, String payload) throws Exception {
        Method method = GroqStreamService.class.getDeclaredMethod("extractUsageTokens", String.class);
        method.setAccessible(true);
        return (GroqStreamService.UsageTokens) method.invoke(service, payload);
    }
}
