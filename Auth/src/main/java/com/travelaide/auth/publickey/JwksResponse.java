package com.travelaide.auth.publickey;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class JwksResponse {
  private List<JwkKey> keys;
}
