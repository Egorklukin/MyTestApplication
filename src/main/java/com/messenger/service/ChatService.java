package com.messenger.service;

import com.messenger.dto.ChatDto;
import com.messenger.dto.CreateChatRequest;
import com.messenger.dto.MessageDto;
import com.messenger.entity.Chat;
import com.messenger.entity.Message;
import com.messenger.entity.User;
import com.messenger.repository.ChatRepository;
import com.messenger.repository.MessageRepository;
import com.messenger.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final ChatRepository chatRepository;
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;

    public ChatService(ChatRepository chatRepository, UserRepository userRepository, MessageRepository messageRepository) {
        this.chatRepository = chatRepository;
        this.userRepository = userRepository;
        this.messageRepository = messageRepository;
    }

    public Chat createChat(CreateChatRequest request, Long creatorId) {
        Chat chat = new Chat();
        chat.setName(request.getName());

        List<User> users = new ArrayList<>();
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new RuntimeException("Creator not found"));
        users.add(creator);

        for (Long userId : request.getUserIds()) {
            if (!userId.equals(creatorId)) {
                User user = userRepository.findById(userId)
                        .orElseThrow(() -> new RuntimeException("User not found: " + userId));
                users.add(user);
            }
        }

        chat.setUsers(users);
        return chatRepository.save(chat);
    }

    public List<Chat> getUserChats(Long userId) {
        return chatRepository.findByUsersId(userId);
    }

    public Chat getChatById(Long chatId) {
        return chatRepository.findById(chatId)
                .orElseThrow(() -> new RuntimeException("Chat not found"));
    }

    public Message sendMessage(Long chatId, String content, Long senderId) {
        Chat chat = getChatById(chatId);
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        Message message = new Message();
        message.setContent(content);
        message.setChat(chat);
        message.setSender(sender);
        message.setRead(false);

        chat.setUpdatedAt(LocalDateTime.now());
        chatRepository.save(chat);

        return messageRepository.save(message);
    }

    public List<Message> getChatMessages(Long chatId) {
        return messageRepository.findByChatIdOrderByCreatedAtAsc(chatId);
    }

    public ChatDto convertToDto(Chat chat) {
        List<Long> userIds = chat.getUsers().stream()
                .map(User::getId)
                .collect(Collectors.toList());
        List<String> usernames = chat.getUsers().stream()
                .map(User::getUsername)
                .collect(Collectors.toList());

        MessageDto lastMessage = null;
        if (!chat.getMessages().isEmpty()) {
            Message msg = chat.getMessages().get(chat.getMessages().size() - 1);
            lastMessage = new MessageDto(
                    msg.getId(),
                    msg.getContent(),
                    msg.getSender().getId(),
                    msg.getSender().getUsername(),
                    msg.getChat().getId(),
                    msg.getCreatedAt(),
                    msg.isRead()
            );
        }

        return new ChatDto(
                chat.getId(),
                chat.getName(),
                userIds,
                usernames,
                chat.getCreatedAt(),
                lastMessage
        );
    }

    public MessageDto convertMessageToDto(Message message) {
        return new MessageDto(
                message.getId(),
                message.getContent(),
                message.getSender().getId(),
                message.getSender().getUsername(),
                message.getChat().getId(),
                message.getCreatedAt(),
                message.isRead()
        );
    }
}
