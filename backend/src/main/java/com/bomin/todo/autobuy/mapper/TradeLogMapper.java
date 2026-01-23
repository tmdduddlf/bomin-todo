package com.bomin.todo.autobuy.mapper;

import com.bomin.todo.autobuy.model.TradeLog;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TradeLogMapper {
    void insert(TradeLog log);
    List<TradeLog> findAll();
}
