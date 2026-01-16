package com.bomin.todo.controller;

import com.bomin.todo.dto.TodoCreateRequest;
import com.bomin.todo.dto.TodoReorderRequest;
import com.bomin.todo.dto.TodoUpdateRequest;
import com.bomin.todo.model.Todo;
import com.bomin.todo.service.TodoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/todos")
@CrossOrigin
public class TodoController {
    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping
    public List<Todo> getByDate(@RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return todoService.getByDate(date);
    }

    @PostMapping
    public Todo create(@Valid @RequestBody TodoCreateRequest request) {
        return todoService.create(request);
    }

    @PutMapping("/{id}")
    public Todo update(@PathVariable Long id, @Valid @RequestBody TodoUpdateRequest request) {
        return todoService.update(id, request);
    }

    @PutMapping("/order")
    public void reorder(@Valid @RequestBody TodoReorderRequest request) {
        todoService.reorder(request.getDate(), request.getOrderedIds());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        todoService.delete(id);
    }
}
