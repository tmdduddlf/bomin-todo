package com.bomin.todo.service;

import com.bomin.todo.dto.QuestSummaryResponse;
import com.bomin.todo.dto.QuestTaskUpdateRequest;
import com.bomin.todo.mapper.PasswordUserMapper;
import com.bomin.todo.mapper.QuestTaskMapper;
import com.bomin.todo.model.PasswordUser;
import com.bomin.todo.model.QuestTask;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class QuestTaskServiceTest {
    @Test
    void awardsOneStarOnlyOnFirstCompletion() {
        QuestTaskMapper questTaskMapper = mock(QuestTaskMapper.class);
        PasswordUserMapper passwordUserMapper = mock(PasswordUserMapper.class);
        QuestTaskService service = new QuestTaskService(questTaskMapper, passwordUserMapper);

        QuestTask task = new QuestTask();
        task.setId(10L);
        task.setUserId(1L);
        task.setCompleted(false);
        task.setRewarded(false);

        when(questTaskMapper.findById(10L)).thenReturn(task);

        QuestTaskUpdateRequest request = new QuestTaskUpdateRequest();
        request.setCompleted(true);

        QuestTask updated = service.update(1L, 10L, request);

        assertTrue(Boolean.TRUE.equals(updated.getCompleted()));
        assertTrue(Boolean.TRUE.equals(updated.getRewarded()));
        verify(passwordUserMapper).incrementStars(1L);
        verify(questTaskMapper).update(task);
    }

    @Test
    void doesNotAwardExtraStarWhenTaskWasAlreadyRewarded() {
        QuestTaskMapper questTaskMapper = mock(QuestTaskMapper.class);
        PasswordUserMapper passwordUserMapper = mock(PasswordUserMapper.class);
        QuestTaskService service = new QuestTaskService(questTaskMapper, passwordUserMapper);

        QuestTask task = new QuestTask();
        task.setId(10L);
        task.setUserId(1L);
        task.setCompleted(false);
        task.setRewarded(true);

        when(questTaskMapper.findById(10L)).thenReturn(task);

        QuestTaskUpdateRequest request = new QuestTaskUpdateRequest();
        request.setCompleted(true);

        service.update(1L, 10L, request);

        verify(passwordUserMapper, never()).incrementStars(1L);
    }

    @Test
    void usesStoredStarsAndLevelForSummary() {
        QuestTaskMapper questTaskMapper = mock(QuestTaskMapper.class);
        PasswordUserMapper passwordUserMapper = mock(PasswordUserMapper.class);
        QuestTaskService service = new QuestTaskService(questTaskMapper, passwordUserMapper);

        PasswordUser user = new PasswordUser();
        user.setId(3L);
        user.setStars(0);
        user.setLevel(1);
        when(passwordUserMapper.findById(3L)).thenReturn(user);

        QuestSummaryResponse summary = service.buildSummary(3L);

        assertEquals(0, summary.getStars());
        assertEquals(1, summary.getLevel());
    }

    @Test
    void normalizesLegacyStarsWhenBuildingSummary() {
        QuestTaskMapper questTaskMapper = mock(QuestTaskMapper.class);
        PasswordUserMapper passwordUserMapper = mock(PasswordUserMapper.class);
        QuestTaskService service = new QuestTaskService(questTaskMapper, passwordUserMapper);

        PasswordUser user = new PasswordUser();
        user.setId(3L);
        user.setStars(5);
        user.setLevel(1);
        when(passwordUserMapper.findById(3L)).thenReturn(user);

        QuestSummaryResponse summary = service.buildSummary(3L);

        assertEquals(0, summary.getStars());
        assertEquals(2, summary.getLevel());
        verify(passwordUserMapper).normalizeProgress(3L);
    }
}
