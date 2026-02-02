package com.travelaide.auth.apikey;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
interface ServiceKeyAuthenticationRepository extends JpaRepository<ServiceAuthenticationKey, Long> {

  Optional<ServiceAuthenticationKey> findByServiceNameAndActiveTrue(String serviceName);

}
