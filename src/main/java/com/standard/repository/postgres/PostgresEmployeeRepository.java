package com.standard.repository.postgres;

import com.standard.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

/** Postgres 사원 편집 */
public interface PostgresEmployeeRepository extends JpaRepository<Employee, Long> {}
