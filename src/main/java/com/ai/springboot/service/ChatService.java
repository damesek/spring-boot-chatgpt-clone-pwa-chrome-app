package com.ai.springboot.service;

import com.ai.springboot.constants.ValidationConstants;
import com.ai.springboot.entity.Chat;
import com.ai.springboot.exception.ChatNotFoundException;
import com.ai.springboot.exception.ValidationException;
import com.ai.springboot.repository.ChatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing chats
 * Refactored to use constants and proper exception handling
 */
@Service
@Transactional
public class ChatService {
    
    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);
    
    private final ChatRepository chatRepository;
    
    @Autowired
    public ChatService(ChatRepository chatRepository) {
        this.chatRepository = chatRepository;
    }
    
    /**
     * Create a new chat with the given title
     */
    public Chat createChat(String title) {
        logger.debug("Creating new chat with title: {}", title);
        
        String validatedTitle = validateAndNormalizeTitle(title);
        Chat chat = buildChat(validatedTitle);
        Chat savedChat = persistChat(chat);
        
        logger.debug("Created chat with ID: {} and title: {}", savedChat.getId(), savedChat.getTitle());
        return savedChat;
    }
    
    /**
     * Find chat by ID
     */
    @Transactional(readOnly = true)
    public Optional<Chat> findChatById(Long id) {
        logger.debug("Finding chat by ID: {}", id);
        
        if (id == null) {
            logger.warn("Attempted to find chat with null ID");
            return Optional.empty();
        }
        
        return chatRepository.findById(id);
    }
    
    /**
     * Get chat by ID or throw exception
     */
    @Transactional(readOnly = true)
    public Chat getChatById(Long id) {
        return findChatById(id)
                .orElseThrow(() -> new ChatNotFoundException(id));
    }
    
    /**
     * Get all chats ordered by creation date (newest first)
     */
    @Transactional(readOnly = true)
    public List<Chat> getAllChats() {
        logger.debug("Getting all chats");
        
        List<Chat> chats = chatRepository.findAllOrderByCreatedAtDesc();
        
        logger.debug("Retrieved {} chats", chats.size());
        return chats;
    }
    
    /**
     * Update chat title
     */
    public Chat updateChatTitle(Long chatId, String newTitle) {
        logger.debug("Updating chat title - ID: {}, New title: {}", chatId, newTitle);
        
        Chat chat = getChatById(chatId);
        String validatedTitle = validateAndNormalizeTitle(newTitle);
        
        chat.setTitle(validatedTitle);
        Chat updatedChat = persistChat(chat);
        
        logger.debug("Updated chat title successfully");
        return updatedChat;
    }
    
    /**
     * Delete chat by ID
     */
    public void deleteChat(Long chatId) {
        logger.debug("Deleting chat with ID: {}", chatId);
        
        if (!chatExists(chatId)) {
            throw new ChatNotFoundException(chatId);
        }
        
        chatRepository.deleteById(chatId);
        
        logger.debug("Chat deleted successfully");
    }
    
    /**
     * Search chats by title
     */
    @Transactional(readOnly = true)
    public List<Chat> searchChatsByTitle(String searchTerm) {
        logger.debug("Searching chats by title: {}", searchTerm);
        
        if (!StringUtils.hasText(searchTerm)) {
            return getAllChats();
        }
        
        List<Chat> chats = chatRepository.findByTitleContainingIgnoreCase(searchTerm.trim());
        
        logger.debug("Found {} chats matching search term", chats.size());
        return chats;
    }
    
    /**
     * Get recent chats (ordered by last update)
     */
    @Transactional(readOnly = true)
    public List<Chat> getRecentChats(int limit) {
        logger.debug("Getting {} recent chats", limit);
        
        int validatedLimit = validateLimit(limit);
        List<Chat> chats = chatRepository.findTopNChatsOrderByUpdatedAtDesc(validatedLimit);
        
        logger.debug("Retrieved {} recent chats", chats.size());
        return chats;
    }
    
    /**
     * Check if chat exists
     */
    @Transactional(readOnly = true)
    public boolean chatExists(Long chatId) {
        if (chatId == null) {
            return false;
        }
        return chatRepository.existsById(chatId);
    }
    
    /**
     * Get total number of chats
     */
    @Transactional(readOnly = true)
    public long getTotalChatCount() {
        long count = chatRepository.count();
        logger.debug("Total chat count: {}", count);
        return count;
    }
    
    // Private helper methods following Extract Method refactoring
    
    /**
     * Validate and normalize chat title
     */
    private String validateAndNormalizeTitle(String title) {
        if (!StringUtils.hasText(title)) {
            return ValidationConstants.DEFAULT_CHAT_TITLE;
        }
        
        String trimmedTitle = title.trim();
        
        if (trimmedTitle.length() > ValidationConstants.MAX_CHAT_TITLE_LENGTH) {
            throw ValidationException.invalidChatTitle(trimmedTitle);
        }
        
        return trimmedTitle;
    }
    
    /**
     * Build chat entity with validated title
     */
    private Chat buildChat(String title) {
        return new Chat(title);
    }
    
    /**
     * Persist chat to database
     */
    private Chat persistChat(Chat chat) {
        return chatRepository.save(chat);
    }
    
    /**
     * Validate limit parameter for queries
     */
    private int validateLimit(int limit) {
        if (limit <= 0) {
            logger.warn("Invalid limit provided: {}, using default", limit);
            return ValidationConstants.DEFAULT_PAGE_SIZE;
        }
        
        if (limit > ValidationConstants.MAX_PAGE_SIZE) {
            logger.warn("Limit {} exceeds maximum {}, using maximum", limit, ValidationConstants.MAX_PAGE_SIZE);
            return ValidationConstants.MAX_PAGE_SIZE;
        }
        
        return limit;
    }
}
