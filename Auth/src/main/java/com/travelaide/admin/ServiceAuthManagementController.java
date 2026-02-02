package com.travelaide.admin;

import com.travelaide.auth.apikey.ServiceKeyAuthenticationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Slf4j
@Controller
@RequestMapping("/api/admin/service-auth")
@RequiredArgsConstructor
public class ServiceAuthManagementController {

  private final ServiceKeyAuthenticationService authService;

  @GetMapping("/dashboard")
  @PreAuthorize("@permissionEvaluator.hasRole('ADMIN')")
  public String getManagementDashboard(Model model) {
    model.addAttribute("services", authService.getAllActiveServices());
    return "admin/services";
  }
}
