package com.standard.controller;

import static com.standard.common.constant.Standard.EXCEL;
import static com.standard.common.constant.Standard.LIST;
import static com.standard.common.constant.Standard.MAX_SIZE;
import static com.standard.common.constant.Standard.PAGE_SIZE;
import static com.standard.common.util.MapUtil.checkNull;
import static com.standard.common.util.MapUtil.getInteger;
import static com.standard.common.util.MapUtil.getString;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

import com.standard.common.util.CamelMap;
import com.standard.common.util.ExcelUtil;
import com.standard.service.EmployeeCommandService;
import com.standard.service.EmployeeQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** 사원 API의 파라미터는 JSON 본문에서 받는다. */
@Tag(name = "사원", description = "본문 값은 모두 문자열")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employee")
public class EmployeeController {
  private final EmployeeQueryService query;
  private final EmployeeCommandService command;

  /** 첫 페이지에서만 전체 건수를 확인한다. */
  @PostMapping("/selectEmployeeList")
  @Operation(
      summary = "사원 목록 조회",
      description = "회사별 사원 조회. empNm은 일치 검색, EXCEL은 전체 다운로드",
      requestBody =
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              content =
                  @Content(
                      mediaType = "application/json",
                      examples =
                          @ExampleObject(
                              value =
                                  """
{"companyCd":"1000","empNm":"","pageNo":"1","pageSize":"20","type":"LIST"}
"""))))
  public ResponseEntity<?> selectEmployeeList(@RequestBody Map<String, String> paramMap)
      throws IOException {
    require(paramMap, List.of("companyCd"));
    Map<String, Object> params = new HashMap<>();
    params.put("companyCd", getString(paramMap, "companyCd"));
    params.put("empNm", getString(paramMap, "empNm"));
    String type = getString(paramMap, "type");
    if (EXCEL.equalsIgnoreCase(type)) {
      return ExcelUtil.employees(query.selectEmployeeExcelList(params));
    }
    if (!type.isEmpty() && !LIST.equalsIgnoreCase(type)) {
      throw invalid("type");
    }

    int page = getInteger(paramMap, "pageNo", 1);
    int size = getInteger(paramMap, "pageSize", PAGE_SIZE);
    if (page < 1 || size < 1 || size > MAX_SIZE) {
      throw invalid("pageNo / pageSize");
    }
    params.put("offset", (page - 1L) * size);
    params.put("pageSize", size);

    Long total = page == 1 ? query.selectEmployeeCount(params) : null;
    List<CamelMap> rows = page > 1 || total > 0 ? query.selectEmployeeList(params) : List.of();
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("pageNo", page);
    result.put("pageSize", size);
    if (total != null) {
      result.put("totalCount", total);
    }
    result.put("list", rows);
    return ResponseEntity.ok(result);
  }

  /** 단건 조회 결과가 없으면 빈 객체를 반환한다. */
  @PostMapping("/selectEmployeeDetail")
  @Operation(
      summary = "사원 상세 조회",
      description = "회사 코드와 사번으로 조회한다.",
      requestBody =
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              content =
                  @Content(
                      mediaType = "application/json",
                      examples =
                          @ExampleObject(
                              value =
                                  """
                                  {"companyCd":"1000","empNo":"1"}
                                  """))))
  public ResponseEntity<CamelMap> selectEmployeeDetail(@RequestBody Map<String, String> paramMap) {
    require(paramMap, List.of("companyCd", "empNo"));
    return ResponseEntity.ok(
        query.selectEmployeeDetail(
            Map.of("companyCd", getString(paramMap, "companyCd"), "empNo", id(paramMap))));
  }

  /** 사원 등록 */
  @PostMapping("/insert")
  @Operation(
      summary = "사원 등록",
      description = "사번을 자동 생성한다.",
      requestBody =
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              content =
                  @Content(
                      mediaType = "application/json",
                      examples =
                          @ExampleObject(
                              value =
                                  """
                                  {"companyCd":"1000", "empNm":"홍길동"}
                                  """))))
  public ResponseEntity<Map<String, Long>> insert(@RequestBody Map<String, String> paramMap) {
    require(paramMap, List.of("companyCd", "empNm"));
    return edit("insert", paramMap, 0);
  }

  /** 사원 수정 */
  @PostMapping("/update")
  @Operation(
      summary = "사원 수정",
      description = "사원명을 변경한다.",
      requestBody =
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              content =
                  @Content(
                      mediaType = "application/json",
                      examples =
                          @ExampleObject(
                              value =
                                  """
                                  {"companyCd":"1000", "empNo":"1", "empNm":"홍길동"}
                                  """))))
  public ResponseEntity<Map<String, Long>> update(@RequestBody Map<String, String> paramMap) {
    require(paramMap, List.of("companyCd", "empNo", "empNm"));
    return edit("update", paramMap, id(paramMap));
  }

  /** 사원 삭제 */
  @PostMapping("/delete")
  @Operation(
      summary = "사원 삭제",
      description = "회사에 속한 사원을 삭제한다.",
      requestBody =
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              content =
                  @Content(
                      mediaType = "application/json",
                      examples =
                          @ExampleObject(
                              value =
                                  """
                                  {"companyCd":"1000", "empNo":"1"}
                                  """))))
  public ResponseEntity<Map<String, Long>> delete(@RequestBody Map<String, String> paramMap) {
    require(paramMap, List.of("companyCd", "empNo"));
    return edit("delete", paramMap, id(paramMap));
  }

  private ResponseEntity<Map<String, Long>> edit(String action, Map<String, String> map, long id) {
    String company = getString(map, "companyCd");
    String name = getString(map, "empNm");
    if (company.length() > 30 || name.length() > 100) {
      throw invalid("입력 길이");
    }
    long result = command.execute(action, company, id, name);
    return ResponseEntity.ok(Map.of("empNo", result));
  }

  private static long id(Map<String, String> map) {
    try {
      long value = Long.parseLong(getString(map, "empNo"));
      if (value > 0) {
        return value;
      }
    } catch (NumberFormatException ignored) {
      // 형식과 범위 오류를 동일한 400 응답으로 처리한다.
    }
    throw invalid("empNo");
  }

  private static void require(Map<String, String> map, List<String> keys) {
    if (checkNull(map, keys)) {
      throw invalid("필수값 " + keys);
    }
  }

  private static ResponseStatusException invalid(String field) {
    return new ResponseStatusException(BAD_REQUEST, field + " 확인 필요");
  }
}
