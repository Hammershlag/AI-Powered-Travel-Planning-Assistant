package com.travelaide.auth.publickey;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class JwkKey {
  private String kty;
  private String kid;
  private String use;
  private String alg;
  private String n;
  private String e;
}
