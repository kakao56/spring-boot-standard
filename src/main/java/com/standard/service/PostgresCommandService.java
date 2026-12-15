package com.standard.service;

import com.standard.common.constant.Standard;
import com.standard.repository.postgres.PostgresEmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Postgres 편집은 한 메소드 안에서 커밋 또는 롤백한다. */
@Service
@RequiredArgsConstructor
@Transactional(Standard.POSTGRES_TX)
public class PostgresCommandService {
    private final PostgresEmployeeRepository repository;

    public long execute(String action, String company, long id, String name) {
        return EmployeeCommand.execute(repository, action, company, id, name);
    }
}
