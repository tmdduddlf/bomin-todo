package com.bomin.todo.sentence;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:sentenceTest;MODE=Oracle;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.sql.init.mode=always"
})
class SentenceControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void managesSentencesPracticeAndImages() throws Exception {
        long sentenceId = createSentence("매일 10분 정리한다");

        mockMvc.perform(get("/api/sentences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(sentenceId));

        String updateBody = objectMapper.writeValueAsString(Map.of("text", "하루 10분 정리한다"));
        mockMvc.perform(put("/api/sentences/{id}", sentenceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("하루 10분 정리한다"));

        String toggleBody = objectMapper.writeValueAsString(Map.of("date", "2026-01-15"));
        mockMvc.perform(post("/api/sentences/{id}/practice/toggle", sentenceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toggleBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.done").value(true));

        mockMvc.perform(get("/api/sentences/{id}/practice?month=2026-01", sentenceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].date").value("2026-01-15"));

        mockMvc.perform(post("/api/sentences/{id}/practice/toggle", sentenceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toggleBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.done").value(false));

        mockMvc.perform(get("/api/sentences/{id}/practice?month=2026-01", sentenceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        MockMultipartFile file1 = new MockMultipartFile(
                "files",
                "panel-1.png",
                "image/png",
                "fake-image-1".getBytes()
        );
        MockMultipartFile file2 = new MockMultipartFile(
                "files",
                "panel-2.png",
                "image/png",
                "fake-image-2".getBytes()
        );

        mockMvc.perform(multipart("/api/sentences/{id}/images", sentenceId)
                        .file(file1)
                        .file(file2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].panelIndex").value(1));

        mockMvc.perform(get("/api/sentences/{id}/images", sentenceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].imageUrl").value(org.hamcrest.Matchers.containsString("/sentence-images/")));

        mockMvc.perform(delete("/api/sentences/{id}/images/1", sentenceId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/sentences/{id}/images", sentenceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void rejectsInvalidImageUpload() throws Exception {
        long sentenceId = createSentence("이미지 검사");
        MockMultipartFile file = new MockMultipartFile(
                "files",
                "bad.txt",
                "text/plain",
                "not-image".getBytes()
        );

        mockMvc.perform(multipart("/api/sentences/{id}/images", sentenceId)
                        .file(file))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsTooManyImages() throws Exception {
        long sentenceId = createSentence("이미지 개수 검사");
        MockMultipartFile file1 = new MockMultipartFile("files", "one.png", "image/png", "1".getBytes());
        MockMultipartFile file2 = new MockMultipartFile("files", "two.png", "image/png", "2".getBytes());
        MockMultipartFile file3 = new MockMultipartFile("files", "three.png", "image/png", "3".getBytes());
        MockMultipartFile file4 = new MockMultipartFile("files", "four.png", "image/png", "4".getBytes());

        mockMvc.perform(multipart("/api/sentences/{id}/images", sentenceId)
                        .file(file1)
                        .file(file2)
                        .file(file3)
                        .file(file4))
                .andExpect(status().isBadRequest());
    }

    private long createSentence(String text) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("text", text));
        MvcResult result = mockMvc.perform(post("/api/sentences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("id").asLong();
    }
}
