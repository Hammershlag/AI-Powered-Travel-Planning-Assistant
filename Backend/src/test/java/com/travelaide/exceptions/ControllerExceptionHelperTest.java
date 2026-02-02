package com.travelaide.exceptions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.travelaide.exceptions.exceptions.JwtTokenException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class ControllerExceptionHelperTest {

  private final ControllerExceptionHelper helper = new ControllerExceptionHelper();

  @Test
  @DisplayName("handleJwtTokenException returns 409 and message")
  void handleJwtTokenException() throws Exception {
    JwtTokenException jwtEx = new JwtTokenException("token conflict");

    ResponseEntity<?> resp =
        invokeHelperMethod(
            helper, jwtEx, "handleJwtTokenException", "handleJwtException", "onJwtTokenException");
    assertEquals(409, resp.getStatusCode().value());
    Object body = resp.getBody();
    assertNotNull(body);
    String message =
        extractString(body, "getErrorMessage", "getMessage", "errorMessage", "message", "error");
    HttpStatus status =
        extractHttpStatus(
            body,
            "getStatus",
            "getHttpStatus",
            "status",
            "httpStatus",
            "getStatusCode",
            "statusCode");
    assertEquals("token conflict", message);
    assertEquals(HttpStatus.CONFLICT, status);
  }

  // --- reflection helpers ---

  private ResponseEntity<?> invokeHelperMethod(
      Object helperObj, Object exceptionParam, String... candidateNames) throws Exception {
    Class<?> helperCls = helperObj.getClass();

    // 1) try candidate names in declared methods (includes private/package)
    for (String cand : candidateNames) {
      for (Method m : helperCls.getDeclaredMethods()) {
        if (!m.getName().equals(cand)) continue;
        if (m.getParameterCount() != 1) continue;
        Class<?> paramType = m.getParameterTypes()[0];
        if (paramType.isAssignableFrom(exceptionParam.getClass())) {
          m.setAccessible(true);
          Object result = m.invoke(helperObj, exceptionParam);
          if (result instanceof ResponseEntity) {
            return (ResponseEntity<?>) result;
          }
        }
      }
      // also check public methods (in case method is inherited/public)
      for (Method m : helperCls.getMethods()) {
        if (!m.getName().equals(cand)) continue;
        if (m.getParameterCount() != 1) continue;
        Class<?> paramType = m.getParameterTypes()[0];
        if (paramType.isAssignableFrom(exceptionParam.getClass())) {
          m.setAccessible(true);
          Object result = m.invoke(helperObj, exceptionParam);
          if (result instanceof ResponseEntity) {
            return (ResponseEntity<?>) result;
          }
        }
      }
    }

    // 2) last resort: any single-arg method that accepts the exception (search declared then
    // public)
    for (Method m : helperCls.getDeclaredMethods()) {
      if (m.getParameterCount() == 1
          && m.getParameterTypes()[0].isAssignableFrom(exceptionParam.getClass())) {
        m.setAccessible(true);
        Object result = m.invoke(helperObj, exceptionParam);
        if (result instanceof ResponseEntity) return (ResponseEntity<?>) result;
      }
    }
    for (Method m : helperCls.getMethods()) {
      if (m.getParameterCount() == 1
          && m.getParameterTypes()[0].isAssignableFrom(exceptionParam.getClass())) {
        m.setAccessible(true);
        Object result = m.invoke(helperObj, exceptionParam);
        if (result instanceof ResponseEntity) return (ResponseEntity<?>) result;
      }
    }

    throw new NoSuchMethodException(
        "No suitable helper method found for " + exceptionParam.getClass());
  }

  private String extractString(Object obj, String... candidates) throws Exception {
    for (String name : candidates) {
      // try method
      try {
        Method m = obj.getClass().getMethod(name);
        Object val = m.invoke(obj);
        if (val instanceof String) return (String) val;
      } catch (NoSuchMethodException ignored) {
      }
      // try field
      try {
        Field f = obj.getClass().getDeclaredField(name);
        f.setAccessible(true);
        Object val = f.get(obj);
        if (val instanceof String) return (String) val;
      } catch (NoSuchFieldException ignored) {
      }
    }
    throw new NoSuchMethodException("No string getter/field found on " + obj.getClass());
  }

  private HttpStatus extractHttpStatus(Object obj, String... candidates) throws Exception {
    for (String name : candidates) {
      // try method
      try {
        Method m = obj.getClass().getMethod(name);
        Object val = m.invoke(obj);
        if (val instanceof HttpStatus) return (HttpStatus) val;
        if (val instanceof Integer) return HttpStatus.valueOf((Integer) val);
        if (val instanceof String) {
          try {
            return HttpStatus.valueOf(Integer.parseInt((String) val));
          } catch (NumberFormatException ignored) {
          }
        }
      } catch (NoSuchMethodException ignored) {
      }
      // try field
      try {
        Field f = obj.getClass().getDeclaredField(name);
        f.setAccessible(true);
        Object val = f.get(obj);
        if (val instanceof HttpStatus) return (HttpStatus) val;
        if (val instanceof Integer) return HttpStatus.valueOf((Integer) val);
      } catch (NoSuchFieldException ignored) {
      }
    }
    throw new NoSuchMethodException("No HttpStatus getter/field found on " + obj.getClass());
  }
}
