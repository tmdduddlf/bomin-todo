package com.bomin.todo.recommend.mapper;

import com.bomin.todo.recommend.dto.RecommendDto.AdminSearch;
import com.bomin.todo.recommend.model.RecommendPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RecommendMapper {
    List<RecommendPlan> listMatch(@Param("productType") String productType,
                                  @Param("gender") String gender,
                                  @Param("age") int age,
                                  @Param("payType") String payType,
                                  @Param("focusType") String focusType);

    List<RecommendPlan> listAdmin(AdminSearch search);
    RecommendPlan findById(@Param("planRowId") long planRowId);
    int insert(RecommendPlan plan);
    int update(RecommendPlan plan);
    int delete(@Param("planRowId") long planRowId);
    int deleteVersion(@Param("versionNo") String versionNo);
    int countPlanRow(RecommendPlan plan);
}
