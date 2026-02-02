package com.travelaide.auth.usermanagement;

import com.travelaide.user.role.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class UserManagementController {

  private final RoleService roleService;

  @GetMapping("/dashboard")
  @PreAuthorize("@permissionEvaluator.hasRole('ADMIN')")
  public String getDashboard(Model model) {
    model.addAttribute("allRoles", roleService.getAllRoles());
    return "admin/users";
  }
}
