package com.bomin.todo.exhibition.controller;

import com.bomin.todo.exhibition.model.ExhibitionCharacter;
import com.bomin.todo.exhibition.service.ExhibitionService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/exhibition/characters")
@CrossOrigin
public class ExhibitionController {
    private final ExhibitionService exhibitionService;

    public ExhibitionController(ExhibitionService exhibitionService) {
        this.exhibitionService = exhibitionService;
    }

    @GetMapping
    public List<ExhibitionCharacter> list() {
        return exhibitionService.getAll();
    }

    @GetMapping("/{id}")
    public ExhibitionCharacter detail(@PathVariable String id) {
        return exhibitionService.getById(id);
    }
}
