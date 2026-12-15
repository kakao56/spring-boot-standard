package com.standard.service;

import com.standard.common.util.CamelMap;
import com.standard.mapper.oracle.OracleEmployeeMapper;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** 명시적인 트랜잭션 없이 MyBatis로 조회한다. */
@Service
@Slf4j
@RequiredArgsConstructor
public class EmployeeQueryService {
  private final OracleEmployeeMapper mapper;

  public long count(Map<String, Object> params) {
    long total = ((Number) mapper.selectCount(params).get("totalCount")).longValue();
    log.info("Total Count = {}", total);
    return total;
  }

  public List<CamelMap> list(Map<String, Object> params) {
    var rows = mapper.selectList(params);
    log.info("Result Count = {}", rows.size());
    return rows;
  }

  public CamelMap detail(Map<String, Object> params) {
    var row = mapper.selectDetail(params);
    log.info("Result Count = {}", row == null ? 0 : 1);
    return row == null ? new CamelMap() : row;
  }
}
