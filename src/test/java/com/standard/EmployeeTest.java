package com.standard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayInputStream;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@org.springframework.test.context.ActiveProfiles("local")
@SpringBootTest
@AutoConfigureMockMvc
class EmployeeTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;

  ResultActions call(String path, String body) throws Exception {
    return mvc.perform(post("/api/employee/" + path).contentType("application/json").content(body));
  }

  @Autowired
  @org.springframework.beans.factory.annotation.Qualifier("oracleSession")
  org.apache.ibatis.session.SqlSessionFactory oracleSession;

  @Autowired
  @org.springframework.beans.factory.annotation.Qualifier("postgresSession")
  org.apache.ibatis.session.SqlSessionFactory postgresSession;

  @Autowired com.standard.mybatis.mapper.postgresql.PostgreSqlProbeMapper postgreSqlProbeMapper;

  @Test
  void postgresIsIndependent() {
    String employee = "com.standard.mybatis.mapper.oracle.OracleEmployeeMapper.selectEmployeeList";
    String probe = "com.standard.mybatis.mapper.postgresql.PostgreSqlProbeMapper.selectProbe";
    var oracle = oracleSession.getConfiguration();
    var postgres = postgresSession.getConfiguration();
    assertEquals(true, oracle.hasStatement(employee));
    assertEquals(false, postgres.hasStatement(employee));
    assertEquals(false, oracle.hasStatement(probe));
    assertEquals(true, postgres.hasStatement(probe));
    assertEquals(1, postgreSqlProbeMapper.selectProbe());
  }

  @Autowired com.standard.mybatis.service.EmployeeQueryService query;

  @Test
  void mappedValuesPreserveTypesAndInputKeys() {
    var params = new java.util.HashMap<String, Object>();
    params.put("RAW_KEY", "  Ab_C  ");
    var rMap = postgreSqlProbeMapper.selectMapProbe(params);
    assertEquals(java.util.HashMap.class, rMap.getClass());
    assertEquals("  Ab_C  ", rMap.get("textValue"));
    assertEquals(42, rMap.get("itemCount"));
    assertEquals(true, rMap.containsKey("emptyValue"));
    assertEquals(null, rMap.get("emptyValue"));
    assertEquals("A", rMap.get("aCd"));
    assertEquals(7, rMap.get("xId"));
    assertEquals("alias", rMap.get("alreadyCamel"));
    assertEquals(java.util.Map.of("RAW_KEY", "  Ab_C  "), params);
  }

  @Test
  void onlyJdbcColumnsAreConverted() throws Exception {
    var request = java.util.Map.of("pCompanyCd", "CAMEL", "pEmpNm", "test");
    var response =
        call("insertEmployee", json.writeValueAsString(request))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsByteArray();
    String id = json.readTree(response).get("empNo").asText();
    var rMap = query.selectEmployeeDetail(java.util.Map.of("pCompanyCd", "CAMEL", "pEmpNo", id));
    assertEquals(id, rMap.get("empNo").toString());
    assertEquals(false, rMap.containsKey("EMP_NO"));
    assertEquals(java.util.HashMap.class, rMap.getClass());
    rMap.put("EMP_NO", "service");
    rMap.put("emp_no", "another");
    assertEquals("another", rMap.remove("emp_no"));
    rMap.putAll(java.util.Map.of("my_KEY", 42));
    rMap.put("NULL_VALUE", null);
    assertEquals(id, rMap.get("empNo").toString());
    assertEquals("service", rMap.get("EMP_NO"));
    assertEquals(42, rMap.get("my_KEY"));
    assertEquals(true, rMap.containsKey("NULL_VALUE"));
    assertEquals(null, rMap.get("NULL_VALUE"));
  }

  @Test
  void malformedJson() throws Exception {
    call("insertEmployee", "{")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").exists());
  }

  @Test
  void roundTrip() throws Exception {
    String company =
        """
        {"pCompanyCd":"A"}
        """;
    String create =
        """
        {"pCompanyCd":"A","pEmpNm":"김테스트"}
        """;
    byte[] response =
        call("insertEmployee", create)
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsByteArray();
    long id = json.readTree(response).get("empNo").asLong();
    org.junit.jupiter.api.Assertions.assertTrue(id > 0);
    String key = "{\"pCompanyCd\":\"A\",\"pEmpNo\":\"" + id + "\"}";
    call("selectEmployeeList", company)
        .andExpect(jsonPath("$.pageNo").value(1))
        .andExpect(jsonPath("$.pageSize").value(20))
        .andExpect(jsonPath("$.totalCount").value(1))
        .andExpect(jsonPath("$.list[0].empNm").value("김테스트"));
    call(
            "selectEmployeeList",
            """
            {"pCompanyCd":"A","pPageNo":"2"}
            """)
        .andExpect(jsonPath("$.totalCount").doesNotExist())
        .andExpect(jsonPath("$.list").isEmpty());
    call("updateEmployee", key.replace("}", ",\"pEmpNm\":\"수정\"}")).andExpect(status().isOk());
    call("selectEmployeeDetail", key).andExpect(jsonPath("$.empNm").value("수정"));
    byte[] file =
        call(
                "selectEmployeeList",
                """
{"pCompanyCd":"A","pType":"EXCEL","pPageNo":2,"pFileName":"사원목록","pColumns":[{"key":"empNo","label":"사번","type":"NUMBER"},{"key":"companyCd","label":"Code","type":"STRING"},{"key":"empNm","label":"이름","type":"STRING"}]}
""")
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsByteArray();
    try (var book = new XSSFWorkbook(new ByteArrayInputStream(file))) {
      assertEquals("사번", book.getSheetAt(0).getRow(0).getCell(0).getStringCellValue());
      assertEquals(
          org.apache.poi.ss.usermodel.CellType.NUMERIC,
          book.getSheetAt(0).getRow(1).getCell(0).getCellType());
      assertEquals("수정", book.getSheetAt(0).getRow(1).getCell(2).getStringCellValue());
    }
    call("deleteEmployee", key).andExpect(status().isOk());
    call("selectEmployeeDetail", key).andExpect(content().string("{}"));
  }

  @Test
  void requiredKeysAndNumericValidation() throws Exception {
    call(
            "updateEmployee",
            """
            {"pCompanyCd":"A","pEmpNo":"1"}
            """)
        .andExpect(status().isBadRequest())
        .andExpect(
            content()
                .string(
                    """
                    ["pCompanyCd","pEmpNo","pEmpNm"]
                    """
                        .strip()));
    call(
            "selectEmployeeDetail",
            """
            {"pCompanyCd":"A","pEmpNo":"abc"}
            """)
        .andExpect(status().isBadRequest());
    call(
            "selectEmployeeList",
            """
            {"pCompanyCd":"A","pPageSize":"1001"}
            """)
        .andExpect(status().isBadRequest());
  }

  @Test
  void ordinaryTypesKeepRowOrderAndFilters() throws Exception {
    String first =
        """
        {"pCompanyCd":"SORT","pEmpNm":"Z"}
        """;
    String second =
        """
        {"pCompanyCd":"SORT","pEmpNm":"A"}
        """;
    call("insertEmployee", first).andExpect(status().isOk());
    call("insertEmployee", second).andExpect(status().isOk());
    call(
            "selectEmployeeList",
            """
            {"pCompanyCd":"SORT","pType":"OTHER"}
            """)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalCount").value(2))
        .andExpect(jsonPath("$.list[0].empNm").value("Z"))
        .andExpect(jsonPath("$.list[1].empNm").value("A"));
    call("selectEmployeeList", second)
        .andExpect(jsonPath("$.totalCount").value(1))
        .andExpect(jsonPath("$.list[0].empNm").value("A"));
    byte[] file =
        call(
                "selectEmployeeList",
                """
{"pCompanyCd":"SORT","pEmpNm":"Z","pType":"excel","pFileName":"사원목록","pColumns":[{"key":"empNo","label":"사번","type":"NUMBER"},{"key":"companyCd","label":"Code","type":"STRING"},{"key":"empNm","label":"이름","type":"STRING"}]}
""")
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsByteArray();
    try (var book = new XSSFWorkbook(new ByteArrayInputStream(file))) {
      assertEquals(2, book.getSheetAt(0).getPhysicalNumberOfRows());
      assertEquals("Z", book.getSheetAt(0).getRow(1).getCell(2).getStringCellValue());
    }
  }

  @Test
  void validationAndDocs() throws Exception {
    call(
            "selectEmployeeList",
            """
{"pCompanyCd":"A","pType":"EXCEL","pFileName":"test","pColumns":[]}
""")
        .andExpect(status().isBadRequest());
    for (String body :
        new String[] {
          "{}",
          "{\"pCompanyCd\":null}",
          "{\"pCompanyCd\":\"  \"}",
          "{\"pCompanyCd\":\"A\",\"pPageNo\":\"0\"}",
          "{\"pCompanyCd\":\"A\",\"pPageSize\":\"abc\"}"
        }) {
      call("selectEmployeeList", body).andExpect(status().isBadRequest());
    }
    mvc.perform(get("/v3/api-docs"))
        .andExpect(
            jsonPath(
                    "$.paths['/api/employee/selectEmployeeList'].post.requestBody.content['application/json'].example.pPageNo")
                .value(1))
        .andExpect(
            content()
                .string(
                    org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("pColumns"))))
        .andExpect(status().isOk())
        .andExpect(
            jsonPath("$.paths['/api/employee/selectEmployeeList'].post.operationId")
                .value("selectEmployeeList"))
        .andExpect(
            jsonPath("$.paths['/api/employee/selectEmployeeDetail'].post.operationId")
                .value("selectEmployeeDetail"))
        .andExpect(
            content()
                .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("{db}"))))
        .andExpect(content().string(org.hamcrest.Matchers.containsString("pCompanyCd")));
  }
}
