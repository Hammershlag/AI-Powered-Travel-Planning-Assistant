package com.travelaide.chat.history;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
interface ChatRepository extends JpaRepository<Chat, UUID> {

  @Query("SELECT c FROM Chat c WHERE c.user.id = :userId ORDER BY c.updatedAt DESC")
  List<Chat> findAllByUserIdOrderByUpdatedAtDesc(@Param("userId") String userId);

  Optional<Chat> findFirstByUserIdAndMessageCount(String userId, int messageCount);
}
