package com.bomin.todo.autobuy.mapper;

import com.bomin.todo.autobuy.model.StrategyConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface StrategyMapper {
    void insert(StrategyConfig config);
    StrategyConfig findById(@Param("id") long id);
    StrategyConfig findLatest();
    List<StrategyConfig> findAll();
    void updateStatus(@Param("id") long id, @Param("status") String status);
    void incrementUsedParts(@Param("id") long id);
}
