package com.travelaide.auth.apikey;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.security.crypto.password.PasswordEncoder;

class ServiceKeyAuthenticationServiceTest {

  private ServiceKeyAuthenticationRepository repo;
  private PasswordEncoder passwordEncoder;
  private Clock clock;
  private ServiceKeyAuthenticationService service;

  @BeforeEach
  void setUp() {
    repo = Mockito.mock(ServiceKeyAuthenticationRepository.class);
    passwordEncoder = Mockito.mock(PasswordEncoder.class);
    clock = Clock.fixed(Instant.parse("2025-01-01T00:00:00Z"), ZoneOffset.UTC);
    service = new ServiceKeyAuthenticationService(repo, passwordEncoder, clock);
  }

  @Test
  void generateAuthenticationKey_createsAndSaves() {
    when(passwordEncoder.encode(any())).thenReturn("hashed");

    String key = service.generateAuthenticationKey("svc", "desc", null, Set.of("1.2.3.4"));

    assertThat(key).isNotNull();
    ArgumentCaptor<ServiceAuthenticationKey> captor =
        ArgumentCaptor.forClass(ServiceAuthenticationKey.class);
    verify(repo).save(captor.capture());
    ServiceAuthenticationKey saved = captor.getValue();
    assertThat(saved.getServiceName()).isEqualTo("svc");
    assertThat(saved.getApiKeyHash()).isEqualTo("hashed");
    assertThat(saved.getAllowedIps()).containsExactly("1.2.3.4");
  }

  @Test
  void validateAuthenticationKey_nullOrEmpty_returnsFalse() {
    assertThat(service.validateAuthenticationKey(null, "1.1.1.1")).isFalse();
    assertThat(service.validateAuthenticationKey("", "1.1.1.1")).isFalse();
    verifyNoInteractions(repo);
  }

  @Test
  void validateAuthenticationKey_happyPath_updatesLastUsed() {
    ServiceAuthenticationKey k =
        ServiceAuthenticationKey.builder()
            .id(5L)
            .serviceName("s")
            .apiKeyHash("h")
            .allowedIps(new HashSet<>())
            .active(true)
            .build();
    when(repo.findAll()).thenReturn(List.of(k));
    when(passwordEncoder.matches("plain", "h")).thenReturn(true);
    when(repo.findById(5L)).thenReturn(Optional.of(k));

    boolean result = service.validateAuthenticationKey("plain", "1.1.1.1");

    assertThat(result).isTrue();
    verify(repo).save(any()); // updateLastUsed triggers save
  }

  @Test
  void validateAuthenticationKey_ipNotInWhitelist_returnsFalse() {
    ServiceAuthenticationKey k =
        ServiceAuthenticationKey.builder()
            .id(6L)
            .serviceName("s")
            .apiKeyHash("h")
            .allowedIps(new HashSet<>(Set.of("1.2.3.4")))
            .active(true)
            .build();
    when(repo.findAll()).thenReturn(List.of(k));
    when(passwordEncoder.matches("plain", "h")).thenReturn(true);

    boolean result = service.validateAuthenticationKey("plain", "9.9.9.9");

    assertThat(result).isFalse();
    verify(repo, never()).save(any());
  }

  @Test
  void addAllowedIpToService_addsIps_and_handlesMissingService() {
    ServiceAuthenticationKey k =
        ServiceAuthenticationKey.builder()
            .id(7L)
            .serviceName("s")
            .allowedIps(new HashSet<>(Set.of("1.1.1.1")))
            .active(true)
            .build();
    when(repo.findByServiceNameAndActiveTrue("s")).thenReturn(Optional.of(k));

    Set<String> input = new HashSet<>(Arrays.asList("1.1.1.1", "2.2.2.2", null, " "));
    service.addAllowedIpToService("s", input);

    verify(repo).save(k);
    assertThat(k.getAllowedIps()).contains("1.1.1.1", "2.2.2.2");

    when(repo.findByServiceNameAndActiveTrue("missing")).thenReturn(Optional.empty());
    assertThrows(
        RuntimeException.class,
        () -> service.addAllowedIpToService("missing", new HashSet<>(Arrays.asList("1.1.1.1"))));
  }

  @Test
  void removeAllowedIpFromService_removesAndHandlesMissing() {
    ServiceAuthenticationKey k =
        ServiceAuthenticationKey.builder()
            .id(8L)
            .serviceName("s")
            .allowedIps(new HashSet<>(Set.of("3.3.3.3")))
            .active(true)
            .build();
    when(repo.findByServiceNameAndActiveTrue("s")).thenReturn(Optional.of(k));

    service.removeAllowedIpFromService("s", "3.3.3.3");
    verify(repo).save(k);
    assertThat(k.getAllowedIps()).doesNotContain("3.3.3.3");

    when(repo.findByServiceNameAndActiveTrue("missing")).thenReturn(Optional.empty());
    assertThrows(
        RuntimeException.class, () -> service.removeAllowedIpFromService("missing", "3.3.3.3"));
  }

  @Test
  void setAllowedIpsForService_setsAndSaves() {
    ServiceAuthenticationKey k =
        ServiceAuthenticationKey.builder()
            .id(9L)
            .serviceName("s")
            .allowedIps(new HashSet<>())
            .active(true)
            .build();
    when(repo.findByServiceNameAndActiveTrue("s")).thenReturn(Optional.of(k));

    service.setAllowedIpsForService("s", Set.of(" 9.9.9.9 ", "::1", "invalid"));

    verify(repo).save(k);
    assertThat(k.getAllowedIps()).contains("9.9.9.9", "::1");
    assertThat(k.getAllowedIps()).doesNotContain("invalid");
  }

  @Test
  void getAllowedIpsForService_returnsCopyOrThrows() {
    ServiceAuthenticationKey k =
        ServiceAuthenticationKey.builder()
            .id(10L)
            .serviceName("s")
            .allowedIps(new HashSet<>(Set.of("1.1.1.1")))
            .active(true)
            .build();
    when(repo.findByServiceNameAndActiveTrue("s")).thenReturn(Optional.of(k));

    Set<String> copy = service.getAllowedIpsForService("s");
    assertThat(copy).contains("1.1.1.1");
    copy.add("2.2.2.2");
    assertThat(k.getAllowedIps()).doesNotContain("2.2.2.2");

    when(repo.findByServiceNameAndActiveTrue("missing")).thenReturn(Optional.empty());
    assertThrows(RuntimeException.class, () -> service.getAllowedIpsForService("missing"));
  }

  @Test
  void getServiceByAuthKey_returnsServiceOrNull() {
    ServiceAuthenticationKey k =
        ServiceAuthenticationKey.builder()
            .id(11L)
            .serviceName("s")
            .apiKeyHash("h")
            .allowedIps(new HashSet<>())
            .active(true)
            .build();
    when(repo.findAll()).thenReturn(List.of(k));
    when(passwordEncoder.matches("plain", "h")).thenReturn(true);

    ServiceAuthenticationKey found = service.getServiceByAuthKey("plain");
    assertThat(found).isSameAs(k);

    when(passwordEncoder.matches("bad", "h")).thenReturn(false);
    ServiceAuthenticationKey notFound = service.getServiceByAuthKey("bad");
    assertThat(notFound).isNull();
  }

  @Test
  void updateLastUsed_setsTimestamp() {
    ServiceAuthenticationKey k =
        ServiceAuthenticationKey.builder()
            .id(12L)
            .serviceName("s")
            .allowedIps(new HashSet<>())
            .active(true)
            .build();
    when(repo.findById(12L)).thenReturn(Optional.of(k));

    service.updateLastUsed(12L);

    verify(repo).save(k);
    assertThat(k.getLastUsed()).isEqualTo(LocalDateTime.ofInstant(clock.instant(), ZoneOffset.UTC));
  }
}
