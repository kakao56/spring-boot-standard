package com.standard.common.aop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.standard.common.util.ExcelUtil;
import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

class CommonTest {
  @Test
  void maskSensitiveKeys() {
    var params =
        Map.of("pNewKey", "hello\nworld", "pAccess_Token", "secret", "pPassword", "secret");
    var safe = LoggingAspect.safeParams(params, true);
    assertEquals("hello world", safe.get("pNewKey"));
    assertEquals("***", safe.get("pAccess_Token"));
    assertEquals("***", safe.get("pPassword"));
    assertEquals("***", LoggingAspect.safeParams(params, false).get("pNewKey"));
  }

  @Test
  void blankExcelCells() throws Exception {
    var data = new HashMap<String, Object>();
    data.put("memo", null);
    var result =
        ExcelUtil.download(
            Map.of(
                "pFileName",
                "비고.xlsx",
                "pColumns",
                List.of(Map.of("key", "memo", "label", "설명", "type", "STRING"))),
            List.of(data));
    try (var book = new XSSFWorkbook(new ByteArrayInputStream(result.getBody()))) {
      var sheet = book.getSheetAt(0);
      assertEquals("설명", sheet.getRow(0).getCell(0).getStringCellValue());
      assertEquals(
          org.apache.poi.ss.usermodel.CellType.BLANK, sheet.getRow(1).getCell(0).getCellType());
    }
  }

  @Test
  void onlyNumberCreatesNumericCells() throws Exception {
    var missing = Map.of("key", "code", "label", "코드");
    var nullable = new HashMap<String, Object>(missing);
    nullable.put("type", null);
    var columns =
        List.of(
            missing,
            nullable,
            Map.of("key", "code", "label", "기타", "type", "OTHER"),
            Map.of("key", "code", "label", "숫자", "type", "number"));
    var result =
        ExcelUtil.download(
            Map.of("pFileName", "코드", "pColumns", columns), List.of(Map.of("code", "0010")));
    try (var book = new XSSFWorkbook(new ByteArrayInputStream(result.getBody()))) {
      assertEquals(1, book.getNumberOfSheets());
      var row = book.getSheetAt(0).getRow(1);
      for (int i = 0; i < 3; i++) {
        assertEquals("0010", row.getCell(i).getStringCellValue());
      }
      assertEquals(10.0, row.getCell(3).getNumericCellValue());
    }
  }
}
