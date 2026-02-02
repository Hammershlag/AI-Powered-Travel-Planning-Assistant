package com.travelaide.logging.port;

import com.travelaide.logging.LogType;

interface LoggerPort {

  void invoke(LogType logType, String methodName, Class<?>[] paramTypes, Object... args);
}
