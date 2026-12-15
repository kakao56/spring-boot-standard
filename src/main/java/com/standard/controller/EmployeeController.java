package com.standard.controller;

import static com.standard.common.constant.Standard.EXCEL;
import static com.standard.common.util.MapUtil.checkNull;
import static com.standard.common.util.MapUtil.getString;

import com.standard.common.util.CamelMap;
import com.standard.common.util.ExcelUtil;
import com.standard.common.util.PageUtil;
import com.standard.jpa.service.EmployeeCommandService;
import com.standard.mybatis.service.EmployeeQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 사원 API의 파라미터는 JSON 본문에서 받는다. */
@Tag(name = "사원", description = "본문 값은 모두 문자열")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employee")
public class EmployeeController {
  private static final List<ExcelUtil.Column> EMPLOYEE_COLUMNS =
      List.of(
          new ExcelUtil.Column("empNo", "사번"),
          new ExcelUtil.Column("companyCd", "회사 코드"),
          new ExcelUtil.Column("empNm", "사원명"));

  private final EmployeeQueryService query;
  private final EmployeeCommandService command;

  /** 사원 목록 조회 */
  @PostMapping("/selectEmployeeList")
  @Operation(
      summary = "사원 목록 조회",
      description = "사원명 일치 검색, pType이 EXCEL이면 전체 다운로드 필수 항목은 pCompanyCd",
      requestBody =
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              content =
                  @Content(
                      mediaType = "application/json",
                      examples =
                          @ExampleObject(
                              value =
                                  """
{
  "pCompanyCd": "1000",
  "pEmpNm": "",
  "pPageNo": "1",
  "pPageSize": "20",
  "pType": ""
}
"""))))
  public ResponseEntity<?> selectEmployeeList(@RequestBody Map<String, String> paramMap)
      throws IOException {
    List<String> checkList = List.of("pCompanyCd");
    if (checkNull(paramMap, checkList)) {
      return ResponseEntity.badRequest().body(checkList);
    }

    Map<String, Object> queryMap = new HashMap<>();
    queryMap.put("pCompanyCd", getString(paramMap, "pCompanyCd"));
    queryMap.put("pEmpNm", getString(paramMap, "pEmpNm"));
    String type = getString(paramMap, "pType");
    if (EXCEL.equalsIgnoreCase(type)) {
      return ExcelUtil.download(
          "employees.xlsx", "사원", EMPLOYEE_COLUMNS, query.selectEmployeeExcelList(queryMap));
    }

    int page = PageUtil.setPaging(paramMap, queryMap);
    Map<String, Object> rMap = new HashMap<>();
    rMap.put("pageNo", page);
    rMap.put("pageSize", queryMap.get("pPageSize"));
    long totalCount = 0;
    if (page == 1) {
      totalCount = query.selectEmployeeCount(queryMap);
      rMap.put("totalCount", totalCount);
    }
    List<CamelMap> rList =
        page > 1 || totalCount > 0 ? query.selectEmployeeList(queryMap) : new ArrayList<>();
    rMap.put("list", rList);
    return ResponseEntity.ok(rMap);
  }

  /** 사원 상세 조회 */
  @PostMapping("/selectEmployeeDetail")
  @Operation(
      summary = "사원 상세 조회",
      description = "회사 코드와 사번으로 조회한다. 필수 항목은 pCompanyCd, pEmpNo",
      requestBody =
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              content =
                  @Content(
                      mediaType = "application/json",
                      examples =
                          @ExampleObject(
                              value =
                                  """
{
  "pCompanyCd": "1000",
  "pEmpNo": "1"
}
"""))))
  public ResponseEntity<?> selectEmployeeDetail(@RequestBody Map<String, String> paramMap) {
    List<String> checkList = List.of("pCompanyCd", "pEmpNo");
    if (checkNull(paramMap, checkList)) {
      return ResponseEntity.badRequest().body(checkList);
    }
    return ResponseEntity.ok(query.selectEmployeeDetail(paramMap));
  }

  /** 사원 등록 */
  @PostMapping("/insertEmployee")
  @Operation(
      summary = "사원 등록",
      description = "사번을 자동 생성한다. 필수 항목은 pCompanyCd, pEmpNm",
      requestBody =
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              content =
                  @Content(
                      mediaType = "application/json",
                      examples =
                          @ExampleObject(
                              value =
                                  """
{
  "pCompanyCd": "1000",
  "pEmpNm": "홍길동"
}
"""))))
  public ResponseEntity<?> insertEmployee(@RequestBody Map<String, String> paramMap) {
    List<String> checkList = List.of("pCompanyCd", "pEmpNm");
    if (checkNull(paramMap, checkList)) {
      return ResponseEntity.badRequest().body(checkList);
    }
    return ResponseEntity.ok(command.insertEmployee(paramMap));
  }

  /** 사원 수정 */
  @PostMapping("/updateEmployee")
  @Operation(
      summary = "사원 수정",
      description = "사원명을 변경한다. 필수 항목은 pCompanyCd, pEmpNo, pEmpNm",
      requestBody =
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              content =
                  @Content(
                      mediaType = "application/json",
                      examples =
                          @ExampleObject(
                              value =
                                  """
{
  "pCompanyCd": "1000",
  "pEmpNo": "1",
  "pEmpNm": "홍길동"
}
"""))))
  public ResponseEntity<?> updateEmployee(@RequestBody Map<String, String> paramMap) {
    List<String> checkList = List.of("pCompanyCd", "pEmpNo", "pEmpNm");
    if (checkNull(paramMap, checkList)) {
      return ResponseEntity.badRequest().body(checkList);
    }
    return ResponseEntity.ok(command.updateEmployee(paramMap));
  }

  /** 사원 삭제 */
  @PostMapping("/deleteEmployee")
  @Operation(
      summary = "사원 삭제",
      description = "회사에 속한 사원을 삭제한다. 필수 항목은 pCompanyCd, pEmpNo",
      requestBody =
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              content =
                  @Content(
                      mediaType = "application/json",
                      examples =
                          @ExampleObject(
                              value =
                                  """
{
  "pCompanyCd": "1000",
  "pEmpNo": "1"
}
"""))))
  public ResponseEntity<?> deleteEmployee(@RequestBody Map<String, String> paramMap) {
    List<String> checkList = List.of("pCompanyCd", "pEmpNo");
    if (checkNull(paramMap, checkList)) {
      return ResponseEntity.badRequest().body(checkList);
    }
    return ResponseEntity.ok(command.deleteEmployee(paramMap));
  }
}
