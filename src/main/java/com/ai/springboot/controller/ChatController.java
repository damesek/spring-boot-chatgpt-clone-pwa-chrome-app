package com.ai.springboot.controller;

import com.ai.springboot.constants.SecurityConstants;
import com.ai.springboot.dto.*;
import com.ai.springboot.entity.Chat;
import com.ai.springboot.entity.Message;
import com.ai.springboot.exception.AIServiceException;
import com.ai.springboot.exception.ChatNotFoundException;
import com.ai.springboot.service.ChatService;
import com.ai.springboot.service.MessageService;
import com.ai.springboot.service.AIService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Chat operations
 * Refactored to use DTOs and proper exception handling
 */
@RestController
@RequestMapping(SecurityConstants.CHAT_API_PATH)
@CrossOrigin(origins = "${app.cors.allowed-origins:" + SecurityConstants.DEFAULT_ALLOWED_ORIGINS + "}")
public class ChatController {
    
    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);
    
    private final ChatService chatService;
    private final MessageService messageService;
    private final AIService aiService;
    
    @Autowired
    public ChatController(ChatService chatService, MessageService messageService, AIService aiService) {
        this.chatService = chatService;
        this.messageService = messageService;
        this.aiService = aiService;
    }
    
    /**
     * Get all chats
     * GET /api/chats
     */
    @GetMapping
    public ResponseEntity<List<ChatResponse>> getAllChats() {
        logger.debug("Getting all chats");
        
        List<Chat> chats = chatService.getAllChats();
        List<ChatResponse> chatResponses = chats.stream()
                .map(ChatResponse::from)
                .toList();
        
        logger.debug("Retrieved {} chats", chatResponses.size());
        return ResponseEntity.ok(chatResponses);
    }
    
    /**
     * Create new chat
     * POST /api/chats
     */
    @PostMapping
    public ResponseEntity<ChatResponse> createChat(@Valid @RequestBody CreateChatRequest request) {
        logger.debug("Creating new chat with title: {}", request.title());
        
        Chat chat = chatService.createChat(request.title());
        ChatResponse response = ChatResponse.from(chat);
        
        logger.debug("Created chat with ID: {}", response.id());
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get chat by ID
     * GET /api/chats/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ChatResponse> getChatById(@PathVariable Long id) {
        logger.debug("Getting chat by ID: {}", id);
        
        Chat chat = chatService.findChatById(id)
                .orElseThrow(() -> new ChatNotFoundException(id));
        
        ChatResponse response = ChatResponse.from(chat);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Update chat title
     * PUT /api/chats/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ChatResponse> updateChatTitle(
            @PathVariable Long id, 
            @Valid @RequestBody UpdateChatRequest request) {
        
        logger.debug("Updating chat title - ID: {}, New title: {}", id, request.title());
        
        Chat updatedChat = chatService.updateChatTitle(id, request.title());
        ChatResponse response = ChatResponse.from(updatedChat);
        
        logger.debug("Updated chat title successfully");
        return ResponseEntity.ok(response);
    }
    
    /**
     * Delete chat
     * DELETE /api/chats/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChat(@PathVariable Long id) {
        logger.debug("Deleting chat - ID: {}", id);
        
        chatService.deleteChat(id);
        
        logger.debug("Chat deleted successfully");
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Get chat messages
     * GET /api/chats/{id}/messages
     */
    @GetMapping("/{id}" + SecurityConstants.MESSAGE_API_PATH)
    public ResponseEntity<List<MessageResponse>> getChatMessages(@PathVariable Long id) {
        logger.debug("Getting messages for chat ID: {}", id);
        
        List<Message> messages = messageService.getMessagesByChatId(id);
        List<MessageResponse> messageResponses = messages.stream()
                .map(MessageResponse::from)
                .toList();
        
        logger.debug("Retrieved {} messages for chat {}", messageResponses.size(), id);
        return ResponseEntity.ok(messageResponses);
    }
    
    /**
     * Send message and get AI response
     * POST /api/chats/{id}/messages
     */
    @PostMapping("/{id}" + SecurityConstants.MESSAGE_API_PATH)
    public ResponseEntity<MessageResponse> sendMessage(
            @PathVariable Long id, 
            @Valid @RequestBody CreateMessageRequest request) {
        
        logger.debug("Sending message to chat ID: {}", id);
        
        try {
            // Create user message
            CreateMessageRequest userMessageRequest = CreateMessageRequest.userMessage(id, request.content());
            Message userMessage = messageService.createMessage(userMessageRequest);
            logger.debug("User message saved with ID: {}", userMessage.getId());
            
            // Generate AI response
            String aiResponse = aiService.generateResponse(request.content());
            logger.debug("AI response generated");
            
            // Create assistant message
            CreateMessageRequest assistantMessageRequest = CreateMessageRequest.assistantMessage(id, aiResponse);
            Message assistantMessage = messageService.createMessage(assistantMessageRequest);
            logger.debug("Assistant message saved with ID: {}", assistantMessage.getId());
            
            // Return assistant message response
            MessageResponse response = MessageResponse.from(assistantMessage);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error while processing message", e);
            throw new AIServiceException("Failed to process message", e);
        }
    }
    
    /**
     * Search chats
     * GET /api/chats/search?q={searchTerm}
     */
    @GetMapping(SecurityConstants.SEARCH_API_PATH)
    public ResponseEntity<List<ChatResponse>> searchChats(
            @RequestParam(required = false, name = "q") String searchTerm) {
        
        logger.debug("Searching chats with term: {}", searchTerm);
        
        List<Chat> chats = chatService.searchChatsByTitle(searchTerm);
        List<ChatResponse> chatResponses = chats.stream()
                .map(ChatResponse::from)
                .toList();
        
        logger.debug("Found {} chats matching search term", chatResponses.size());
        return ResponseEntity.ok(chatResponses);
    }
}
