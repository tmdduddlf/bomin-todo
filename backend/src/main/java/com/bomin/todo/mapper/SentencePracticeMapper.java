package com.bomin.todo.mapper;

import com.bomin.todo.model.SentencePracticeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface SentencePracticeMapper {
    SentencePracticeRecord findBySentenceAndDate(
            @Param("sentenceId") Long sentenceId,
            @Param("practiceDate") LocalDate practiceDate
    );

    List<SentencePracticeRecord> findBySentenceAndRange(
            @Param("sentenceId") Long sentenceId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    int insert(SentencePracticeRecord record);

    int delete(
            @Param("sentenceId") Long sentenceId,
            @Param("practiceDate") LocalDate practiceDate
    );

    int deleteBySentenceId(Long sentenceId);
}
