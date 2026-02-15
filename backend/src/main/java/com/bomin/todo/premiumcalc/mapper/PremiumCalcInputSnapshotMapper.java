package com.bomin.todo.premiumcalc.mapper;

import com.bomin.todo.premiumcalc.model.PremiumCalcInputSnapshot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PremiumCalcInputSnapshotMapper {
    int insert(PremiumCalcInputSnapshot snapshot);

    PremiumCalcInputSnapshot findByTimestamp(@Param("inputTimestamp") long inputTimestamp);
}
