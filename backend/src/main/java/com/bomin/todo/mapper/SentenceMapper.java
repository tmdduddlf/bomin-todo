package com.bomin.todo.mapper;

import com.bomin.todo.model.Sentence;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SentenceMapper {
    List<Sentence> findAll();
    Sentence findById(Long id);
    int insert(Sentence sentence);
    int update(Sentence sentence);
    int delete(Long id);
}
