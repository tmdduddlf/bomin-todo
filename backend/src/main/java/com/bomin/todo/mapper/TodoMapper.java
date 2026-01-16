package com.bomin.todo.mapper;

import com.bomin.todo.model.Todo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface TodoMapper {
    List<Todo> findByDate(LocalDate date);
    Todo findById(Long id);
    Integer findMaxOrderByDate(LocalDate date);
    int insert(Todo todo);
    int update(Todo todo);
    int updateOrder(@Param("id") Long id, @Param("sortOrder") Integer sortOrder);
    int delete(Long id);
}
