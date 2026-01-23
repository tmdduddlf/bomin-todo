package com.bomin.todo.autobuy.mapper;

import com.bomin.todo.autobuy.model.TradeOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TradeOrderMapper {
    void insert(TradeOrder order);
    void updateStatus(@Param("id") long id, @Param("status") String status);
    List<TradeOrder> findByStrategyId(@Param("strategyId") long strategyId);
    List<TradeOrder> findAll();
}
