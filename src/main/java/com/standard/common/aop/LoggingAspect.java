package com.standard.common.aop;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** 업무 Controller만 대상으로 하며 예외 발생 시에도 종료를 기록한다. */
@Slf4j
@Aspect
@Component
public class LoggingAspect {
  @Value("${app.param-log:false}")
  private boolean showValues;

  @Around("execution(public * com.standard.controller..*Controller.*(..))")
  public Object logRequest(ProceedingJoinPoint point) throws Throwable {
    String method = point.getSignature().toShortString();
    log.info("========== START {} ==========", method);
    try {
      for (Object arg : point.getArgs()) {
        if (arg instanceof Map<?, ?> map) {
          log.info("PARAM = {}", safeParams(map, showValues));
        }
      }
      return point.proceed();
    } finally {
      log.info("========== END {} ==========", method);
    }
  }

  private static final Pattern SENSITIVE =
      Pattern.compile(
          "password|passwd|pwd|secret|token|authorization|cookie|apikey|privatekey|credential|email|phone|mobile|ssn|cardno|empnm|name|주민번호|비밀번호",
          Pattern.CASE_INSENSITIVE);

  static Map<String, String> safeParams(Map<?, ?> params, boolean show) {
    Map<String, String> safe = new HashMap<>();
    params.forEach(
        (key, value) -> {
          String label = Objects.toString(key, "").replaceAll("[\\p{Cntrl}]", " ");
          boolean hide =
              !show
                  || SENSITIVE.matcher(label.replaceAll("[^a-zA-Z0-9가-힣]", "")).find()
                  || !(value == null
                      || value instanceof String
                      || value instanceof Number
                      || value instanceof Boolean);
          safe.put(
              label, hide ? "***" : Objects.toString(value, "").replaceAll("[\\p{Cntrl}]", " "));
        });
    return safe;
  }
}
