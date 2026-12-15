package com.standard.mybatis.service;

import com.standard.common.util.MapUtil;
import com.standard.mybatis.mapper.oracle.OracleEmployeeMapper;
import java.util.HashMap;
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
  private final OracleEmployeeMapper oracleEmployeeMapper;

  public long selectEmployeeCount(Map<String, Object> params) {
    long totalCount =
        ((Number) oracleEmployeeMapper.selectEmployeeCount(params).get("totalCount")).longValue();
    log.info("Total Count = {}", totalCount);
    return totalCount;
  }

  public List<Map<String, Object>> selectEmployeeList(Map<String, Object> params) {
    var rList = oracleEmployeeMapper.selectEmployeeList(params);
    log.info("Result Count = {}", rList.size());
    return rList;
  }

  /** 검색 조건에 맞는 전체 사원을 엑셀용으로 조회한다. */
  public List<Map<String, Object>> selectEmployeeExcelList(Map<String, Object> params) {
    var rList = oracleEmployeeMapper.selectEmployeeExcelList(params);
    log.info("Result Count = {}", rList.size());
    return rList;
  }

  public Map<String, Object> selectEmployeeDetail(Map<String, String> paramMap) {
    Map<String, Object> params =
        Map.of(
            "pCompanyCd",
            MapUtil.getString(paramMap, "pCompanyCd"),
            "pEmpNo",
            MapUtil.getLong(paramMap, "pEmpNo"));
    var rMap = oracleEmployeeMapper.selectEmployeeDetail(params);
    log.info("Result Count = {}", rMap == null ? 0 : 1);
    return rMap == null ? new HashMap<>() : rMap;
  }
}
