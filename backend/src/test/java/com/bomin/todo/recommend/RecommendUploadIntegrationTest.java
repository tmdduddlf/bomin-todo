package com.bomin.todo.recommend;

import com.bomin.todo.recommend.dto.RecommendDto.AdminSearch;
import com.bomin.todo.recommend.dto.RecommendDto.UploadResult;
import com.bomin.todo.recommend.mapper.RecommendMapper;
import com.bomin.todo.recommend.model.RecommendPlan;
import com.bomin.todo.recommend.service.RecommendAdminService;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;

import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:recommendUploadTest;MODE=Oracle;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.sql.init.mode=always"
})
class RecommendUploadIntegrationTest {
    private static final String VERSION = "UPLOAD_TEST_V1";
    private static final String[] PAY_TYPES = {"LOW", "MID", "HIGH"};
    private static final String[] FOCUS_TYPES = {"CANCER", "BRAIN_HEART", "CARE", "BALANCED"};
    private static final int[][] AGE_106 = {
            {15, 18}, {19, 22}, {23, 26}, {27, 30}, {31, 34}, {35, 37}, {38, 40}
    };
    private static final int[][] AGE_109 = {
            {41, 46}, {47, 52}, {53, 58}, {59, 64}, {65, 70}, {71, 75}, {76, 80}
    };

    @Autowired
    private RecommendAdminService adminService;

    @Autowired
    private RecommendMapper mapper;

    @AfterEach
    void cleanData() {
        mapper.deleteVersion(VERSION);
    }

    @Test
    void uploadReplacesSameVersionAndRollsBackWhenInsertFails() throws Exception {
        MockMultipartFile firstFile = createFile("OLD", false);
        UploadResult firstResult = adminService.upload(firstFile);

        assertEquals(336, firstResult.getSavedCount());
        assertEquals(84, firstResult.getCaseCount().getProduct106());
        assertEquals(84, firstResult.getCaseCount().getProduct109());
        assertEquals(336, listVersion().size());

        MockMultipartFile secondFile = createFile("NEW", false);
        UploadResult secondResult = adminService.upload(secondFile);

        assertEquals(336, secondResult.getSavedCount());
        assertEquals(336, listVersion().size());
        assertEquals(true, listVersion().get(0).getTreatyCode().endsWith("NEW"));

        MockMultipartFile brokenFile = createFile("BROKEN", true);
        assertThrows(RuntimeException.class, () -> adminService.upload(brokenFile));

        List<RecommendPlan> savedRows = listVersion();
        assertEquals(336, savedRows.size());
        assertEquals(true, savedRows.get(0).getTreatyCode().endsWith("NEW"));
    }

    @Test
    void uploadSavesRowsWithoutBusinessValidation() throws Exception {
        MockMultipartFile file = createSmallFile();

        UploadResult result = adminService.upload(file);

        assertEquals(1, result.getSavedCount());
        assertEquals(1, listVersion().size());
    }

    private List<RecommendPlan> listVersion() {
        AdminSearch search = new AdminSearch();
        search.setVersionNo(VERSION);
        return mapper.listAdmin(search);
    }

    private MockMultipartFile createFile(String suffix, boolean breakLastRow) throws Exception {
        byte[] bytes = createWorkbook(suffix, breakLastRow);
        return new MockMultipartFile(
                "file",
                "recommend.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                bytes
        );
    }

    private MockMultipartFile createSmallFile() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("RECOMMEND_PLAN");
            writeHeader(sheet);
            int[] age = {15, 40};
            writePlan(sheet, 1, "106", age, "MID", "CANCER", 1, 1, "SMALL");
            workbook.write(output);

            return new MockMultipartFile(
                    "file",
                    "recommend.xlsx",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    output.toByteArray()
            );
        }
    }

    private byte[] createWorkbook(String suffix, boolean breakLastRow) throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("RECOMMEND_PLAN");
            writeHeader(sheet);
            int rowIndex = 1;
            rowIndex = writeProduct(sheet, rowIndex, "106", AGE_106, suffix);
            writeProduct(sheet, rowIndex, "109", AGE_109, suffix);

            if (breakLastRow) {
                Row lastRow = sheet.getRow(sheet.getLastRowNum());
                lastRow.getCell(12).setCellValue(getLongName());
            }
            workbook.write(output);
            return output.toByteArray();
        }
    }

    private void writeHeader(Sheet sheet) {
        String[] headers = {
                "versionNo", "useYn", "productType", "gender", "ageFrom", "ageTo",
                "payType", "focusType", "planNo", "planName", "sortNo", "treatyCode",
                "treatyName", "joinAmount"
        };
        Row row = sheet.createRow(0);
        for (int index = 0; index < headers.length; index++) {
            row.createCell(index).setCellValue(headers[index]);
        }
    }

    private int writeProduct(Sheet sheet, int rowIndex, String productType, int[][] ageList, String suffix) {
        int caseNo = 0;
        for (int[] age : ageList) {
            for (String payType : PAY_TYPES) {
                for (String focusType : FOCUS_TYPES) {
                    caseNo += 1;
                    rowIndex = writePlan(sheet, rowIndex, productType, age, payType, focusType, caseNo, 1, suffix);
                    rowIndex = writePlan(sheet, rowIndex, productType, age, payType, focusType, caseNo, 2, suffix);
                }
            }
        }
        return rowIndex;
    }

    private int writePlan(Sheet sheet,
                          int rowIndex,
                          String productType,
                          int[] age,
                          String payType,
                          String focusType,
                          int caseNo,
                          int planNo,
                          String suffix) {
        Row row = sheet.createRow(rowIndex);
        String treatyCode = "T" + productType + "C" + caseNo + "P" + planNo + suffix;
        Object[] values = {
                VERSION, "Y", productType, "A", age[0], age[1], payType, focusType,
                planNo, planNo == 1 ? "기본형" : "강화형", 1, treatyCode, treatyCode, 10000000
        };
        for (int index = 0; index < values.length; index++) {
            Object value = values[index];
            if (value instanceof Number) {
                row.createCell(index).setCellValue(((Number) value).doubleValue());
            } else {
                row.createCell(index).setCellValue(String.valueOf(value));
            }
        }
        return rowIndex + 1;
    }

    private String getLongName() {
        StringBuilder text = new StringBuilder();
        for (int index = 0; index < 300; index++) {
            text.append('X');
        }
        return text.toString();
    }
}
