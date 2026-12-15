package com.standard.jpa.service;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import com.standard.common.constant.Standard;
import com.standard.common.util.MapUtil;
import com.standard.jpa.entity.oracle.Employee;
import com.standard.jpa.repository.oracle.OracleEmployeeRepository;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Oracle 편집은 한 메소드 안에서 커밋 또는 롤백한다. */
@Service
@RequiredArgsConstructor
@Transactional(Standard.ORACLE_TX)
public class EmployeeCommandService {
  private final OracleEmployeeRepository oracleEmployeeRepository;

  /** 사원을 등록하고 생성된 사번을 반환한다. */
  public Map<String, Long> insertEmployee(Map<String, String> paramMap) {
    Employee employee =
        Employee.builder()
            .companyCd(field(paramMap, "pCompanyCd", 30))
            .empNm(field(paramMap, "pEmpNm", 100))
            .build();
    return Map.of("empNo", oracleEmployeeRepository.save(employee).getEmpNo());
  }

  /** 사원명을 변경한다. */
  public Map<String, Long> updateEmployee(Map<String, String> paramMap) {
    String name = field(paramMap, "pEmpNm", 100);
    Employee employee = selectEmployee(paramMap);
    employee.rename(name);
    return Map.of("empNo", employee.getEmpNo());
  }

  /** 요청한 회사 소속 사원만 삭제한다. */
  public Map<String, Long> deleteEmployee(Map<String, String> paramMap) {
    Employee employee = selectEmployee(paramMap);
    oracleEmployeeRepository.delete(employee);
    return Map.of("empNo", employee.getEmpNo());
  }

  private Employee selectEmployee(Map<String, String> paramMap) {
    String company = field(paramMap, "pCompanyCd", 30);
    return oracleEmployeeRepository
        .findById(MapUtil.getLong(paramMap, "pEmpNo"))
        .filter(e -> company.equals(e.getCompanyCd()))
        .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "사원 없음"));
  }

  private static String field(Map<String, String> paramMap, String key, int maxLength) {
    String value = MapUtil.getString(paramMap, key);
    if (value.length() > maxLength) {
      throw new ResponseStatusException(BAD_REQUEST, key + " 길이 초과");
    }
    return value;
  }
}
