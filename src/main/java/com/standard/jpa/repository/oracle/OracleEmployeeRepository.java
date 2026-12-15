package com.standard.jpa.repository.oracle;

import com.standard.jpa.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

/** Oracle 사원 편집 */
public interface OracleEmployeeRepository extends JpaRepository<Employee, Long> {}
