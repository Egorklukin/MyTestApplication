package com.messenger.controller;

import com.messenger.dto.ChatDto;
import com.messenger.dto.CreateChatRequest;
import com.messenger.dto.MessageDto;
import com.messenger.dto.SendMessageRequest;
import com.messenger.entity.Chat;
import com.messenger.entity.Message;
import com.messenger.entity.User;
import com.messenger.repository.UserRepository;
import com.messenger.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chats")
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatService chatService;
    private final UserRepository userRepository;

    public ChatController(ChatService chatService, UserRepository userRepository) {
        this.chatService = chatService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<ChatDto> createChat(@RequestBody CreateChatRequest request,
                                              @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Chat chat = chatService.createChat(request, user.getId());
        return ResponseEntity.ok(chatService.convertToDto(chat));
    }

    @GetMapping
    public ResponseEntity<List<ChatDto>> getUserChats(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Chat> chats = chatService.getUserChats(user.getId());
        List<ChatDto> chatDtos = chats.stream()
                .map(chatService::convertToDto)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(chatDtos);
    }

    @GetMapping("/{chatId}")
    public ResponseEntity<ChatDto> getChatById(@PathVariable Long chatId) {
        Chat chat = chatService.getChatById(chatId);
        return ResponseEntity.ok(chatService.convertToDto(chat));
    }

    @GetMapping("/{chatId}/messages")
    public ResponseEntity<List<MessageDto>> getChatMessages(@PathVariable Long chatId) {
        List<Message> messages = chatService.getChatMessages(chatId);
        List<MessageDto> messageDtos = messages.stream()
                .map(chatService::convertMessageToDto)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(messageDtos);
    }

    @PostMapping("/{chatId}/messages")
    public ResponseEntity<MessageDto> sendMessage(@PathVariable Long chatId,
                                                  @RequestBody SendMessageRequest request,
                                                  @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Message message = chatService.sendMessage(chatId, request.getContent(), user.getId());
        return ResponseEntity.ok(chatService.convertMessageToDto(message));
    }
}
