package com.travelaide.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;

  public void addIfNotExists(String id, String email) {
    Optional<User> existing = userRepository.findByIdOrEmail(id, email);

    if (existing.isEmpty()) {
      userRepository.save(User.builder().id(id).email(email).build());
    } else {
      User user = existing.get();
      if (!user.getEmail().equals(email)) {
        user.setEmail(email);
        userRepository.save(user);
      }
    }
  }
}
