package com.ai.springboot.repository;

import com.ai.springboot.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatRepository extends JpaRepository<Chat, Long> {
    
    /**
     * Chateket keres cím alapján (részleges egyezés, kis-nagybetű érzéketlen)
     */
    List<Chat> findByTitleContainingIgnoreCase(String title);
    
    /**
     * Összes chatet visszaadja létrehozási idő szerint csökkenő sorrendben
     */
    @Query("SELECT c FROM Chat c ORDER BY c.createdAt DESC")
    List<Chat> findAllOrderByCreatedAtDesc();
    
    /**
     * Legutóbbi N chat visszaadása
     */
    @Query("SELECT c FROM Chat c ORDER BY c.updatedAt DESC LIMIT ?1")
    List<Chat> findTopNChatsOrderByUpdatedAtDesc(int limit);
}