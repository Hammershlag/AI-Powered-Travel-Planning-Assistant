package com.travelaide.auth.usermanagement;

import com.travelaide.user.Status;
import com.travelaide.user.UserDto;
import com.travelaide.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users-rest")
@RequiredArgsConstructor
public class UserManagementRestController {

  private final UserService userService;

  @GetMapping
  @PreAuthorize("@permissionEvaluator.hasRole('ADMIN')")
  public ResponseEntity<Page<UserDto>> searchUsers(
      @RequestParam(required = false) String search,
      @RequestParam(required = false) String role,
      @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
          Pageable pageable) {
    return ResponseEntity.ok(userService.searchUsers(search, role, pageable));
  }

  @PatchMapping("/{email}/status")
  @PreAuthorize("@permissionEvaluator.hasRole('ADMIN')")
  public ResponseEntity<Void> updateStatus(
      @PathVariable String email, @RequestParam Status status) {
    userService.updateUserStatus(email, status);
    return ResponseEntity.ok().build();
  }

  @PostMapping("/{email}/roles")
  @PreAuthorize("@permissionEvaluator.hasRole('ADMIN')")
  public ResponseEntity<UserDto> addRole(@PathVariable String email, @RequestParam String role) {
    return ResponseEntity.ok(userService.addRoleToUser(email, role));
  }

  @DeleteMapping("/{email}/roles")
  @PreAuthorize("@permissionEvaluator.hasRole('ADMIN')")
  public ResponseEntity<UserDto> removeRole(@PathVariable String email, @RequestParam String role) {
    return ResponseEntity.ok(userService.removeRoleFromUser(email, role));
  }
}
