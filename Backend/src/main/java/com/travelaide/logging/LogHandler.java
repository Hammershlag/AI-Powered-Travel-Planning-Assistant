package com.travelaide.logging;

import com.travelaide.logging.node.NodeLog;
import com.travelaide.logging.node.NodeLogService;
import com.travelaide.logging.node.NodeLoggingContextHolder;
import com.travelaide.logging.port.Slf4jPort;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.slf4j.Marker;
import org.slf4j.helpers.MessageFormatter;

@RequiredArgsConstructor
class LogHandler implements Logger {

  private final Slf4jPort slf4jPort;
  private static final String LOGGER_NAME = "TravelAIdeLogger";

  @Override
  public void process(LogType logType, String msg) {
    slf4jPort.invoke(logType, logType.name().toLowerCase(), new Class[] {String.class}, msg);
    NodeLogService nodeLogService = NodeLoggingContextHolder.getNodeLogService();
    if (nodeLogService != null) {
      nodeLogService.process(new NodeLog(logType, msg, LocalDateTime.now()));
    }
  }

  @Override
  public void process(LogType logType, String format, Object arg) {
    slf4jPort.invoke(
        logType,
        logType.name().toLowerCase(),
        new Class[] {String.class, Object.class},
        format,
        arg);
    NodeLogService nodeLogService = NodeLoggingContextHolder.getNodeLogService();
    if (nodeLogService != null) {
      String formatted = MessageFormatter.format(format, arg).getMessage();
      nodeLogService.process(new NodeLog(logType, formatted, LocalDateTime.now()));
    }
  }

  @Override
  public void process(LogType logType, String format, Object arg1, Object arg2) {
    slf4jPort.invoke(
        logType,
        logType.name().toLowerCase(),
        new Class[] {String.class, Object.class, Object.class},
        format,
        arg1,
        arg2);
    NodeLogService nodeLogService = NodeLoggingContextHolder.getNodeLogService();
    if (nodeLogService != null) {
      String formatted = MessageFormatter.format(format, arg1, arg2).getMessage();
      nodeLogService.process(new NodeLog(logType, formatted, LocalDateTime.now()));
    }
  }

  @Override
  public void process(LogType logType, String format, Object... arguments) {
    slf4jPort.invoke(
        logType,
        logType.name().toLowerCase(),
        new Class[] {String.class, Object[].class},
        format,
        arguments);
    NodeLogService nodeLogService = NodeLoggingContextHolder.getNodeLogService();
    if (nodeLogService != null) {
      String formatted = MessageFormatter.arrayFormat(format, arguments).getMessage();
      nodeLogService.process(new NodeLog(logType, formatted, LocalDateTime.now()));
    }
  }

  @Override
  public void process(LogType logType, String msg, Throwable t) {
    slf4jPort.invoke(
        logType, logType.name().toLowerCase(), new Class[] {String.class, Throwable.class}, msg, t);
    NodeLogService nodeLogService = NodeLoggingContextHolder.getNodeLogService();
    if (nodeLogService != null) {
      nodeLogService.process(
          new NodeLog(logType, msg + " Exception: " + t.getMessage(), LocalDateTime.now()));
    }
  }

  @Override
  public void process(LogType logType, Marker marker, String msg) {
    slf4jPort.invoke(
        logType,
        logType.name().toLowerCase(),
        new Class[] {Marker.class, String.class},
        marker,
        msg);
    NodeLogService nodeLogService = NodeLoggingContextHolder.getNodeLogService();
    if (nodeLogService != null) {
      nodeLogService.process(new NodeLog(logType, msg, LocalDateTime.now()));
    }
  }

  @Override
  public void process(LogType logType, Marker marker, String format, Object arg) {
    slf4jPort.invoke(
        logType,
        logType.name().toLowerCase(),
        new Class[] {Marker.class, String.class, Object.class},
        marker,
        format,
        arg);
    NodeLogService nodeLogService = NodeLoggingContextHolder.getNodeLogService();
    if (nodeLogService != null) {
      String formatted = MessageFormatter.format(format, arg).getMessage();
      nodeLogService.process(new NodeLog(logType, formatted, LocalDateTime.now()));
    }
  }

  @Override
  public void process(LogType logType, Marker marker, String format, Object arg1, Object arg2) {
    slf4jPort.invoke(
        logType,
        logType.name().toLowerCase(),
        new Class[] {Marker.class, String.class, Object.class, Object.class},
        marker,
        format,
        arg1,
        arg2);
    NodeLogService nodeLogService = NodeLoggingContextHolder.getNodeLogService();
    if (nodeLogService != null) {
      String formatted = MessageFormatter.format(format, arg1, arg2).getMessage();
      nodeLogService.process(new NodeLog(logType, formatted, LocalDateTime.now()));
    }
  }

  @Override
  public void process(LogType logType, Marker marker, String format, Object... arguments) {
    slf4jPort.invoke(
        logType,
        logType.name().toLowerCase(),
        new Class[] {Marker.class, String.class, Object[].class},
        marker,
        format,
        arguments);
    NodeLogService nodeLogService = NodeLoggingContextHolder.getNodeLogService();
    if (nodeLogService != null) {
      String formatted = MessageFormatter.arrayFormat(format, arguments).getMessage();
      nodeLogService.process(new NodeLog(logType, formatted, LocalDateTime.now()));
    }
  }

  @Override
  public void process(LogType logType, Marker marker, String msg, Throwable t) {
    slf4jPort.invoke(
        logType,
        logType.name().toLowerCase(),
        new Class[] {Marker.class, String.class, Throwable.class},
        marker,
        msg,
        t);
    NodeLogService nodeLogService = NodeLoggingContextHolder.getNodeLogService();
    if (nodeLogService != null) {
      nodeLogService.process(
          new NodeLog(logType, msg + " Exception: " + t.getMessage(), LocalDateTime.now()));
    }
  }

  @Override
  public boolean isEnabled(LogType logType) {
    return false;
  }

  @Override
  public boolean isEnabled(LogType logType, Marker marker) {
    return false;
  }

  @Override
  public String getName() {
    return LOGGER_NAME;
  }
}
