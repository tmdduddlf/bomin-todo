package com.bomin.todo.controller;

import com.bomin.todo.dto.SentenceCreateRequest;
import com.bomin.todo.dto.SentencePracticeRecordResponse;
import com.bomin.todo.dto.SentencePracticeToggleRequest;
import com.bomin.todo.dto.SentenceUpdateRequest;
import com.bomin.todo.model.Sentence;
import com.bomin.todo.model.SentenceImage;
import com.bomin.todo.service.SentenceService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/sentences")
@CrossOrigin
public class SentenceController {
    private final SentenceService sentenceService;

    public SentenceController(SentenceService sentenceService) {
        this.sentenceService = sentenceService;
    }

    @GetMapping
    public List<Sentence> getAll() {
        return sentenceService.getAll();
    }

    @PostMapping
    public Sentence create(@Valid @RequestBody SentenceCreateRequest request) {
        return sentenceService.create(request);
    }

    @PutMapping("/{id}")
    public Sentence update(@PathVariable Long id, @Valid @RequestBody SentenceUpdateRequest request) {
        return sentenceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        sentenceService.delete(id);
    }

    @GetMapping("/{id}/practice")
    public List<SentencePracticeRecordResponse> getPractice(
            @PathVariable Long id,
            @RequestParam("month") String month
    ) {
        return sentenceService.getPracticeRecords(id, month);
    }

    @PostMapping("/{id}/practice/toggle")
    public SentencePracticeRecordResponse togglePractice(
            @PathVariable Long id,
            @Valid @RequestBody SentencePracticeToggleRequest request
    ) {
        return sentenceService.togglePractice(id, request.getDate());
    }

    @GetMapping("/{id}/images")
    public List<SentenceImage> getImages(@PathVariable Long id) {
        return sentenceService.getImages(id);
    }

    @PostMapping(value = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public List<SentenceImage> uploadImages(
            @PathVariable Long id,
            @RequestParam("files") List<MultipartFile> files
    ) {
        return sentenceService.uploadImages(id, files);
    }

    @DeleteMapping("/{id}/images/{panelIndex}")
    public void deleteImage(@PathVariable Long id, @PathVariable Integer panelIndex) {
        sentenceService.deleteImage(id, panelIndex);
    }
}
