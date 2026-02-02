package com.travelaide.auth.apikey;

import lombok.Getter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

public class ServiceAuthenticationToken extends AbstractAuthenticationToken {

  private final String serviceName;

  @Getter private ServiceAuthenticationKey serviceKey;

  public ServiceAuthenticationToken(
      String serviceName, Collection<? extends GrantedAuthority> authorities) {
    super(authorities);
    this.serviceName = serviceName;
    super.setAuthenticated(true);
  }

  @Override
  public Object getCredentials() {
    return null; // We don't expose credentials
  }

  @Override
  public Object getPrincipal() {
    return serviceName;
  }

  public void setDetails(ServiceAuthenticationKey serviceKey) {
    this.serviceKey = serviceKey;
  }
}
