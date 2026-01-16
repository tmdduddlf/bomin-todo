package com.bomin.todo.service;

import com.bomin.todo.dto.ClientErrorLogRequest;
import com.bomin.todo.mapper.ClientErrorLogMapper;
import com.bomin.todo.model.ClientErrorLog;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClientErrorLogService {
    private final ClientErrorLogMapper logMapper;

    public ClientErrorLogService(ClientErrorLogMapper logMapper) {
        this.logMapper = logMapper;
    }

    public void record(ClientErrorLogRequest request) {
        ClientErrorLog log = new ClientErrorLog();
        log.setMessage(request.getMessage());
        log.setStack(request.getStack());
        log.setUrl(request.getUrl());
        log.setUserAgent(request.getUserAgent());
        log.setContext(request.getContext());
        logMapper.insert(log);
    }

    public List<ClientErrorLog> getRecent(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 500));
        return logMapper.findRecent(safeLimit);
    }
}
