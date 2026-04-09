package com.messenger.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ChatDto {

    private Long id;
    private String name;
    private List<Long> userIds;
    private List<String> usernames;
    private LocalDateTime createdAt;
    private MessageDto lastMessage;

    public ChatDto() {
    }

    public ChatDto(Long id, String name, List<Long> userIds, List<String> usernames, LocalDateTime createdAt, MessageDto lastMessage) {
        this.id = id;
        this.name = name;
        this.userIds = userIds;
        this.usernames = usernames;
        this.createdAt = createdAt;
        this.lastMessage = lastMessage;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<Long> userIds) {
        this.userIds = userIds;
    }

    public List<String> getUsernames() {
        return usernames;
    }

    public void setUsernames(List<String> usernames) {
        this.usernames = usernames;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public MessageDto getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(MessageDto lastMessage) {
        this.lastMessage = lastMessage;
    }
}
