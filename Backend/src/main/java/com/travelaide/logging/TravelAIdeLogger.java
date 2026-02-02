package com.travelaide.logging;

import com.travelaide.logging.port.Slf4jPort;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.slf4j.LoggerFactory;
import org.slf4j.Marker;

@CustomLog
@RequiredArgsConstructor
public class TravelAIdeLogger implements org.slf4j.Logger {

  private final LogHandler logHandler;

  private final Class<?> clazz;

  public static TravelAIdeLogger getLogger(String className) {
    try {
      return new TravelAIdeLogger(Class.forName(className));
    } catch (ClassNotFoundException e) {
      throw new RuntimeException(e);
    }
  }

  public TravelAIdeLogger(Class<?> clazz) {
    this.clazz = clazz;
    this.logHandler = new LogHandler(new Slf4jPort(LoggerFactory.getLogger(clazz)));
  }

  // ===== INFO LEVEL =====

  @Override
  public void info(String msg) {
    logHandler.process(LogType.INFO, msg);
  }

  @Override
  public void info(String format, Object arg) {
    logHandler.process(LogType.INFO, format, arg);
  }

  @Override
  public void info(String format, Object arg1, Object arg2) {
    logHandler.process(LogType.INFO, format, arg1, arg2);
  }

  @Override
  public void info(String format, Object... arguments) {
    logHandler.process(LogType.INFO, format, arguments);
  }

  @Override
  public void info(String msg, Throwable t) {
    logHandler.process(LogType.INFO, msg, t);
  }

  @Override
  public void info(Marker marker, String msg) {
    logHandler.process(LogType.INFO, msg);
  }

  @Override
  public void info(Marker marker, String format, Object arg) {
    logHandler.process(LogType.INFO, format, arg);
  }

  @Override
  public void info(Marker marker, String format, Object arg1, Object arg2) {
    logHandler.process(LogType.INFO, format, arg1, arg2);
  }

  @Override
  public void info(Marker marker, String format, Object... arguments) {
    logHandler.process(LogType.INFO, format, arguments);
  }

  @Override
  public void info(Marker marker, String msg, Throwable t) {
    logHandler.process(LogType.INFO, msg, t);
  }

  // ===== DEBUG LEVEL =====

  @Override
  public void debug(String msg) {
    logHandler.process(LogType.DEBUG, msg);
  }

  @Override
  public void debug(String format, Object arg) {
    logHandler.process(LogType.DEBUG, format, arg);
  }

  @Override
  public void debug(String format, Object arg1, Object arg2) {
    logHandler.process(LogType.DEBUG, format, arg1, arg2);
  }

  @Override
  public void debug(String format, Object... arguments) {
    logHandler.process(LogType.DEBUG, format, arguments);
  }

  @Override
  public void debug(String msg, Throwable t) {
    logHandler.process(LogType.DEBUG, msg, t);
  }

  @Override
  public void debug(Marker marker, String msg) {
    logHandler.process(LogType.DEBUG, msg);
  }

  @Override
  public void debug(Marker marker, String format, Object arg) {
    logHandler.process(LogType.DEBUG, format, arg);
  }

  @Override
  public void debug(Marker marker, String format, Object arg1, Object arg2) {
    logHandler.process(LogType.DEBUG, format, arg1, arg2);
  }

  @Override
  public void debug(Marker marker, String format, Object... arguments) {
    logHandler.process(LogType.DEBUG, format, arguments);
  }

  @Override
  public void debug(Marker marker, String msg, Throwable t) {
    logHandler.process(LogType.DEBUG, msg, t);
  }

  // ===== WARN LEVEL =====

  @Override
  public void warn(String msg) {
    logHandler.process(LogType.WARN, msg);
  }

  @Override
  public void warn(String format, Object arg) {
    logHandler.process(LogType.WARN, format, arg);
  }

  @Override
  public void warn(String format, Object arg1, Object arg2) {
    logHandler.process(LogType.WARN, format, arg1, arg2);
  }

  @Override
  public void warn(String format, Object... arguments) {
    logHandler.process(LogType.WARN, format, arguments);
  }

  @Override
  public void warn(String msg, Throwable t) {
    logHandler.process(LogType.WARN, msg, t);
  }

  @Override
  public void warn(Marker marker, String msg) {
    logHandler.process(LogType.WARN, msg);
  }

  @Override
  public void warn(Marker marker, String format, Object arg) {
    logHandler.process(LogType.WARN, format, arg);
  }

  @Override
  public void warn(Marker marker, String format, Object arg1, Object arg2) {
    logHandler.process(LogType.WARN, format, arg1, arg2);
  }

  @Override
  public void warn(Marker marker, String format, Object... arguments) {
    logHandler.process(LogType.WARN, format, arguments);
  }

  @Override
  public void warn(Marker marker, String msg, Throwable t) {
    logHandler.process(LogType.WARN, msg, t);
  }

  // ===== ERROR LEVEL =====

  @Override
  public void error(String msg) {
    logHandler.process(LogType.ERROR, msg);
  }

  @Override
  public void error(String format, Object arg) {
    logHandler.process(LogType.ERROR, format, arg);
  }

  @Override
  public void error(String format, Object arg1, Object arg2) {
    logHandler.process(LogType.ERROR, format, arg1, arg2);
  }

  @Override
  public void error(String format, Object... arguments) {
    logHandler.process(LogType.ERROR, format, arguments);
  }

  @Override
  public void error(String msg, Throwable t) {
    logHandler.process(LogType.ERROR, msg, t);
  }

  @Override
  public void error(Marker marker, String msg) {
    logHandler.process(LogType.ERROR, msg);
  }

  @Override
  public void error(Marker marker, String format, Object arg) {
    logHandler.process(LogType.ERROR, format, arg);
  }

  @Override
  public void error(Marker marker, String format, Object arg1, Object arg2) {
    logHandler.process(LogType.ERROR, format, arg1, arg2);
  }

  @Override
  public void error(Marker marker, String format, Object... arguments) {
    logHandler.process(LogType.ERROR, format, arguments);
  }

  @Override
  public void error(Marker marker, String msg, Throwable t) {
    logHandler.process(LogType.ERROR, msg, t);
  }

  // ===== TRACE LEVEL =====

  @Override
  public void trace(String msg) {
    logHandler.process(LogType.TRACE, msg);
  }

  @Override
  public void trace(String format, Object arg) {
    logHandler.process(LogType.TRACE, format, arg);
  }

  @Override
  public void trace(String format, Object arg1, Object arg2) {
    logHandler.process(LogType.TRACE, format, arg1, arg2);
  }

  @Override
  public void trace(String format, Object... arguments) {
    logHandler.process(LogType.TRACE, format, arguments);
  }

  @Override
  public void trace(String msg, Throwable t) {
    logHandler.process(LogType.TRACE, msg, t);
  }

  @Override
  public void trace(Marker marker, String msg) {
    logHandler.process(LogType.TRACE, marker, msg);
  }

  @Override
  public void trace(Marker marker, String format, Object arg) {
    logHandler.process(LogType.TRACE, marker, format, arg);
  }

  @Override
  public void trace(Marker marker, String format, Object arg1, Object arg2) {
    logHandler.process(LogType.TRACE, marker, format, arg1, arg2);
  }

  @Override
  public void trace(Marker marker, String format, Object... arguments) {
    logHandler.process(LogType.TRACE, marker, format, arguments);
  }

  @Override
  public void trace(Marker marker, String msg, Throwable t) {
    logHandler.process(LogType.TRACE, marker, msg, t);
  }

  // ===== LEVEL CHECKS =====

  @Override
  public boolean isTraceEnabled() {
    return logHandler.isEnabled(LogType.TRACE);
  }

  @Override
  public boolean isTraceEnabled(Marker marker) {
    return logHandler.isEnabled(LogType.TRACE, marker);
  }

  @Override
  public boolean isDebugEnabled() {
    return logHandler.isEnabled(LogType.DEBUG);
  }

  @Override
  public boolean isDebugEnabled(Marker marker) {
    return logHandler.isEnabled(LogType.DEBUG, marker);
  }

  @Override
  public boolean isInfoEnabled() {
    return logHandler.isEnabled(LogType.INFO);
  }

  @Override
  public boolean isInfoEnabled(Marker marker) {
    return logHandler.isEnabled(LogType.INFO, marker);
  }

  @Override
  public boolean isWarnEnabled() {
    return logHandler.isEnabled(LogType.WARN);
  }

  @Override
  public boolean isWarnEnabled(Marker marker) {
    return logHandler.isEnabled(LogType.WARN, marker);
  }

  @Override
  public boolean isErrorEnabled() {
    return logHandler.isEnabled(LogType.ERROR);
  }

  @Override
  public boolean isErrorEnabled(Marker marker) {
    return logHandler.isEnabled(LogType.ERROR, marker);
  }

  @Override
  public String getName() {
    return logHandler.getName();
  }
}
