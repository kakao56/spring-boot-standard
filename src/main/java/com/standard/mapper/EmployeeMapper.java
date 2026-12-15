package com.standard.mapper;

import java.util.*;
import com.standard.common.map.CamelMap;

/** DB별 Mapper가 공유하는 조회 계약 */
public interface EmployeeMapper {
    long selectCount(Map<String,Object> params);
    List<CamelMap> selectList(Map<String,Object> params);
    CamelMap selectDetail(Map<String,Object> params);
}
