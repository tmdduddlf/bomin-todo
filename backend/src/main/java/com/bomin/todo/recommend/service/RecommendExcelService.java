package com.bomin.todo.recommend.service;

import com.bomin.todo.recommend.dto.RecommendDto.ValidationError;
import com.bomin.todo.recommend.model.RecommendPlan;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecommendExcelService {
    private static final long MAX_FILE_SIZE = 10L * 1024L * 1024L;
    private static final List<String> HEADERS = Arrays.asList(
            "versionNo", "useYn", "productType", "gender", "ageFrom", "ageTo",
            "payType", "focusType", "planNo", "planName", "sortNo", "treatyCode",
            "treatyName", "joinAmount"
    );

    public List<RecommendPlan> read(MultipartFile file) {
        checkFile(file);
        try (InputStream input = file.getInputStream(); Workbook workbook = WorkbookFactory.create(input)) {
            if (workbook.getNumberOfSheets() != 1) {
                throw fileError("sheet", "엑셀은 RECOMMEND_PLAN 한 시트만 사용할 수 있습니다.");
            }
            Sheet sheet = workbook.getSheet("RECOMMEND_PLAN");
            if (sheet == null) {
                throw fileError("RECOMMEND_PLAN", "RECOMMEND_PLAN 시트가 필요합니다.");
            }
            Map<String, Integer> columnMap = getColumnMap(sheet.getRow(0));
            List<RecommendPlan> rows = new ArrayList<RecommendPlan>();
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row excelRow = sheet.getRow(rowIndex);
                if (isEmpty(excelRow)) {
                    continue;
                }
                RecommendPlan plan = readRow(excelRow, columnMap);
                plan.setExcelRow(rowIndex + 1);
                rows.add(plan);
            }
            if (rows.isEmpty()) {
                throw fileError("RECOMMEND_PLAN", "저장할 데이터 행이 없습니다.");
            }
            return rows;
        } catch (RecommendValidationException error) {
            throw error;
        } catch (Exception error) {
            throw fileError("file", "엑셀 파일을 읽을 수 없습니다: " + error.getMessage());
        }
    }

    private void checkFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw fileError("file", "업로드할 엑셀 파일이 필요합니다.");
        }
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase().endsWith(".xlsx")) {
            throw fileError("file", ".xlsx 파일만 업로드할 수 있습니다.");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw fileError("file", "파일 크기는 10MB 이하여야 합니다.");
        }
    }

    private Map<String, Integer> getColumnMap(Row row) {
        if (row == null) {
            throw fileError("header", "첫 번째 행에 컬럼명이 필요합니다.");
        }
        DataFormatter formatter = new DataFormatter();
        Map<String, Integer> map = new LinkedHashMap<String, Integer>();
        for (Cell cell : row) {
            String name = formatter.formatCellValue(cell).trim();
            map.put(name, cell.getColumnIndex());
        }
        for (String header : HEADERS) {
            if (!map.containsKey(header)) {
                throw fileError(header, "필수 컬럼이 없습니다.");
            }
        }
        if (map.size() != HEADERS.size()) {
            throw fileError("header", "정의된 14개 컬럼만 사용할 수 있습니다.");
        }
        return map;
    }

    private RecommendPlan readRow(Row row, Map<String, Integer> columns) {
        RecommendPlan plan = new RecommendPlan();
        plan.setVersionNo(text(row, columns, "versionNo"));
        plan.setUseYn(upper(text(row, columns, "useYn")));
        plan.setProductType(text(row, columns, "productType"));
        plan.setGender(upper(text(row, columns, "gender")));
        plan.setAgeFrom(integer(row, columns, "ageFrom"));
        plan.setAgeTo(integer(row, columns, "ageTo"));
        plan.setPayType(upper(text(row, columns, "payType")));
        plan.setFocusType(upper(text(row, columns, "focusType")));
        plan.setPlanNo(integer(row, columns, "planNo"));
        plan.setPlanName(text(row, columns, "planName"));
        plan.setSortNo(integer(row, columns, "sortNo"));
        plan.setTreatyCode(text(row, columns, "treatyCode"));
        plan.setTreatyName(text(row, columns, "treatyName"));
        plan.setJoinAmount(longValue(row, columns, "joinAmount"));
        return plan;
    }

    private String text(Row row, Map<String, Integer> columns, String name) {
        Cell cell = row.getCell(columns.get(name));
        DataFormatter formatter = new DataFormatter();
        return cell == null ? "" : formatter.formatCellValue(cell).trim();
    }

    private Integer integer(Row row, Map<String, Integer> columns, String name) {
        String value = text(row, columns, name);
        try {
            return value.isEmpty() ? null : Integer.valueOf(value.replace(",", ""));
        } catch (NumberFormatException error) {
            return null;
        }
    }

    private Long longValue(Row row, Map<String, Integer> columns, String name) {
        String value = text(row, columns, name);
        try {
            return value.isEmpty() ? null : Long.valueOf(value.replace(",", ""));
        } catch (NumberFormatException error) {
            return null;
        }
    }

    private boolean isEmpty(Row row) {
        if (row == null) {
            return true;
        }
        DataFormatter formatter = new DataFormatter();
        for (Cell cell : row) {
            if (!formatter.formatCellValue(cell).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private String upper(String value) {
        return value == null ? "" : value.toUpperCase();
    }

    private RecommendValidationException fileError(String column, String reason) {
        List<ValidationError> errors = new ArrayList<ValidationError>();
        errors.add(new ValidationError(1, column, reason));
        return new RecommendValidationException("엑셀 검증에 실패했습니다.", errors);
    }
}
