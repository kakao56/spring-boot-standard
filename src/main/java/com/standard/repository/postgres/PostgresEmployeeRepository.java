package com.standard.repository.postgres;

import org.springframework.data.jpa.repository.JpaRepository;
import com.standard.entity.Employee;

/** Postgres 사원 편집 */
public interface PostgresEmployeeRepository extends JpaRepository<Employee,Long> {}
