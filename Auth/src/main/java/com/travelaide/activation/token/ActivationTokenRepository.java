package com.travelaide.activation.token;

import com.travelaide.user.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
interface ActivationTokenRepository extends JpaRepository<ActivationToken, String> {

  boolean existsByToken(String token);

  void deleteActivationTokenByToken(String token);

  @Modifying
  @Transactional
  @Query(
      "UPDATE User u SET u.status = :status WHERE u.email = (SELECT t.email FROM ActivationToken t WHERE t.token = :token)")
  int activateUserByToken(@Param("token") String token, @Param("status") Status status);

  @Modifying
  @Transactional
  @Query(
      value =
          "DELETE FROM users_roles ur WHERE ur.user_id IN (SELECT u.user_id FROM users u JOIN activation_tokens t ON u.email = t.email WHERE t.expiration_date < :date); "
              + "DELETE FROM users u WHERE u.email IN (SELECT t.email FROM activation_tokens t WHERE t.expiration_date < :date)",
      nativeQuery = true)
  int deleteUsersForExpiredTokens(@Param("date") LocalDateTime date);

  @Modifying
  @Transactional
  @Query("DELETE FROM ActivationToken t WHERE t.expirationDate < :date")
  int deleteTokensExpiredAfter(@Param("date") LocalDateTime date);

  @Query("SELECT a.email FROM ActivationToken a WHERE a.expirationDate < :now")
  List<String> findEmailsForExpiredTokens(@Param("now") LocalDateTime now);

  @Query("SELECT COUNT(a) FROM ActivationToken a WHERE a.expirationDate < :now")
  int countExpiredTokens(@Param("now") LocalDateTime now);
}
