package com.travelaide.logging;

import org.slf4j.Marker;

public interface Logger {

  void process(LogType logType, String msg);

  void process(LogType logType, String format, Object arg);

  void process(LogType logType, String format, Object arg1, Object arg2);

  void process(LogType logType, String format, Object... arguments);

  void process(LogType logType, String msg, Throwable t);

  void process(LogType logType, Marker marker, String msg);

  void process(LogType logType, Marker marker, String format, Object arg);

  void process(LogType logType, Marker marker, String format, Object arg1, Object arg2);

  void process(LogType logType, Marker marker, String format, Object... arguments);

  void process(LogType logType, Marker marker, String msg, Throwable t);

  boolean isEnabled(LogType logType);

  boolean isEnabled(LogType logType, Marker marker);

  String getName();
}
