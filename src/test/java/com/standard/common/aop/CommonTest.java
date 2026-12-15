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
            java.util.Map.of(
                "pFileName",
                "비고.xlsx",
                "pColumns",
                List.of(java.util.Map.of("key", "memo", "label", "설명", "type", "STRING"))),
            List.of(data));
    try (var book = new XSSFWorkbook(new ByteArrayInputStream(result.getBody()))) {
      var sheet = book.getSheetAt(0);
      assertEquals("설명", sheet.getRow(0).getCell(0).getStringCellValue());
      assertEquals("", sheet.getRow(1).getCell(0).getStringCellValue());
    }
  }
}
