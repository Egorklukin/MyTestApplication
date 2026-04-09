package com.messenger.dto;

public class CreateChatRequest {

    private String name;
    private Long[] userIds;

    public CreateChatRequest() {
    }

    public CreateChatRequest(String name, Long[] userIds) {
        this.name = name;
        this.userIds = userIds;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long[] getUserIds() {
        return userIds;
    }

    public void setUserIds(Long[] userIds) {
        this.userIds = userIds;
    }
}
