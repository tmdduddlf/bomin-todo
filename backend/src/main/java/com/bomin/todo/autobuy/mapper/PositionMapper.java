package com.bomin.todo.autobuy.mapper;

import com.bomin.todo.autobuy.model.Position;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PositionMapper {
    Position findByStrategyId(@Param("strategyId") long strategyId);
    void insert(Position position);
    void update(Position position);
}
