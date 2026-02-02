package com.travelaide.user;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

  private final UserService userService;

  @Override
  public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
    try {
      User user = userService.getUser(email);

      var authorities =
          user.getRoles().stream()
              .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
              .collect(Collectors.toList());

      return new org.springframework.security.core.userdetails.User(
          user.getEmail(), user.getPassword(), authorities);
    } catch (Exception e) {
      throw new UsernameNotFoundException("User not found with email: " + email);
    }
  }
}
