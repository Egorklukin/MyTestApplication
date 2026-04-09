package com.messenger.dto;

public class SendMessageRequest {

    private String content;
    private Long chatId;

    public SendMessageRequest() {
    }

    public SendMessageRequest(String content, Long chatId) {
        this.content = content;
        this.chatId = chatId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getChatId() {
        return chatId;
    }

    public void setChatId(Long chatId) {
        this.chatId = chatId;
    }
}
