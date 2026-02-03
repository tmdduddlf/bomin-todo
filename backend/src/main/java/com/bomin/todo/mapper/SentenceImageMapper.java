package com.bomin.todo.mapper;

import com.bomin.todo.model.SentenceImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SentenceImageMapper {
    List<SentenceImage> findBySentenceId(Long sentenceId);

    SentenceImage findBySentenceAndPanel(
            @Param("sentenceId") Long sentenceId,
            @Param("panelIndex") Integer panelIndex
    );

    int insert(SentenceImage image);

    int update(SentenceImage image);

    int delete(
            @Param("sentenceId") Long sentenceId,
            @Param("panelIndex") Integer panelIndex
    );

    int deleteBySentenceId(Long sentenceId);
}
