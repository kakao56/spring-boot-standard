package com.standard.service;

import com.standard.mapper.*;
import com.standard.mapper.oracle.OracleEmployeeMapper;
import com.standard.mapper.postgres.PostgresEmployeeMapper;
import com.standard.common.map.CamelMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.*;

/** 명시적인 트랜잭션 없이 MyBatis로 조회한다. */
@Service
@Slf4j
@RequiredArgsConstructor
public class EmployeeQueryService {
    private final OracleEmployeeMapper oracle;
    private final PostgresEmployeeMapper postgres;

    private EmployeeMapper mapper(String db) {
        return switch (db) {
            case "oracle" -> oracle;
            case "postgres" -> postgres;
            default -> throw new IllegalArgumentException("DB 오류");
        };
    }

    public long count(String db, Map<String,Object> params) {
        long total = mapper(db).selectCount(params);
        log.info("Total Count = {}", total);
        return total;
    }

    public List<CamelMap> list(String db, Map<String,Object> params) {
        var rows = mapper(db).selectList(params);
        log.info("Result Count = {}", rows.size());
        return rows;
    }

    public CamelMap detail(String db, Map<String,Object> params) {
        var row = mapper(db).selectDetail(params);
        log.info("Result Count = {}", row == null ? 0 : 1);
        return row == null ? new CamelMap() : row;
    }
}
