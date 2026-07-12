package com.bomin.todo.recommend;

import com.bomin.todo.recommend.model.RecommendPlan;
import com.bomin.todo.recommend.service.RecommendExcelService;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RecommendExcelServiceTest {
    @Test
    void readsOneSheetAndKeepsExcelRowNumber() throws Exception {
        byte[] fileBytes = createFile();
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "recommend.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                fileBytes
        );
        RecommendExcelService service = new RecommendExcelService();

        List<RecommendPlan> rows = service.read(file);

        assertEquals(1, rows.size());
        assertEquals(2, rows.get(0).getExcelRow());
        assertEquals("D109MAIN007", rows.get(0).getTreatyCode());
        assertEquals(10000000L, rows.get(0).getJoinAmount());
    }

    private byte[] createFile() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("RECOMMEND_PLAN");
            String[] headers = {
                    "versionNo", "useYn", "productType", "gender", "ageFrom", "ageTo",
                    "payType", "focusType", "planNo", "planName", "sortNo", "treatyCode",
                    "treatyName", "joinAmount"
            };
            Row header = sheet.createRow(0);
            for (int index = 0; index < headers.length; index++) {
                header.createCell(index).setCellValue(headers[index]);
            }
            Object[] values = {
                    "TEST_V1", "Y", "109", "M", 41, 45, "MID", "CANCER",
                    1, "기본형", 1, "D109MAIN007", "주보험", 10000000
            };
            Row data = sheet.createRow(1);
            for (int index = 0; index < values.length; index++) {
                Object value = values[index];
                if (value instanceof Number) {
                    data.createCell(index).setCellValue(((Number) value).doubleValue());
                } else {
                    data.createCell(index).setCellValue(String.valueOf(value));
                }
            }
            workbook.write(output);
            return output.toByteArray();
        }
    }
}
