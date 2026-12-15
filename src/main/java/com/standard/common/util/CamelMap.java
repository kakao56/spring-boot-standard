package com.standard.common.util;

import java.util.LinkedHashMap;
import java.util.Locale;

/** 두 DB의 EMP_NO, emp_no를 동일한 empNo로 변환한다. */
public class CamelMap extends LinkedHashMap<String, Object> {
  @Override
  public Object put(String key, Object value) {
    if (!key.contains("_") && !key.equals(key.toUpperCase(Locale.ROOT))) {
      return super.put(key, value);
    }
    StringBuilder name = new StringBuilder();
    for (String part : key.toLowerCase(Locale.ROOT).split("_")) {
      if (part.isEmpty()) {
        continue;
      }
      if (name.isEmpty()) {
        name.append(part);
      } else {
        name.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
      }
    }
    return super.put(name.toString(), value);
  }
}
