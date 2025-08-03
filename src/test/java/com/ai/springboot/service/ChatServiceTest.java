package com.ai.springboot.service;

import com.ai.springboot.entity.Chat;
import com.ai.springboot.entity.Message;
import com.ai.springboot.repository.ChatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ChatRepository chatRepository;

    @InjectMocks
    private ChatService chatService;

    private Chat testChat;

    @BeforeEach
    void setUp() {
        testChat = new Chat("Teszt chat");
        testChat.setId(1L);
    }

    @Test
    void createChat_ShouldCreateChatWithGivenTitle() {
        // Given
        String title = "Új chat";
        when(chatRepository.save(any(Chat.class))).thenReturn(testChat);

        // When
        Chat result = chatService.createChat(title);

        // Then
        assertNotNull(result);
        verify(chatRepository).save(any(Chat.class));
    }

    @Test
    void createChat_ShouldCreateChatWithDefaultTitle_WhenTitleIsEmpty() {
        // Given
        String title = "";
        when(chatRepository.save(any(Chat.class))).thenReturn(testChat);

        // When
        Chat result = chatService.createChat(title);

        // Then
        assertNotNull(result);
        verify(chatRepository).save(any(Chat.class));
    }

    @Test
    void findChatById_ShouldReturnChat_WhenChatExists() {
        // Given
        Long chatId = 1L;
        when(chatRepository.findById(chatId)).thenReturn(Optional.of(testChat));

        // When
        Optional<Chat> result = chatService.findChatById(chatId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testChat, result.get());
    }

    @Test
    void findChatById_ShouldReturnEmpty_WhenChatDoesNotExist() {
        // Given
        Long chatId = 999L;
        when(chatRepository.findById(chatId)).thenReturn(Optional.empty());

        // When
        Optional<Chat> result = chatService.findChatById(chatId);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void getAllChats_ShouldReturnAllChats() {
        // Given
        List<Chat> expectedChats = Arrays.asList(testChat);
        when(chatRepository.findAllOrderByCreatedAtDesc()).thenReturn(expectedChats);

        // When
        List<Chat> result = chatService.getAllChats();

        // Then
        assertEquals(expectedChats, result);
        verify(chatRepository).findAllOrderByCreatedAtDesc();
    }

    @Test
    void updateChatTitle_ShouldUpdateTitle_WhenChatExists() {
        // Given
        Long chatId = 1L;
        String newTitle = "Frissített cím";
        when(chatRepository.findById(chatId)).thenReturn(Optional.of(testChat));
        when(chatRepository.save(any(Chat.class))).thenReturn(testChat);

        // When
        Chat result = chatService.updateChatTitle(chatId, newTitle);

        // Then
        assertNotNull(result);
        verify(chatRepository).save(testChat);
    }

    @Test
    void updateChatTitle_ShouldThrowException_WhenChatDoesNotExist() {
        // Given
        Long chatId = 999L;
        String newTitle = "Frissített cím";
        when(chatRepository.findById(chatId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> chatService.updateChatTitle(chatId, newTitle));
    }

    @Test
    void deleteChat_ShouldDeleteChat_WhenChatExists() {
        // Given
        Long chatId = 1L;
        when(chatRepository.existsById(chatId)).thenReturn(true);

        // When
        chatService.deleteChat(chatId);

        // Then
        verify(chatRepository).deleteById(chatId);
    }

    @Test
    void deleteChat_ShouldThrowException_WhenChatDoesNotExist() {
        // Given
        Long chatId = 999L;
        when(chatRepository.existsById(chatId)).thenReturn(false);

        // When & Then
        assertThrows(RuntimeException.class, () -> chatService.deleteChat(chatId));
    }

    @Test
    void chatExists_ShouldReturnTrue_WhenChatExists() {
        // Given
        Long chatId = 1L;
        when(chatRepository.existsById(chatId)).thenReturn(true);

        // When
        boolean result = chatService.chatExists(chatId);

        // Then
        assertTrue(result);
    }

    @Test
    void chatExists_ShouldReturnFalse_WhenChatDoesNotExist() {
        // Given
        Long chatId = 999L;
        when(chatRepository.existsById(chatId)).thenReturn(false);

        // When
        boolean result = chatService.chatExists(chatId);

        // Then
        assertFalse(result);
    }
}