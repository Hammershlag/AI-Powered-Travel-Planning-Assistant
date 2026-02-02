package com.travelaide.user;

import com.travelaide.activation.token.ActivationEmailSender;
import com.travelaide.activation.token.ActivationTokenService;
import com.travelaide.auditlog.AuditLogFacade;
import com.travelaide.exceptions.exceptions.AuthenticationException;
import com.travelaide.user.role.Role;
import com.travelaide.user.role.RoleService;
import com.travelaide.utils.dataVerification.DataVerification;
import jakarta.persistence.criteria.Join;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;
  private final RoleService roleService;
  private final ActivationTokenService activationTokenService;
  private final PasswordEncoder passwordEncoder;
  private final ActivationEmailSender activationEmailSender;
  private final Clock clock;
  private final DataVerification dataVerification;
  private final AuditLogFacade auditLogFacade;

  @Transactional
  public User createUser(UserDto userDto, HttpServletRequest request) throws Exception {
    String email = userDto.email();

    try {
      Role user_role = roleService.getDefaultRole();

      User user =
          User.builder()
              .email(email)
              .password(userDto.password())
              .firstName(userDto.firstName())
              .birthDate(userDto.birthDate())
              .country(userDto.country())
              .language(Locale.of(userDto.language()))
              .roles(Set.of(user_role))
              .createdAt(LocalDateTime.now(clock))
              .updatedAt(LocalDateTime.now(clock))
              .status(Status.PENDING_VERIFICATION)
              .build();

      if (!verifyUser(user)) {
        auditLogFacade.logFailedRegistration(email, request, "User data validation failed");
        throw new AuthenticationException("Invalid user data");
      }

      user.setPassword(passwordEncoder.encode(user.getPassword()));
      userRepository.save(user);

      String activationToken = activationTokenService.generateToken(user.getEmail(), request);
      String activationLink = activationTokenService.generateLink(activationToken);

      activationEmailSender.sendActivationMail(
          user.getEmail(), user.getFirstName(), activationLink);

      auditLogFacade.logSuccessfulRegistration(
          email, request, "User registered successfully, activation email sent");

      return user;

    } catch (AuthenticationException e) {
      auditLogFacade.logFailedRegistration(email, request, e.getMessage());
      throw e;
    } catch (Exception e) {
      auditLogFacade.logFailedRegistration(
          email, request, "Registration failed due to system error: " + e.getMessage());
      throw e;
    }
  }

  private boolean verifyUser(User user) throws AuthenticationException {

    if (!dataVerification.verifyUser(user)) throw new AuthenticationException("Invalid user data");

    if (user.getUserId() != null) {
      if (userRepository.existsByEmailAndUserIdNot(user.getEmail(), user.getUserId()))
        throw new AuthenticationException("Email already exists");
    } else {
      if (userRepository.existsByEmailAndStatusNot(user.getEmail(), Status.DELETED))
        throw new AuthenticationException("Email already exists");
    }

    return true;
  }

  public User getUser(String email) throws AuthenticationException {
    User user =
        userRepository
            .findByEmail(email)
            .orElseThrow(() -> new AuthenticationException("User not found"));

    if (user.getStatus() == Status.DELETED) {
      throw new AuthenticationException("User is deleted");
    }
    if (user.getStatus() == Status.DISABLED) {
      throw new AuthenticationException("User is disabled");
    }

    return user;
  }

  public void updateLastLogin(User user) {
    user.setLastLogin(LocalDateTime.now(clock));
    userRepository.save(user);
  }

  public Page<UserDto> searchUsers(String name, String roleName, Pageable pageable) {
    Specification<User> spec = (root, query, cb) -> cb.conjunction();

    if (name != null && !name.isBlank()) {
      String search = "%" + name.toLowerCase() + "%";
      spec =
          spec.and(
              (root, query, cb) ->
                  cb.or(
                      cb.like(cb.lower(root.get("firstName")), search),
                      cb.like(cb.lower(root.get("email")), search)));
    }

    if (roleName != null && !roleName.isBlank()) {
      spec =
          spec.and(
              (root, query, cb) -> {
                Join<User, Role> roles = root.join("roles");
                return cb.equal(roles.get("name"), roleName);
              });
    }

    return userRepository.findAll(spec, pageable).map(UserDto::fromUser);
  }

  @SneakyThrows
  @Transactional
  public void updateUserStatus(String email, Status status) {
    User user = getUser(email);
    user.setStatus(status);

    if (status == Status.DISABLED) {
      user.setDisabledAt(LocalDateTime.now(clock));
    }

    userRepository.save(user);
  }

  @SneakyThrows
  @Transactional
  public UserDto addRoleToUser(String email, String roleName) {
    User user = getUser(email);
    Role role = roleService.getRoleByName(roleName);
    user.getRoles().add(role);
    User saved = userRepository.save(user);
    return UserDto.fromUser(saved);
  }

  @SneakyThrows
  @Transactional
  public UserDto removeRoleFromUser(String email, String roleName) {
    User user = getUser(email);
    user.getRoles().removeIf(r -> r.getName().equals(roleName));
    User saved = userRepository.save(user);
    return UserDto.fromUser(saved);
  }
}
