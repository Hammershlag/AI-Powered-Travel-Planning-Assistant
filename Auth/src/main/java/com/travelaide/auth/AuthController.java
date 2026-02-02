package com.travelaide.auth;

import com.travelaide.activation.token.ActivationTokenService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

@RequiredArgsConstructor
@Controller
@Slf4j
@RequestMapping("/api/auth")
@Tag(
    name = "Authentication",
    description =
        "Endpoints for user authentication. "
            + "Keep in mind that all endpoints other than /login and /register require a valid JWT token in the Authorization header with a Bearer prefix")
public class AuthController {

  private final ActivationTokenService activationTokenService;

  @Value("${FRONTEND_BASE_URL:http://localhost:5137}")
  private String frontendUrl;

  @SneakyThrows
  @GetMapping("/validate/new-user/{activationToken}")
  public ModelAndView validateNewUser(
      @PathVariable String activationToken, HttpServletRequest request) {

    ModelAndView mav = new ModelAndView("activation-result");
    mav.addObject("frontendUrl", frontendUrl);

    if (activationToken == null
        || !activationTokenService.validateToken(activationToken, request)
        || !activationTokenService.activateAccount(activationToken, request)) {

      mav.addObject("success", false);
      mav.addObject("title", "Activation Failed");
      mav.addObject(
          "message",
          "The activation link is invalid or has expired. Please try registering again.");
      return mav;
    }

    mav.addObject("success", true);
    mav.addObject("title", "Account Activated");
    mav.addObject("message", "Your account is now active! You can now log in to TravelAIde.");
    return mav;
  }
}
