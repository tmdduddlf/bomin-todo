package com.bomin.todo.premiumccsf.mapper;

import com.bomin.todo.premiumccsf.dto.PremiumCcsfDto.SnapshotRowDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PremiumCcsfSnapshotMapper {
    int insert(SnapshotRowDto snapshot);

    SnapshotRowDto findByTimestamp(@Param("timestamp") long timestamp);
}
