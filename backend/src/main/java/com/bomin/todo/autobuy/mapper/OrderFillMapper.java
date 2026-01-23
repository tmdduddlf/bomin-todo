package com.bomin.todo.autobuy.mapper;

import com.bomin.todo.autobuy.model.OrderFill;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderFillMapper {
    void insert(OrderFill fill);
    List<OrderFill> findByOrderId(@Param("orderId") long orderId);
    List<OrderFill> findAll();
}
