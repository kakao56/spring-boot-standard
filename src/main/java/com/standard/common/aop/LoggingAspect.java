package com.standard.common.aop;

import java.util.*;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

/** 업무 Controller만 대상으로 하며 예외 발생 시에도 종료를 기록한다. */
@Slf4j
@Aspect
@Component
public class LoggingAspect {
    @Value("${app.param-log:false}")
    private boolean showValues;

    @Around("execution(public * com.standard.controller.*Controller.*(..))")
    public Object logRequest(ProceedingJoinPoint point) throws Throwable {
        String method = point.getSignature().toShortString();
        log.info("========== START {} ==========", method);
        try {
            for (Object arg : point.getArgs()) {
                if (arg instanceof Map<?,?> map) {
                    Map<String,String> safe = new LinkedHashMap<>();
                    for (String key : List.of("companyCd","empNo","empNm","pageNo","pageSize","type")) {
                        if (map.containsKey(key)) {
                            safe.put(key, showValues ? Objects.toString(map.get(key), "").replaceAll("[\\r\\n]", " ") : "***");
                        }
                    }
                    log.info("PARAM = {}", safe);
                } else if (arg instanceof String db) log.info("DB = {}", db);
            }
            return point.proceed();
        } finally {
            log.info("========== END {} ==========", method);
        }
    }
}
