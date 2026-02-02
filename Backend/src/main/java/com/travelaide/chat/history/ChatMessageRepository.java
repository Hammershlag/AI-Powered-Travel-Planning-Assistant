package com.travelaide.chat.history;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {}
