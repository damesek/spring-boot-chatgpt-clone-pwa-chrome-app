package com.ai.springboot.repository;

import com.ai.springboot.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    
    /**
     * Egy chat összes üzenetét visszaadja idő szerint rendezve
     */
    @Query("SELECT m FROM Message m WHERE m.chat.id = :chatId ORDER BY m.createdAt ASC")
    List<Message> findByChatIdOrderByCreatedAtAsc(@Param("chatId") Long chatId);
    
    /**
     * Egy chat üzeneteinek számát visszaadja
     */
    @Query("SELECT COUNT(m) FROM Message m WHERE m.chat.id = :chatId")
    long countByChatId(@Param("chatId") Long chatId);
    
    /**
     * Üzeneteket keres tartalom alapján egy adott chatben
     */
    @Query("SELECT m FROM Message m WHERE m.chat.id = :chatId AND LOWER(m.content) LIKE LOWER(CONCAT('%', :searchTerm, '%')) ORDER BY m.createdAt ASC")
    List<Message> findByChatIdAndContentContainingIgnoreCase(@Param("chatId") Long chatId, @Param("searchTerm") String searchTerm);
    
    /**
     * Legutóbbi üzenet egy chatben
     */
    @Query("SELECT m FROM Message m WHERE m.chat.id = :chatId ORDER BY m.createdAt DESC LIMIT 1")
    Message findLatestMessageByChatId(@Param("chatId") Long chatId);
}