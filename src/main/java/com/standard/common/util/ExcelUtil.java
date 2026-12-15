package com.standard.common.util;

import com.standard.common.map.CamelMap;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/** 조회 결과가 없어도 컬럼 제목을 포함한 엑셀을 반환한다. */
public final class ExcelUtil {
  private ExcelUtil() {}

  public static ResponseEntity<byte[]> employees(List<CamelMap> rows) throws IOException {
    try (var book = new SXSSFWorkbook(100);
        var output = new ByteArrayOutputStream()) {
      var sheet = book.createSheet("사원");
      var header = sheet.createRow(0);
      String[] titles = {"사번", "회사 코드", "사원명"};
      String[] keys = {"empNo", "companyCd", "empNm"};
      for (int i = 0; i < titles.length; i++) {
        header.createCell(i).setCellValue(titles[i]);
      }
      int index = 1;
      for (var values : rows) {
        var row = sheet.createRow(index++);
        for (int i = 0; i < keys.length; i++) {
          row.createCell(i).setCellValue(String.valueOf(values.get(keys[i])));
        }
      }
      book.write(output);
      return ResponseEntity.ok()
          .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=employees.xlsx")
          .contentType(
              MediaType.parseMediaType(
                  "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
          .body(output.toByteArray());
    }
  }
}
