package com.standard.config;

import com.standard.common.util.CamelMap;
import java.util.Locale;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.wrapper.MapWrapper;
import org.apache.ibatis.reflection.wrapper.ObjectWrapper;
import org.apache.ibatis.reflection.wrapper.ObjectWrapperFactory;

/** MyBatis가 조회 컬럼에 대응할 키를 찾을 때만 이름을 변환한다. */
final class CamelMapWrapperFactory implements ObjectWrapperFactory {
  @Override
  public boolean hasWrapperFor(Object object) {
    return object instanceof CamelMap;
  }

  @Override
  public ObjectWrapper getWrapperFor(MetaObject metaObject, Object object) {
    return new MapWrapper(metaObject, (CamelMap) object) {
      @Override
      public String findProperty(String name, boolean useCamelCaseMapping) {
        if (!name.contains("_") && !name.equals(name.toUpperCase(Locale.ROOT))) {
          return name;
        }
        StringBuilder key = new StringBuilder();
        for (String part : name.toLowerCase(Locale.ROOT).split("_")) {
          if (part.isEmpty()) {
            continue;
          }
          if (key.isEmpty()) {
            key.append(part);
          } else {
            key.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
          }
        }
        return key.isEmpty() ? name : key.toString();
      }
    };
  }
}
