package com.standard.mybatis.mapper.postgresql;

/** 테스트에서만 PostgreSQL XML 스캔을 검증한다. */
public interface PostgreSqlProbeMapper {
  int selectProbe();
}
