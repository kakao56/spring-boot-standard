package com.standard.common.util;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

import java.util.List;
import java.util.Map;
import org.springframework.web.server.ResponseStatusException;

/** 요청 Map의 누락과 공백을 동일하게 처리한다. */
public final class MapUtil {
  private MapUtil() {}

  public static String getString(Map<String, Object> pMap, String key) {
    Object value = pMap == null ? null : pMap.get(key);
    if (value == null) {
      return "";
    }
    if (!(value instanceof String || value instanceof Number || value instanceof Boolean)) {
      throw new ResponseStatusException(BAD_REQUEST, key + " 단일값 필요");
    }
    return value.toString().strip();
  }

  /** 필수 키 중 하나라도 비어 있으면 true */
  public static boolean checkNull(Map<String, Object> pMap, List<String> keys) {
    return keys.stream().anyMatch(key -> getString(pMap, key).isEmpty());
  }

  /** 생략한 값만 기본값을 적용한다. */
  public static int getInteger(Map<String, Object> pMap, String key, int fallback) {
    String value = getString(pMap, key);
    if (value.isEmpty()) {
      return fallback;
    }
    try {
      return Integer.parseInt(value);
    } catch (NumberFormatException e) {
      throw new ResponseStatusException(BAD_REQUEST, key + " 정수 형식 오류");
    }
  }

  /** 사번 등 양수 식별자를 읽는다. */
  public static long getLong(Map<String, Object> pMap, String key) {
    try {
      long value = Long.parseLong(getString(pMap, key));
      if (value > 0) {
        return value;
      }
    } catch (NumberFormatException ignored) {
      // 범위와 형식 오류에 같은 응답을 사용한다.
    }
    throw new ResponseStatusException(BAD_REQUEST, key + " 양의 정수 필요");
  }
}
