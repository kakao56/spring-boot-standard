package com.standard.common.util;

import com.standard.common.constant.Standard;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** 페이징 입력값을 검증하고 MyBatis에 전달할 숫자 값을 설정한다. */
public final class PageUtil {
  private PageUtil() {}

  public static int setPaging(Map<String, Object> pMap) {
    int page = MapUtil.getInteger(pMap, "pPageNo", 1);
    int size = MapUtil.getInteger(pMap, "pPageSize", Standard.PAGE_SIZE);
    if (page < 1 || size < 1 || size > Standard.MAX_SIZE) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "pPageNo 또는 pPageSize 범위 오류");
    }
    pMap.put("pPageNo", page);
    pMap.put("pPageSize", size);
    pMap.put("pOffset", (page - 1L) * size);
    return page;
  }
}
