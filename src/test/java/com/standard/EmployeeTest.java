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

  @Autowired com.standard.mapper.postgres.PostgresEmployeeMapper postgres;
  @Autowired com.standard.repository.postgres.PostgresEmployeeRepository repository;

  @Test
  void postgresIsIndependent() throws Exception {
    long id = repository.save(new com.standard.entity.Employee("B", "테스트")).getEmpNo();
    try {
      assertEquals(
          1,
          ((Number)
                  postgres
                      .selectEmployeeCount(java.util.Map.of("companyCd", "B"))
                      .get("totalCount"))
              .longValue());
      call(
              "selectEmployeeList",
              """
              {"companyCd":"B","db":"postgres"}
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
        {"companyCd":"A"}
        """;
    String create =
        """
        {"companyCd":"A","empNm":"김테스트"}
        """;
    byte[] response =
        call("insert", create)
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsByteArray();
    long id = json.readTree(response).get("empNo").asLong();
    String key = "{\"companyCd\":\"A\",\"empNo\":\"" + id + "\"}";
    call("selectEmployeeList", company)
        .andExpect(jsonPath("$.pageNo").value(1))
        .andExpect(jsonPath("$.pageSize").value(20))
        .andExpect(jsonPath("$.totalCount").value(1))
        .andExpect(jsonPath("$.list[0].empNm").value("김테스트"));
    assertEquals(
        0,
        ((Number)
                postgres.selectEmployeeCount(java.util.Map.of("companyCd", "A")).get("totalCount"))
            .longValue());
    call(
            "selectEmployeeList",
            """
            {"companyCd":"A","pageNo":"2"}
            """)
        .andExpect(jsonPath("$.totalCount").doesNotExist())
        .andExpect(jsonPath("$.list").isEmpty());
    call("update", key.replace("}", ",\"empNm\":\"수정\"}")).andExpect(status().isOk());
    call("selectEmployeeDetail", key).andExpect(jsonPath("$.empNm").value("수정"));
    byte[] file =
        call(
                "selectEmployeeList",
                """
                {"companyCd":"A","type":"EXCEL","pageNo":"2"}
                """)
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsByteArray();
    try (var book = new XSSFWorkbook(new ByteArrayInputStream(file))) {
      assertEquals("수정", book.getSheetAt(0).getRow(1).getCell(2).getStringCellValue());
    }
    call("delete", key).andExpect(status().isOk());
    call("selectEmployeeDetail", key).andExpect(content().string("{}"));
  }

  @Test
  void validationAndDocs() throws Exception {
    for (String body :
        new String[] {
          "{}",
          "{\"companyCd\":null}",
          "{\"companyCd\":\"  \"}",
          "{\"companyCd\":\"A\",\"pageNo\":\"0\"}",
          "{\"companyCd\":\"A\",\"pageSize\":\"abc\"}"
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
        .andExpect(content().string(org.hamcrest.Matchers.containsString("companyCd")));
  }
}
