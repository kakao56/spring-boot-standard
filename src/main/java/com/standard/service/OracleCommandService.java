package com.standard.service;

import com.standard.common.constant.Standard;
import com.standard.repository.oracle.OracleEmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Oracle 편집은 한 메소드 안에서 커밋 또는 롤백한다. */
@Service
@RequiredArgsConstructor
@Transactional(Standard.ORACLE_TX)
public class OracleCommandService {
    private final OracleEmployeeRepository repository;

    public long execute(String action, String company, long id, String name) {
        return EmployeeCommand.execute(repository, action, company, id, name);
    }
}
