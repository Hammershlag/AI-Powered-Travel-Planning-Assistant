package com.travelaide.config.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.travelaide.user.User;
import com.travelaide.user.UserService;
import com.travelaide.user.role.Role;
import com.travelaide.utils.DateConverter;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JwtTokenProviderTest {

  private UserService userService;
  private DateConverter dateConverter;
  private Clock clock;
  private JwtTokenProvider jwtTokenProvider;

  @BeforeEach
  void setUp() {
    userService = mock(UserService.class);
    dateConverter = mock(DateConverter.class);

    clock = Clock.fixed(Instant.parse("2025-01-01T00:00:00Z"), ZoneId.of("UTC"));

    jwtTokenProvider = new JwtTokenProvider(userService, clock, dateConverter);

    ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationDate", 3600000L); // 1h
    ReflectionTestUtils.setField(jwtTokenProvider, "jwtRefreshExpirationDate", 7200000L); // 2h
    ReflectionTestUtils.setField(jwtTokenProvider, "keyRotationDays", 1);

    when(dateConverter.toDate(any(LocalDateTime.class)))
        .thenAnswer(
            invocation ->
                Date.from(
                    ((LocalDateTime) invocation.getArgument(0))
                        .atZone(clock.getZone())
                        .toInstant()));

    jwtTokenProvider.init();
  }

  @Test
  void generateAccessAndRefreshToken_and_parseClaims() throws Exception {
    String email = "user@example.com";

    User user =
        User.builder()
            .email(email)
            .firstName("John")
            .language(java.util.Locale.ENGLISH)
            .roles(Set.of(Role.builder().roleId(1L).name("USER").build()))
            .userId("uid-1")
            .build();

    when(userService.getUser(eq(email))).thenReturn(user);

    String access = jwtTokenProvider.generateAccessToken(email, user.getRoles());
    String refresh = jwtTokenProvider.generateRefreshToken(email);

    assertThat(access).isNotNull();
    assertThat(refresh).isNotNull();

    String parsedEmail = TestJwtUtils.subjectFromToken(access);
    assertThat(parsedEmail).isEqualTo(email);

    assertThat(TestJwtUtils.rolesFromToken(access)).containsExactly("USER");
  }

  @Test
  void rotateKey_changesKeyId_and_jwksContainsKey() {
    String beforeKid = jwtTokenProvider.getCurrentKeyId();

    LocalDateTime old = LocalDateTime.now(clock).minusDays(2);
    ReflectionTestUtils.setField(jwtTokenProvider, "keyCreatedAt", old);

    String pub = jwtTokenProvider.getCurrentPublicKey();
    String afterKid = jwtTokenProvider.getCurrentKeyId();

    assertThat(pub).isNotNull();
    assertThat(afterKid).isNotEqualTo(beforeKid);

    var jwks = jwtTokenProvider.getJwks();
    assertThat(jwks).isNotNull();
    assertThat(jwks.getKeys()).isNotEmpty();
    assertThat(jwks.getKeys().get(0).getKid()).isEqualTo(jwtTokenProvider.getCurrentKeyId());
  }
}
