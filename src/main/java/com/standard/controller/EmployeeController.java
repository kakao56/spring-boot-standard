package com.standard.controller;

import static com.standard.common.constant.Standard.EXCEL;
import static com.standard.common.util.MapUtil.checkNull;
import static com.standard.common.util.MapUtil.getString;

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
@Tag(name = "사원", description = "요청은 JSON 객체이며 pColumns는 배열입니다.")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employee")
public class EmployeeController {
  private final EmployeeQueryService query;
  private final EmployeeCommandService command;

  /** 사원 목록 조회 */
  @PostMapping("/selectEmployeeList")
  @Operation(
      summary = "사원 목록 조회",
      description = "pCompanyCd 필수. 엑셀 전체 다운로드 시 pFileName, pColumns 필수.",
      requestBody =
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              content =
                  @Content(
                      mediaType = "application/json",
                      examples = {
                        @ExampleObject(
                            name = "목록",
                            value =
                                """
{
  "pCompanyCd": "1000",
  "pEmpNm": "",
  "pPageNo": 1,
  "pPageSize": 20
}
"""),
                        @ExampleObject(
                            name = "엑셀",
                            value =
                                """
{
  "pCompanyCd": "1000",
  "pEmpNm": "",
  "pType": "EXCEL",
  "pFileName": "사원목록",
  "pColumns": [
    {"key": "empNo", "label": "사번", "type": "NUMBER"},
    {"key": "empNm", "label": "Name", "type": "STRING"},
    {"key": "companyCd", "label": "회사 코드", "type": "STRING"}
  ]
}
""")
                      })))
  public ResponseEntity<?> selectEmployeeList(@RequestBody Map<String, Object> pMap)
      throws IOException {
    List<String> checkList = List.of("pCompanyCd");
    if (checkNull(pMap, checkList)) {
      return ResponseEntity.badRequest().body(checkList);
    }

    pMap.put("pCompanyCd", getString(pMap, "pCompanyCd"));
    pMap.put("pEmpNm", getString(pMap, "pEmpNm"));
    if (EXCEL.equalsIgnoreCase(getString(pMap, "pType"))) {
      List<Map<String, Object>> rList = query.selectEmployeeExcelList(pMap);
      return ExcelUtil.download(pMap, rList);
    }

    int page = PageUtil.setPaging(pMap);
    Map<String, Object> rMap = new HashMap<>();
    rMap.put("pageNo", page);
    rMap.put("pageSize", pMap.get("pPageSize"));
    long totalCount = 0;
    if (page == 1) {
      totalCount = query.selectEmployeeCount(pMap);
      rMap.put("totalCount", totalCount);
    }
    List<Map<String, Object>> rList =
        page > 1 || totalCount > 0 ? query.selectEmployeeList(pMap) : new ArrayList<>();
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
  public ResponseEntity<?> selectEmployeeDetail(@RequestBody Map<String, Object> pMap) {
    List<String> checkList = List.of("pCompanyCd", "pEmpNo");
    if (checkNull(pMap, checkList)) {
      return ResponseEntity.badRequest().body(checkList);
    }
    return ResponseEntity.ok(query.selectEmployeeDetail(pMap));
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
  public ResponseEntity<?> insertEmployee(@RequestBody Map<String, Object> pMap) {
    List<String> checkList = List.of("pCompanyCd", "pEmpNm");
    if (checkNull(pMap, checkList)) {
      return ResponseEntity.badRequest().body(checkList);
    }
    return ResponseEntity.ok(command.insertEmployee(pMap));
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
  public ResponseEntity<?> updateEmployee(@RequestBody Map<String, Object> pMap) {
    List<String> checkList = List.of("pCompanyCd", "pEmpNo", "pEmpNm");
    if (checkNull(pMap, checkList)) {
      return ResponseEntity.badRequest().body(checkList);
    }
    return ResponseEntity.ok(command.updateEmployee(pMap));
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
  public ResponseEntity<?> deleteEmployee(@RequestBody Map<String, Object> pMap) {
    List<String> checkList = List.of("pCompanyCd", "pEmpNo");
    if (checkNull(pMap, checkList)) {
      return ResponseEntity.badRequest().body(checkList);
    }
    return ResponseEntity.ok(command.deleteEmployee(pMap));
  }
}
