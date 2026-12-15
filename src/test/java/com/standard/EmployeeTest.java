package com.standard;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayInputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@org.springframework.test.context.ActiveProfiles("local")
@SpringBootTest
@AutoConfigureMockMvc
class EmployeeTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    ResultActions call(String db, String path, String body) throws Exception {
        return mvc.perform(post("/api/"+db+"/employee/"+path).contentType("application/json").content(body));
    }

    @ParameterizedTest
    @ValueSource(strings={"oracle","postgres"})
    void roundTrip(String db) throws Exception {
        String company = """
            {"companyCd":"A"}
            """;
        String create = """
            {"companyCd":"A","empNm":"김테스트"}
            """;
        byte[] response = call(db,"insert",create).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsByteArray();
        long id = json.readTree(response).get("empNo").asLong();
        String key = "{\"companyCd\":\"A\",\"empNo\":\""+id+"\"}";
        call(db,"list",company).andExpect(jsonPath("$.totalCount").value(1))
            .andExpect(jsonPath("$.list[0].empNm").value("김테스트"));
        call(db.equals("oracle")?"postgres":"oracle","list",company)
            .andExpect(jsonPath("$.totalCount").value(0)).andExpect(jsonPath("$.list").isEmpty());
        call(db,"list","""
            {"companyCd":"A","pageNo":"2"}
            """).andExpect(jsonPath("$.totalCount").doesNotExist()).andExpect(jsonPath("$.list").isEmpty());
        call(db,"update",key.replace("}",",\"empNm\":\"수정\"}")).andExpect(status().isOk());
        call(db,"detail",key).andExpect(jsonPath("$.empNm").value("수정"));
        byte[] file = call(db,"list","""
            {"companyCd":"A","type":"EXCEL","pageNo":"2"}
            """).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        try (var book = new XSSFWorkbook(new ByteArrayInputStream(file))) {
            assertEquals("수정",book.getSheetAt(0).getRow(1).getCell(2).getStringCellValue());
        }
        call(db,"delete",key).andExpect(status().isOk());
        call(db,"detail",key).andExpect(content().string("{}"));
    }

    @Test
    void validationAndDocs() throws Exception {
        for (String body : new String[]{"{}", "{\"companyCd\":null}", "{\"companyCd\":\"  \"}",
                "{\"companyCd\":\"A\",\"pageNo\":\"0\"}", "{\"companyCd\":\"A\",\"pageSize\":\"abc\"}"}) {
            call("oracle","list",body).andExpect(status().isBadRequest());
        }
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
           .andExpect(content().string(org.hamcrest.Matchers.containsString("companyCd")));
    }
}
