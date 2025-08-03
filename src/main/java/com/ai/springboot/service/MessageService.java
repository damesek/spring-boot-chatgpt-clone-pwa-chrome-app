package com.ai.springboot.service;

import com.ai.springboot.constants.ValidationConstants;
import com.ai.springboot.dto.CreateMessageRequest;
import com.ai.springboot.entity.Chat;
import com.ai.springboot.entity.Message;
import com.ai.springboot.exception.ChatNotFoundException;
import com.ai.springboot.exception.MessageNotFoundException;
import com.ai.springboot.exception.ValidationException;
import com.ai.springboot.repository.MessageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing messages
 * Refactored to use DTOs and proper exception handling
 */
@Service
@Transactional
public class MessageService {
    
    private static final Logger logger = LoggerFactory.getLogger(MessageService.class);
    
    private final MessageRepository messageRepository;
    private final ChatService chatService;
    
    @Autowired
    public MessageService(MessageRepository messageRepository, ChatService chatService) {
        this.messageRepository = messageRepository;
        this.chatService = chatService;
    }
    
    /**
     * Create a new message using DTO
     */
    public Message createMessage(CreateMessageRequest request) {
        logger.debug("Creating message for chat ID: {} with type: {}", request.chatId(), request.type());
        
        validateMessageRequest(request);
        Chat chat = getChatById(request.chatId());
        Message message = buildMessage(request, chat);
        Message savedMessage = persistMessage(message);
        associateMessageWithChat(chat, savedMessage);
        
        logger.debug("Message created with ID: {}", savedMessage.getId());
        return savedMessage;
    }
    
    /**
     * Get all messages for a chat ordered by creation time
     */
    @Transactional(readOnly = true)
    public List<Message> getMessagesByChatId(Long chatId) {
        logger.debug("Getting messages for chat ID: {}", chatId);
        
        validateChatExists(chatId);
        List<Message> messages = messageRepository.findByChatIdOrderByCreatedAtAsc(chatId);
        
        logger.debug("Retrieved {} messages for chat {}", messages.size(), chatId);
        return messages;
    }
    
    /**
     * Find message by ID
     */
    @Transactional(readOnly = true)
    public Optional<Message> findMessageById(Long messageId) {
        logger.debug("Finding message by ID: {}", messageId);
        return messageRepository.findById(messageId);
    }
    
    /**
     * Get message by ID or throw exception
     */
    @Transactional(readOnly = true)
    public Message getMessageById(Long messageId) {
        return findMessageById(messageId)
                .orElseThrow(() -> new MessageNotFoundException(messageId));
    }
    
    /**
     * Delete message by ID
     */
    public void deleteMessage(Long messageId) {
        logger.debug("Deleting message with ID: {}", messageId);
        
        Message message = getMessageById(messageId);
        disassociateMessageFromChat(message);
        messageRepository.deleteById(messageId);
        
        logger.debug("Message deleted successfully");
    }
    
    /**
     * Get message count for a chat
     */
    @Transactional(readOnly = true)
    public long getMessageCountByChatId(Long chatId) {
        logger.debug("Getting message count for chat ID: {}", chatId);
        
        validateChatExists(chatId);
        return messageRepository.countByChatId(chatId);
    }
    
    /**
     * Search messages in a chat by content
     */
    @Transactional(readOnly = true)
    public List<Message> searchMessagesInChat(Long chatId, String searchTerm) {
        logger.debug("Searching messages in chat {} with term: {}", chatId, searchTerm);
        
        validateChatExists(chatId);
        
        if (!StringUtils.hasText(searchTerm)) {
            return getMessagesByChatId(chatId);
        }
        
        List<Message> messages = messageRepository.findByChatIdAndContentContainingIgnoreCase(
            chatId, searchTerm.trim());
        
        logger.debug("Found {} messages matching search term", messages.size());
        return messages;
    }
    
    /**
     * Get latest message for a chat
     */
    @Transactional(readOnly = true)
    public Optional<Message> getLatestMessageByChatId(Long chatId) {
        logger.debug("Getting latest message for chat ID: {}", chatId);
        
        if (!chatService.chatExists(chatId)) {
            return Optional.empty();
        }
        
        Message latestMessage = messageRepository.findLatestMessageByChatId(chatId);
        return Optional.ofNullable(latestMessage);
    }
    
    /**
     * Create user message - convenience method
     */
    public Message createUserMessage(Long chatId, String content) {
        CreateMessageRequest request = CreateMessageRequest.userMessage(chatId, content);
        return createMessage(request);
    }
    
    /**
     * Create assistant message - convenience method
     */
    public Message createAssistantMessage(Long chatId, String content) {
        CreateMessageRequest request = CreateMessageRequest.assistantMessage(chatId, content);
        return createMessage(request);
    }
    
    // Private helper methods following Extract Method refactoring
    
    /**
     * Validate message creation request
     */
    private void validateMessageRequest(CreateMessageRequest request) {
        if (request.chatId() == null) {
            throw ValidationException.missingRequiredField("chatId");
        }
        
        if (request.type() == null) {
            throw ValidationException.missingRequiredField("type");
        }
        
        if (!StringUtils.hasText(request.content())) {
            throw ValidationException.invalidMessageContent(request.content());
        }
        
        if (request.content().length() > ValidationConstants.MAX_MESSAGE_CONTENT_LENGTH) {
            throw ValidationException.invalidMessageContent(request.content());
        }
    }
    
    /**
     * Get chat by ID or throw exception
     */
    private Chat getChatById(Long chatId) {
        return chatService.findChatById(chatId)
                .orElseThrow(() -> new ChatNotFoundException(chatId));
    }
    
    /**
     * Validate that chat exists
     */
    private void validateChatExists(Long chatId) {
        if (!chatService.chatExists(chatId)) {
            throw new ChatNotFoundException(chatId);
        }
    }
    
    /**
     * Build message entity from request
     */
    private Message buildMessage(CreateMessageRequest request, Chat chat) {
        return new Message(request.type(), request.content().trim(), chat);
    }
    
    /**
     * Persist message to database
     */
    private Message persistMessage(Message message) {
        return messageRepository.save(message);
    }
    
    /**
     * Associate message with chat (bidirectional relationship)
     */
    private void associateMessageWithChat(Chat chat, Message message) {
        chat.addMessage(message);
    }
    
    /**
     * Remove message from chat (bidirectional relationship)
     */
    private void disassociateMessageFromChat(Message message) {
        Chat chat = message.getChat();
        if (chat != null) {
            chat.removeMessage(message);
        }
    }
    
    // Legacy methods for backward compatibility - will be deprecated
    
    /**
     * @deprecated Use createMessage(CreateMessageRequest) instead
     */
    @Deprecated
    public Message addMessage(Long chatId, Message.MessageType type, String content) {
        CreateMessageRequest request = new CreateMessageRequest(chatId, type, content);
        return createMessage(request);
    }
    
    /**
     * @deprecated Use createUserMessage(Long, String) instead
     */
    @Deprecated
    public Message addUserMessage(Long chatId, String content) {
        return createUserMessage(chatId, content);
    }
    
    /**
     * @deprecated Use createAssistantMessage(Long, String) instead
     */
    @Deprecated
    public Message addAssistantMessage(Long chatId, String content) {
        return createAssistantMessage(chatId, content);
    }
}
