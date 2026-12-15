package com.standard.service;

import com.standard.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

/** DB별 서비스 트랜잭션 안에서 수행하는 공통 편집 규칙 */
final class EmployeeCommand {
    static long execute(JpaRepository<Employee,Long> repo, String action, String company, long id, String name) {
        if ("insert".equals(action)) return repo.save(new Employee(company, name)).getEmpNo();
        Employee employee = repo.findById(id)
            .filter(e -> company.equals(e.getCompanyCd()))
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "사원 없음"));
        switch (action) {
            case "update" -> employee.rename(name);
            case "delete" -> repo.delete(employee);
            default -> throw new ResponseStatusException(BAD_REQUEST);
        }
        return id;
    }
}
