package com.standard.mybatis.mapper.oracle;

import com.standard.common.util.CamelMap;
import java.util.List;
import java.util.Map;

/** Oracle 사원 조회 */
public interface OracleEmployeeMapper {
  CamelMap selectEmployeeCount(Map<String, Object> params);

  List<CamelMap> selectEmployeeList(Map<String, Object> params);

  List<CamelMap> selectEmployeeExcelList(Map<String, Object> params);

  CamelMap selectEmployeeDetail(Map<String, Object> params);
}
