package com.travelaide.user.role;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Transactional(readOnly = true)
interface RoleRepository extends JpaRepository<Role, Long> {

  Optional<Role> findByName(String name);
}
