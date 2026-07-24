package com.churchkoncho.app.api.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MessageResponse {
    private String id;

    @SerializedName("chat_id")
    private String chatId;

    private String role;
    private String content;
    private List<String> sources;
    private String mode;
    private String timestamp;

    public String getId() { return id; }
    public String getChatId() { return chatId; }
    public String getRole() { return role; }
    public String getContent() { return content; }
    public List<String> getSources() { return sources; }
    public String getMode() { return mode; }
    public String getTimestamp() { return timestamp; }
}
