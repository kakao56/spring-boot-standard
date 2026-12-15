package com.standard.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.standard.common.map.CamelMap;
import java.util.List;
import lombok.Builder;

/** 전체 건수는 첫 페이지에서만 직렬화한다. */
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PageDto(int pageNo, int pageSize, Long totalCount, List<CamelMap> list) {}
