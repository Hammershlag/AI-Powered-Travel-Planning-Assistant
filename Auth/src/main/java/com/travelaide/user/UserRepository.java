package com.travelaide.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {

  boolean existsByEmailAndStatusNot(String email, Status status);

  boolean existsByEmailAndUserIdNot(String email, String userId);

  Optional<User> findByEmail(String email);
}
