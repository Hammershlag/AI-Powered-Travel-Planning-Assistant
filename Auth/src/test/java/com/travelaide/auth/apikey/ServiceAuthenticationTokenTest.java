package com.travelaide.auth.apikey;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

class ServiceAuthenticationTokenTest {

  @Test
  void getPrincipalAndCredentials_and_setDetails() {
    ServiceAuthenticationToken token =
        new ServiceAuthenticationToken(
            "my-service", Collections.singletonList(new SimpleGrantedAuthority("ROLE_SERVICE")));

    assertThat(token.getPrincipal()).isEqualTo("my-service");

    assertThat(token.getCredentials()).isNull();

    ServiceAuthenticationKey key =
        ServiceAuthenticationKey.builder().id(123L).serviceName("my-service").build();
    token.setDetails(key);
    assertThat(token.getServiceKey()).isSameAs(key);
  }
}
