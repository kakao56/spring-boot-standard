package com.standard.common.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.env.MockEnvironment;

class GlobalExceptionHandlerTest {
  @ParameterizedTest
  @CsvSource({"local,true", "dev,true", "real,false", "prod,false", "dev+real,false"})
  void stackTraceOnlyInDevelopment(String profiles, boolean detailed) {
    var environment = new MockEnvironment();
    environment.setActiveProfiles(profiles.split("[+]"));
    var handler = new GlobalExceptionHandler(environment);
    var logger = (Logger) LogManager.getLogger(GlobalExceptionHandler.class);
    var appender = mock(Appender.class);
    when(appender.getName()).thenReturn("exception-test");
    when(appender.isStarted()).thenReturn(true);
    logger.addAppender(appender);
    try {
      var error = new IllegalStateException("test detail");
      var response = handler.unexpected(error);
      assertEquals(500, response.getStatusCode().value());
      assertEquals(Map.of("message", "서버 처리 중 오류가 발생했습니다."), response.getBody());
      var event = ArgumentCaptor.forClass(LogEvent.class);
      verify(appender).append(event.capture());
      if (detailed) {
        assertSame(error, event.getValue().getThrown());
      } else {
        assertNull(event.getValue().getThrown());
        assertEquals(
            "처리 실패 java.lang.IllegalStateException",
            event.getValue().getMessage().getFormattedMessage());
      }
    } finally {
      logger.removeAppender(appender);
    }
  }
}
