package com.travelaide.user.role;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleService {

  private static final String DEFAULT_ROLE = "USER";

  @Autowired private RoleRepository roleRepository;

  public Role getDefaultRole() {
    return roleRepository
        .findByName(DEFAULT_ROLE)
        .orElseThrow(() -> new RuntimeException("Default role not found"));
  }

  public Role getRoleByName(String name) {
    return roleRepository
        .findByName(name)
        .orElseThrow(() -> new RuntimeException("Role not found: " + name));
  }

  public List<Role> getAllRoles() {
    return roleRepository.findAll();
  }
}
