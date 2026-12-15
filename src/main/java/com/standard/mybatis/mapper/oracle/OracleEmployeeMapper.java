package com.standard.mybatis.mapper.oracle;

import java.util.List;
import java.util.Map;

/** Oracle 사원 조회 */
public interface OracleEmployeeMapper {
  Map<String, Object> selectEmployeeCount(Map<String, Object> pMap);

  List<Map<String, Object>> selectEmployeeList(Map<String, Object> pMap);

  List<Map<String, Object>> selectEmployeeExcelList(Map<String, Object> pMap);

  Map<String, Object> selectEmployeeDetail(Map<String, Object> pMap);
}
