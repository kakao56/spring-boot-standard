package com.standard.common.util;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

import com.standard.common.constant.Standard;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.apache.poi.ss.SpreadsheetVersion;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

/** 화면에서 지정한 순서와 셀 형식으로 조회 결과를 내려준다. */
public final class ExcelUtil {
  private ExcelUtil() {}

  public static ResponseEntity<byte[]> download(
      Map<String, Object> pMap, List<Map<String, Object>> rList) throws IOException {
    String filename = filename(pMap);
    List<Map<String, Object>> columns = columns(pMap, rList);
    if (rList.size() >= SpreadsheetVersion.EXCEL2007.getMaxRows()) {
      throw invalid("엑셀 한 시트의 최대 행 수를 초과했습니다.");
    }
    try (var book = new SXSSFWorkbook(Standard.EXCEL_WINDOW);
        var output = new ByteArrayOutputStream()) {
      var sheet = book.createSheet("Sheet1");
      var header = sheet.createRow(0);
      CellStyle title = style(book, HorizontalAlignment.CENTER);
      title.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
      title.setFillPattern(FillPatternType.SOLID_FOREGROUND);
      CellStyle text = style(book, HorizontalAlignment.LEFT);
      CellStyle number = style(book, HorizontalAlignment.RIGHT);
      number.setDataFormat(book.createDataFormat().getFormat("#,##0.###############"));
      CellStyle integer = style(book, HorizontalAlignment.RIGHT);
      integer.setDataFormat(book.createDataFormat().getFormat("#,##0"));
      for (int i = 0; i < columns.size(); i++) {
        Cell cell = header.createCell(i);
        cell.setCellStyle(title);
        cell.setCellValue((String) columns.get(i).get("label"));
        sheet.setColumnWidth(i, 20 * 256);
      }
      int index = 1;
      for (var rMap : rList) {
        var row = sheet.createRow(index++);
        for (int i = 0; i < columns.size(); i++) {
          var column = columns.get(i);
          String key = (String) column.get("key");
          Object value = rMap.get(key);
          boolean numeric = "NUMBER".equals(column.get("type"));
          Cell cell = row.createCell(i);
          cell.setCellStyle(numeric ? number : text);
          if (value == null || value.toString().isEmpty()) {
            continue;
          }
          if (numeric) {
            double n = numericValue(value, key);
            if (n == Math.rint(n)) {
              cell.setCellStyle(integer);
            }
            cell.setCellValue(n);
          } else {
            cell.setCellValue(value.toString());
          }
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

  private static String filename(Map<String, Object> pMap) {
    String name = required(pMap, "pFileName").replaceFirst("(?i)([.]xlsx)+$", "").strip();
    if (name.isBlank()
        || name.equals(".")
        || name.equals("..")
        || name.contains("/")
        || name.contains("\\")
        || name.contains("\"")
        || name.chars().anyMatch(Character::isISOControl)) {
      throw invalid("pFileName 확인 필요");
    }
    return name + ".xlsx";
  }

  /** 요청 키는 조회된 Map에서만 사용하며 SQL에는 조합하지 않는다. */
  private static List<Map<String, Object>> columns(
      Map<String, Object> pMap, List<Map<String, Object>> rList) {
    if (!(pMap.get("pColumns") instanceof List<?> items)
        || items.isEmpty()
        || items.size() > SpreadsheetVersion.EXCEL2007.getMaxColumns()) {
      throw invalid("pColumns 배열 확인 필요");
    }
    List<Map<String, Object>> columns = new ArrayList<>();
    for (Object item : items) {
      if (!(item instanceof Map<?, ?> column)) {
        throw invalid("pColumns 항목은 객체여야 합니다.");
      }
      String key = required(column, "key");
      String label = required(column, "label");
      String type = required(column, "type").toUpperCase(Locale.ROOT);
      if (!type.equals("STRING") && !type.equals("NUMBER")) {
        throw invalid("type은 STRING 또는 NUMBER만 가능합니다.");
      }
      if (!rList.isEmpty() && !rList.get(0).containsKey(key)) {
        throw invalid("조회 결과에 없는 컬럼입니다.");
      }
      columns.add(Map.of("key", key, "label", label, "type", type));
    }
    return columns;
  }

  private static String required(Map<?, ?> map, String key) {
    if (!(map.get(key) instanceof String value)
        || value.isBlank()
        || value.length() > SpreadsheetVersion.EXCEL2007.getMaxTextLength()) {
      throw invalid(key + " 문자열 확인 필요");
    }
    return value.strip();
  }

  /** 엑셀 숫자 정밀도를 벗어난 식별자는 문자열로 내려받도록 안내한다. */
  private static double numericValue(Object value, String key) {
    try {
      BigDecimal decimal = new BigDecimal(value.toString().strip()).stripTrailingZeros();
      double n = decimal.doubleValue();
      if (decimal.precision() <= 15 && Double.isFinite(n) && (n != 0 || decimal.signum() == 0)) {
        return n;
      }
    } catch (ArithmeticException | NumberFormatException ignored) {
      // 잘못된 값은 로그나 응답에 포함하지 않는다.
    }
    throw invalid(key + " 숫자 변환 불가. 식별자는 STRING을 사용하세요.");
  }

  private static CellStyle style(Workbook book, HorizontalAlignment alignment) {
    CellStyle style = book.createCellStyle();
    style.setAlignment(alignment);
    style.setBorderBottom(BorderStyle.THIN);
    style.setBorderTop(BorderStyle.THIN);
    style.setBorderLeft(BorderStyle.THIN);
    style.setBorderRight(BorderStyle.THIN);
    return style;
  }

  private static ResponseStatusException invalid(String reason) {
    return new ResponseStatusException(BAD_REQUEST, reason);
  }
}
