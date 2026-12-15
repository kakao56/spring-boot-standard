package com.standard.common.exception;

import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** 필수 키 누락은 Controller에서 목록으로 반환하고 나머지 오류는 여기서 처리한다. */
@Slf4j
@RestControllerAdvice(basePackages = "com.standard.controller")
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
  private final boolean logStackTrace;

  public GlobalExceptionHandler(Environment environment) {
    logStackTrace = environment.matchesProfiles("(local | dev) & !real & !prod");
  }

  @Override
  protected ResponseEntity<Object> handleHttpMessageNotReadable(
      HttpMessageNotReadableException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    return ResponseEntity.badRequest().body(Map.of("message", "JSON 요청 본문을 확인하세요."));
  }

  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<?> status(ResponseStatusException e) {
    String message =
        e.getStatusCode().is4xxClientError() && e.getReason() != null
            ? e.getReason()
            : "요청을 처리할 수 없습니다.";
    return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", message));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<?> unexpected(Exception e) {
    if (logStackTrace) {
      log.error("처리 실패", e);
    } else {
      log.error("처리 실패 {}", e.getClass().getName());
    }
    return ResponseEntity.internalServerError().body(Map.of("message", "서버 처리 중 오류가 발생했습니다."));
  }
}
