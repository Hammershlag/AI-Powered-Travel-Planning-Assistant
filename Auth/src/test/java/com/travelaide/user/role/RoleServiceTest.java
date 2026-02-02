package com.travelaide.user.role;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RoleServiceTest {

  private RoleRepository roleRepository;
  private RoleService roleService;

  @BeforeEach
  void setUp() {
    roleRepository = mock(RoleRepository.class);
    roleService = new RoleService();

    try {
      var field = RoleService.class.getDeclaredField("roleRepository");
      field.setAccessible(true);
      field.set(roleService, roleRepository);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @Test
  void testGetDefaultRoleFound() {
    Role defaultRole = new Role();
    defaultRole.setName("USER");

    when(roleRepository.findByName("USER")).thenReturn(Optional.of(defaultRole));

    Role result = roleService.getDefaultRole();
    assertEquals("USER", result.getName());
    verify(roleRepository).findByName("USER");
  }

  @Test
  void testGetDefaultRoleNotFound() {
    when(roleRepository.findByName("USER")).thenReturn(Optional.empty());

    RuntimeException exception =
        assertThrows(RuntimeException.class, () -> roleService.getDefaultRole());
    assertEquals("Default role not found", exception.getMessage());
    verify(roleRepository).findByName("USER");
  }
}
