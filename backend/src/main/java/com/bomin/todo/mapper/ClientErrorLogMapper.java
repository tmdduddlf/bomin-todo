package com.bomin.todo.mapper;

import com.bomin.todo.model.ClientErrorLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClientErrorLogMapper {
    int insert(ClientErrorLog log);
    List<ClientErrorLog> findRecent(@Param("limit") int limit);
}
