package com.standard.mybatis.mapper;

import com.standard.common.util.CamelMap;
import java.util.List;
import java.util.Map;

/** DB별 Mapper가 공유하는 조회 계약 */
public interface EmployeeMapper {
  CamelMap selectEmployeeCount(Map<String, Object> params);

  List<CamelMap> selectEmployeeList(Map<String, Object> params);

  List<CamelMap> selectEmployeeExcelList(Map<String, Object> params);

  CamelMap selectEmployeeDetail(Map<String, Object> params);
}
