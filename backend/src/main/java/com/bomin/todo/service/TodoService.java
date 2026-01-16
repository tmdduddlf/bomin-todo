package com.bomin.todo.service;

import com.bomin.todo.dto.TodoCreateRequest;
import com.bomin.todo.dto.TodoUpdateRequest;
import com.bomin.todo.mapper.TodoMapper;
import com.bomin.todo.model.Todo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class TodoService {
    private final TodoMapper todoMapper;

    public TodoService(TodoMapper todoMapper) {
        this.todoMapper = todoMapper;
    }

    public List<Todo> getByDate(LocalDate date) {
        return todoMapper.findByDate(date);
    }

    public Todo create(TodoCreateRequest request) {
        Todo todo = new Todo();
        todo.setTodoDate(request.getDate());
        todo.setTitle(request.getTitle());
        todo.setCompleted(Boolean.TRUE.equals(request.getCompleted()));
        todo.setPriority(normalizePriority(request.getPriority()));
        Integer maxOrder = todoMapper.findMaxOrderByDate(request.getDate());
        todo.setSortOrder(maxOrder == null ? 1 : maxOrder + 1);
        todoMapper.insert(todo);
        return todoMapper.findById(todo.getId());
    }

    public Todo update(Long id, TodoUpdateRequest request) {
        Todo existing = todoMapper.findById(id);
        if (existing == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found");
        }
        existing.setTitle(request.getTitle());
        if (request.getCompleted() != null) {
            existing.setCompleted(request.getCompleted());
        }
        if (request.getPriority() != null) {
            existing.setPriority(normalizePriority(request.getPriority()));
        }
        todoMapper.update(existing);
        return todoMapper.findById(id);
    }

    public void reorder(LocalDate date, List<Long> orderedIds) {
        int order = 1;
        for (Long id : orderedIds) {
            todoMapper.updateOrder(id, order++);
        }
    }

    public void delete(Long id) {
        int deleted = todoMapper.delete(id);
        if (deleted == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found");
        }
    }

    private String normalizePriority(String priority) {
        if (priority == null) {
            return "MEDIUM";
        }
        String value = priority.trim().toUpperCase();
        if (value.equals("HIGH") || value.equals("LOW")) {
            return value;
        }
        return "MEDIUM";
    }
}
