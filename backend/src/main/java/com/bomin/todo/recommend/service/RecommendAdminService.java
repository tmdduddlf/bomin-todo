package com.bomin.todo.recommend.service;

import com.bomin.todo.recommend.dto.RecommendDto.AdminSearch;
import com.bomin.todo.recommend.dto.RecommendDto.CaseCount;
import com.bomin.todo.recommend.dto.RecommendDto.UploadResult;
import com.bomin.todo.recommend.dto.RecommendDto.ValidationError;
import com.bomin.todo.recommend.dto.RecommendDto.ValidationResult;
import com.bomin.todo.recommend.mapper.RecommendMapper;
import com.bomin.todo.recommend.model.RecommendPlan;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class RecommendAdminService {
    private final RecommendMapper mapper;
    private final RecommendValidator validator;
    private final RecommendExcelService excelService;

    public RecommendAdminService(RecommendMapper mapper,
                                 RecommendValidator validator,
                                 RecommendExcelService excelService) {
        this.mapper = mapper;
        this.validator = validator;
        this.excelService = excelService;
    }

    public List<RecommendPlan> listPlan(AdminSearch search) {
        AdminSearch safeSearch = search == null ? new AdminSearch() : search;
        return mapper.listAdmin(safeSearch);
    }

    public RecommendPlan getPlan(long planRowId) {
        RecommendPlan plan = mapper.findById(planRowId);
        if (plan == null) {
            throw new IllegalArgumentException("추천 특약 행을 찾을 수 없습니다.");
        }
        return plan;
    }

    @Transactional
    public RecommendPlan savePlan(RecommendPlan plan) {
        normalize(plan);
        checkOne(plan);
        mapper.insert(plan);
        return mapper.findById(plan.getPlanRowId());
    }

    @Transactional
    public RecommendPlan updatePlan(long planRowId, RecommendPlan plan) {
        getPlan(planRowId);
        plan.setPlanRowId(planRowId);
        normalize(plan);
        checkOne(plan);
        mapper.update(plan);
        return mapper.findById(planRowId);
    }

    @Transactional
    public void deletePlan(long planRowId) {
        RecommendPlan plan = getPlan(planRowId);
        int planRowCount = mapper.countPlanRow(plan);
        if (planRowCount <= 1) {
            throw new IllegalStateException("삭제하면 해당 추천설계에 특약이 남지 않습니다.");
        }
        mapper.delete(planRowId);
    }

    public CaseCount countCase() {
        List<RecommendPlan> rows = mapper.listAdmin(new AdminSearch());
        CaseCount count = new CaseCount();
        count.setProduct106(validator.countCase(rows, "106"));
        count.setProduct109(validator.countCase(rows, "109"));
        return count;
    }

    public ValidationResult validateData() {
        List<RecommendPlan> rows = mapper.listAdmin(new AdminSearch());
        List<ValidationError> errors = validator.validate(rows, true);
        int count106 = validator.countCase(rows, "106");
        int count109 = validator.countCase(rows, "109");
        return com.bomin.todo.recommend.dto.RecommendDto.createResult(rows, errors, count106, count109);
    }

    @Transactional
    public UploadResult upload(MultipartFile file) {
        List<RecommendPlan> rows = excelService.read(file);
        List<ValidationError> errors = validator.validate(rows, true);
        if (!errors.isEmpty()) {
            throw new RecommendValidationException("엑셀 전체 검증에 실패했습니다.", errors);
        }
        String versionNo = getVersion(rows);
        mapper.deleteVersion(versionNo);
        for (RecommendPlan row : rows) {
            mapper.insert(row);
        }

        CaseCount count = new CaseCount();
        count.setProduct106(validator.countCase(rows, "106"));
        count.setProduct109(validator.countCase(rows, "109"));

        UploadResult result = new UploadResult();
        result.setValid(true);
        result.setVersionNo(versionNo);
        result.setRowCount(rows.size());
        result.setSavedCount(rows.size());
        result.setCaseCount(count);
        return result;
    }

    private void checkOne(RecommendPlan plan) {
        AdminSearch search = new AdminSearch();
        search.setVersionNo(plan.getVersionNo());
        List<RecommendPlan> oldRows = mapper.listAdmin(search);
        List<ValidationError> errors = validator.validateOne(plan, oldRows);
        if (!errors.isEmpty()) {
            throw new RecommendValidationException("추천 데이터 검증에 실패했습니다.", errors);
        }
    }

    private String getVersion(List<RecommendPlan> rows) {
        Set<String> versions = new LinkedHashSet<String>();
        for (RecommendPlan row : rows) {
            versions.add(row.getVersionNo());
        }
        if (versions.size() != 1) {
            List<ValidationError> errors = new ArrayList<ValidationError>();
            errors.add(new ValidationError(1, "versionNo", "한 파일에는 versionNo 하나만 사용할 수 있습니다."));
            throw new RecommendValidationException("엑셀 버전 검증에 실패했습니다.", errors);
        }
        return versions.iterator().next();
    }

    private void normalize(RecommendPlan plan) {
        if (plan == null) {
            throw new IllegalArgumentException("저장할 추천 데이터가 필요합니다.");
        }
        plan.setExcelRow(0);
        plan.setVersionNo(trim(plan.getVersionNo()));
        plan.setUseYn(upper(plan.getUseYn()));
        plan.setProductType(trim(plan.getProductType()));
        plan.setGender(upper(plan.getGender()));
        plan.setPayType(upper(plan.getPayType()));
        plan.setFocusType(upper(plan.getFocusType()));
        plan.setPlanName(trim(plan.getPlanName()));
        plan.setTreatyCode(trim(plan.getTreatyCode()));
        plan.setTreatyName(trim(plan.getTreatyName()));
    }

    private String upper(String value) {
        return trim(value).toUpperCase();
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
