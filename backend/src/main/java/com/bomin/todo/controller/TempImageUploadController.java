package com.bomin.todo.controller;

import com.bomin.todo.dto.TempImageUploadResponse;
import com.bomin.todo.service.TempImageUploadService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/uploads")
@CrossOrigin
public class TempImageUploadController {
    private final TempImageUploadService uploadService;

    public TempImageUploadController(TempImageUploadService uploadService) {
        this.uploadService = uploadService;
    }

    @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TempImageUploadResponse> uploadImages(
            @RequestParam("files") List<MultipartFile> files
    ) {
        TempImageUploadResponse response = uploadService.store(files);
        if (response.getItems() == null || response.getItems().isEmpty()) {
            return ResponseEntity.badRequest().body(response);
        }
        return ResponseEntity.ok(response);
    }
}
