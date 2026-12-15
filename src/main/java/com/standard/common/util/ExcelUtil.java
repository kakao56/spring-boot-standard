package com.standard.common.util;

import com.standard.common.constant.Standard;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/** 조회 결과가 없어도 컬럼 제목을 포함한 엑셀을 반환한다. */
public final class ExcelUtil {
  public record Column(String key, String title) {}

  private ExcelUtil() {}

  public static ResponseEntity<byte[]> download(
      String filename, String sheetName, List<Column> columns, List<? extends Map<String, ?>> rList)
      throws IOException {
    try (var book = new SXSSFWorkbook(Standard.EXCEL_WINDOW);
        var output = new ByteArrayOutputStream()) {
      var sheet = book.createSheet(sheetName);
      var header = sheet.createRow(0);
      for (int i = 0; i < columns.size(); i++) {
        header.createCell(i).setCellValue(columns.get(i).title());
      }
      int index = 1;
      for (var rMap : rList) {
        var row = sheet.createRow(index++);
        for (int i = 0; i < columns.size(); i++) {
          row.createCell(i).setCellValue(Objects.toString(rMap.get(columns.get(i).key()), ""));
        }
      }
      book.write(output);
      return ResponseEntity.ok()
          .header(
              HttpHeaders.CONTENT_DISPOSITION,
              ContentDisposition.attachment()
                  .filename(filename, StandardCharsets.UTF_8)
                  .build()
                  .toString())
          .contentType(MediaType.parseMediaType(Standard.XLSX_CONTENT_TYPE))
          .body(output.toByteArray());
    }
  }
}
