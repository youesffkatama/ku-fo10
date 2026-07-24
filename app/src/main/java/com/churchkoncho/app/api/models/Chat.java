package com.churchkoncho.app.api.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Chat {
    private String id;

    @SerializedName("user_id")
    private String userId;

    private String title;
    private List<Message> messages;
    private String createdAt;
    private String updatedAt;

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getTitle() { return title; }
    public List<Message> getMessages() { return messages; }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }

    public static class Message {
        private String role;
        private String content;
        private List<String> sources;
        private String timestamp;

        public String getRole() { return role; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public List<String> getSources() { return sources; }
        public String getTimestamp() { return timestamp; }

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}
