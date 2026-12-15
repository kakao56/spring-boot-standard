package com.standard.repository.oracle;

import org.springframework.data.jpa.repository.JpaRepository;
import com.standard.entity.Employee;

/** Oracle 사원 편집 */
public interface OracleEmployeeRepository extends JpaRepository<Employee,Long> {}
