package com.travelaide.logging.port;

import com.travelaide.logging.LogType;
import java.lang.reflect.Method;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class Slf4jPort implements LoggerPort {

  private final org.slf4j.Logger delegate;

  @Override
  public void invoke(LogType logType, String methodName, Class<?>[] paramTypes, Object... args) {
    if (logType == null) return;
    try {
      Method m = delegate.getClass().getMethod(methodName, paramTypes);
      m.invoke(delegate, args);
    } catch (Exception e) {
      delegate.error(e.getMessage(), e);
    }
  }
}
