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

  @Autowired com.standard.mybatis.mapper.postgres.PostgresEmployeeMapper postgres;
  @Autowired com.standard.jpa.repository.postgres.PostgresEmployeeRepository repository;

  @Test
  void postgresIsIndependent() throws Exception {
    long id =
        repository
            .save(com.standard.jpa.entity.Employee.builder().companyCd("B").empNm("테스트").build())
            .getEmpNo();
    try {
      assertEquals(
          1,
          ((Number)
                  postgres
                      .selectEmployeeCount(java.util.Map.of("pCompanyCd", "B"))
                      .get("totalCount"))
              .longValue());
      call(
              "selectEmployeeList",
              """
              {"pCompanyCd":"B","db":"postgres"}
              """)
          .andExpect(jsonPath("$.totalCount").value(0));
    } finally {
      repository.deleteById(id);
    }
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
    assertEquals(
        0,
        ((Number)
                postgres.selectEmployeeCount(java.util.Map.of("pCompanyCd", "A")).get("totalCount"))
            .longValue());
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
                {"pCompanyCd":"A","pType":"EXCEL","pPageNo":"2"}
                """)
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsByteArray();
    try (var book = new XSSFWorkbook(new ByteArrayInputStream(file))) {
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
                {"pCompanyCd":"SORT","pEmpNm":"Z","pType":"excel"}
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
