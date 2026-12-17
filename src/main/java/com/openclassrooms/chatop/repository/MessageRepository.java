package com.openclassrooms.chatop.repository;

import com.openclassrooms.chatop.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data access for the messages.
 */
public interface MessageRepository extends JpaRepository<Message, Integer> {
}
