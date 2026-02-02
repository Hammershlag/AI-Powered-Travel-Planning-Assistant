package com.travelaide.config.jwt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public final class TestJwtUtils {
  private static final ObjectMapper M = new ObjectMapper();

  private TestJwtUtils() {}

  public static JsonNode decodePayload(String token) throws Exception {
    String[] parts = token.split("\\.");
    if (parts.length < 2) throw new IllegalArgumentException("Invalid JWT token");
    String payloadB64 = parts[1];
    int padding = (4 - (payloadB64.length() % 4)) % 4;
    payloadB64 += "=".repeat(padding);
    byte[] decoded = Base64.getUrlDecoder().decode(payloadB64);
    return M.readTree(decoded);
  }

  public static String subjectFromToken(String token) throws Exception {
    JsonNode payload = decodePayload(token);
    if (payload.has("sub")) return payload.get("sub").asText();
    if (payload.has("subject")) return payload.get("subject").asText();
    return null;
  }

  public static List<String> rolesFromToken(String token) throws Exception {
    JsonNode payload = decodePayload(token);
    List<String> roles = new ArrayList<>();
    if (payload.has("roles") && payload.get("roles").isArray()) {
      payload.get("roles").forEach(n -> roles.add(n.asText()));
    }
    return roles;
  }
}
