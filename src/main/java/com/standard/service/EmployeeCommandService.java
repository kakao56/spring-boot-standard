package com.standard.service;

import static org.springframework.http.HttpStatus.*;

import com.standard.common.constant.Standard;
import com.standard.entity.Employee;
import com.standard.repository.oracle.OracleEmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Oracle 편집은 한 메소드 안에서 커밋 또는 롤백한다. */
@Service
@RequiredArgsConstructor
@Transactional(Standard.ORACLE_TX)
public class EmployeeCommandService {
  private final OracleEmployeeRepository repository;

  public long execute(String action, String company, long id, String name) {
    if ("insert".equals(action)) return repository.save(new Employee(company, name)).getEmpNo();
    Employee employee =
        repository
            .findById(id)
            .filter(e -> company.equals(e.getCompanyCd()))
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "사원 없음"));
    switch (action) {
      case "update" -> employee.rename(name);
      case "delete" -> repository.delete(employee);
      default -> throw new ResponseStatusException(BAD_REQUEST);
    }
    return id;
  }
}
