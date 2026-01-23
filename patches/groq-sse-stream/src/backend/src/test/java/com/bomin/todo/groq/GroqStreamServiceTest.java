package com.bomin.todo.groq;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

    private String extractDelta(GroqStreamService service, String payload) throws Exception {
        Method method = GroqStreamService.class.getDeclaredMethod("extractDeltaContent", String.class);
        method.setAccessible(true);
        return (String) method.invoke(service, payload);
    }
}
