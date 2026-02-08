package com.bomin.todo.mapper;

import com.bomin.todo.model.QuestTask;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface QuestTaskMapper {
    List<QuestTask> findByUserId(Long userId);
    QuestTask findById(Long id);
    int insert(QuestTask task);
    int update(QuestTask task);
    int delete(Long id);
    int countCompletedByUserId(Long userId);
}
