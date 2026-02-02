package com.travelaide.auth;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelaide.activation.token.ActivationTokenService;
import com.travelaide.config.jwt.JwtTokenProvider;
import com.travelaide.cookie.CookieHelper;
import com.travelaide.cookie.CookieType;
import com.travelaide.user.Status;
import com.travelaide.user.UserDto;
import com.travelaide.user.UserService;
import jakarta.servlet.http.Cookie;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthControllerRestTest {

  private MockMvc mvc;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @Mock private AuthService authService;
  @Mock private UserService userService;
  @Mock private ActivationTokenService activationTokenService;
  @Mock private JwtTokenProvider jwtTokenProvider;
  @Mock private CookieHelper cookieHelper;

  @BeforeEach
  void setup() {
    AuthControllerRest controller =
        new AuthControllerRest(authService, userService, jwtTokenProvider, cookieHelper);

    mvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  void login_setsCookiesAndReturnsOk() throws Exception {
    LoginDto dto = new LoginDto("user@example.com", "pwd");
    JwtAuthResponse jwtResp = new JwtAuthResponse("access-1", "refresh-1");

    when(authService.login(any(), any())).thenReturn(jwtResp);

    Cookie accessCookie = new Cookie(CookieType.ACCESS_TOKEN.getCookieName(), "access-1");
    Cookie refreshCookie = new Cookie(CookieType.REFRESH_TOKEN.getCookieName(), "refresh-1");
    when(cookieHelper.createCookie(eq(CookieType.ACCESS_TOKEN), eq("access-1")))
        .thenReturn(accessCookie);
    when(cookieHelper.createCookie(eq(CookieType.REFRESH_TOKEN), eq("refresh-1")))
        .thenReturn(refreshCookie);

    mvc.perform(
            post("/api/auth/login")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(dto)))
        .andExpect(status().isOk())
        .andExpect(content().string("Login successful"))
        .andExpect(cookie().value(CookieType.ACCESS_TOKEN.getCookieName(), "access-1"))
        .andExpect(cookie().value(CookieType.REFRESH_TOKEN.getCookieName(), "refresh-1"));

    verify(authService, times(1)).login(any(), any());
  }

  @Test
  void logout_deletesCookies() throws Exception {
    Cookie accessDel = new Cookie(CookieType.ACCESS_TOKEN.getCookieName(), null);
    accessDel.setMaxAge(0);
    Cookie refreshDel = new Cookie(CookieType.REFRESH_TOKEN.getCookieName(), null);
    refreshDel.setMaxAge(0);

    when(cookieHelper.deleteCookie(CookieType.ACCESS_TOKEN)).thenReturn(accessDel);
    when(cookieHelper.deleteCookie(CookieType.REFRESH_TOKEN)).thenReturn(refreshDel);

    mvc.perform(post("/api/auth/logout"))
        .andExpect(status().isOk())
        .andExpect(content().string("Logout successful"))
        .andExpect(cookie().maxAge(CookieType.ACCESS_TOKEN.getCookieName(), 0))
        .andExpect(cookie().maxAge(CookieType.REFRESH_TOKEN.getCookieName(), 0));

    verify(cookieHelper, times(1)).deleteCookie(CookieType.ACCESS_TOKEN);
    verify(cookieHelper, times(1)).deleteCookie(CookieType.REFRESH_TOKEN);
  }

  @Test
  void register_callsUserServiceAndReturnsOk() throws Exception {
    UserDto dto = new UserDto("r@example.com", "pwd", "Bob", null, null, "en", Status.ACTIVE, null);

    doReturn(null).when(userService).createUser(any(), any());

    mvc.perform(
            post("/api/auth/register")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(dto)))
        .andExpect(status().isOk())
        .andExpect(content().string("User created successfully"));

    verify(userService, times(1)).createUser(any(), any());
  }

  @Test
  void refresh_setsNewAccessCookie() throws Exception {
    Cookie refresh = new Cookie(CookieType.REFRESH_TOKEN.getCookieName(), "refresh-1");
    when(cookieHelper.getCookie(any(), eq(CookieType.REFRESH_TOKEN)))
        .thenReturn(Optional.of(refresh));

    doReturn("new-access").when(authService).refreshToken(eq("refresh-1"), any());

    Cookie newAccess = new Cookie(CookieType.ACCESS_TOKEN.getCookieName(), "new-access");
    Cookie keepRefresh = new Cookie(CookieType.REFRESH_TOKEN.getCookieName(), "refresh-1");
    when(cookieHelper.createCookie(CookieType.ACCESS_TOKEN, "new-access")).thenReturn(newAccess);
    when(cookieHelper.createCookie(CookieType.REFRESH_TOKEN, "refresh-1")).thenReturn(keepRefresh);

    mvc.perform(post("/api/auth/refresh/token"))
        .andExpect(status().isOk())
        .andExpect(content().string("Token refreshed successfully"))
        .andExpect(cookie().value(CookieType.ACCESS_TOKEN.getCookieName(), "new-access"))
        .andExpect(cookie().value(CookieType.REFRESH_TOKEN.getCookieName(), "refresh-1"));

    verify(authService, times(1)).refreshToken(eq("refresh-1"), any());
  }

  @Test
  void validateNewUser_success() throws Exception {
    String token = "token123";

    AuthController controller = new AuthController(activationTokenService);

    when(activationTokenService.validateToken(eq(token), any())).thenReturn(true);
    when(activationTokenService.activateAccount(eq(token), any())).thenReturn(true);

    mvc = MockMvcBuilders.standaloneSetup(controller).build();

    mvc.perform(get("/api/auth/validate/new-user/" + token)).andExpect(status().isOk());

    verify(activationTokenService, times(1)).validateToken(eq(token), any());
    verify(activationTokenService, times(1)).activateAccount(eq(token), any());
  }
}
