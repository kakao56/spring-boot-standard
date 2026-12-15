package com.standard.jpa.repository.postgres;

import com.standard.jpa.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

/** Postgres 사원 편집 */
public interface PostgresEmployeeRepository extends JpaRepository<Employee, Long> {}
