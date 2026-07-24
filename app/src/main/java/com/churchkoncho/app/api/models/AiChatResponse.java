package com.churchkoncho.app.api.models;

import java.util.List;

public class AiChatResponse {
    private String response;
    private String mode;
    private String chatId;
    private List<String> sources;

    public String getResponse() { return response; }
    public String getMode() { return mode; }
    public String getChatId() { return chatId; }
    public List<String> getSources() { return sources; }
}
