package com.churchkoncho.app.api.models;

import com.google.gson.annotations.SerializedName;

public class User {
    private String id;
    private String username;
    private String email;

    @SerializedName("story_seen")
    private boolean storySeen;

    private Persona persona;
    private Settings settings;
    private String createdAt;
    private String updatedAt;

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public boolean isStorySeen() { return storySeen; }
    public Persona getPersona() { return persona; }
    public Settings getSettings() { return settings; }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }

    public static class Persona {
        private String name;
        private String tone;

        public String getName() { return name; }
        public String getTone() { return tone; }
    }

    public static class Settings {
        private String theme;
        private String language;
        private String exportFormat;

        public String getTheme() { return theme; }
        public String getLanguage() { return language; }
        public String getExportFormat() { return exportFormat; }
    }
}
