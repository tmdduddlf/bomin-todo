package com.bomin.todo.service;

import com.bomin.todo.dto.QuestListResponse;
import com.bomin.todo.dto.QuestSummaryResponse;
import com.bomin.todo.dto.QuestTaskCreateRequest;
import com.bomin.todo.dto.QuestTaskUpdateRequest;
import com.bomin.todo.mapper.PasswordUserMapper;
import com.bomin.todo.mapper.QuestTaskMapper;
import com.bomin.todo.model.PasswordUser;
import com.bomin.todo.model.QuestTask;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class QuestTaskService {
    private final QuestTaskMapper questTaskMapper;
    private final PasswordUserMapper passwordUserMapper;

    public QuestTaskService(QuestTaskMapper questTaskMapper, PasswordUserMapper passwordUserMapper) {
        this.questTaskMapper = questTaskMapper;
        this.passwordUserMapper = passwordUserMapper;
    }

    public QuestListResponse list(Long userId) {
        List<QuestTask> tasks = questTaskMapper.findByUserId(userId);
        return new QuestListResponse(buildSummary(userId), tasks);
    }

    public QuestTask create(Long userId, QuestTaskCreateRequest request) {
        QuestTask task = new QuestTask();
        task.setUserId(userId);
        task.setTitle(request.getTitle().trim());
        task.setCategory(request.getCategory().trim());
        task.setTimeLimitSec(request.getTimeLimitSec());
        task.setCompleted(false);
        task.setRewarded(false);
        task.setCompletedAt(null);
        questTaskMapper.insert(task);
        return task;
    }

    @Transactional
    public QuestTask update(Long userId, Long id, QuestTaskUpdateRequest request) {
        QuestTask existing = questTaskMapper.findById(id);
        if (existing == null || !existing.getUserId().equals(userId)) {
            return null;
        }
        if (request.getTitle() != null) {
            existing.setTitle(request.getTitle().trim());
        }
        if (request.getCategory() != null) {
            existing.setCategory(request.getCategory().trim());
        }
        if (request.getTimeLimitSec() != null) {
            existing.setTimeLimitSec(request.getTimeLimitSec());
        }
        if (request.getCompleted() != null) {
            boolean wasCompleted = Boolean.TRUE.equals(existing.getCompleted());
            boolean completed = Boolean.TRUE.equals(request.getCompleted());
            existing.setCompleted(completed);
            existing.setCompletedAt(completed ? LocalDateTime.now() : null);
            if (!wasCompleted && completed && !Boolean.TRUE.equals(existing.getRewarded())) {
                passwordUserMapper.incrementStars(userId);
                existing.setRewarded(true);
            }
        }
        questTaskMapper.update(existing);
        return existing;
    }

    public boolean delete(Long userId, Long id) {
        QuestTask existing = questTaskMapper.findById(id);
        if (existing == null || !existing.getUserId().equals(userId)) {
            return false;
        }
        questTaskMapper.delete(id);
        return true;
    }

    public QuestSummaryResponse buildSummary(Long userId) {
        PasswordUser user = passwordUserMapper.findById(userId);
        if (user == null) {
            return new QuestSummaryResponse(0, 0);
        }
        int stars = Math.max(0, user.getStars());
        int level = Math.max(0, user.getLevel());
        if (stars >= 5) {
            level += stars / 5;
            stars = stars % 5;
            passwordUserMapper.normalizeProgress(userId);
        }
        return new QuestSummaryResponse(stars, level);
    }
}
