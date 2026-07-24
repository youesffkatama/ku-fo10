package com.churchkoncho.app.data;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefsManager {
    private static final String PREFS = "church_koncho_prefs";
    private static final String KEY_TOKEN = "jwt_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_THEME = "theme";
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_PERSONA = "persona";
    private static final String KEY_STORY_SEEN = "story_seen";

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static void saveAuth(Context c, String token, String userId, String username, String email) {
        SharedPreferences.Editor e = prefs(c).edit();
        e.putString(KEY_TOKEN, token);
        e.putString(KEY_USER_ID, userId);
        e.putString(KEY_USERNAME, username);
        e.putString(KEY_EMAIL, email);
        e.apply();
    }

    public static String getToken(Context c) { return prefs(c).getString(KEY_TOKEN, null); }
    public static String getUserId(Context c) { return prefs(c).getString(KEY_USER_ID, null); }
    public static String getUsername(Context c) { return prefs(c).getString(KEY_USERNAME, ""); }
    public static String getEmail(Context c) { return prefs(c).getString(KEY_EMAIL, ""); }

    public static boolean isLoggedIn(Context c) {
        String token = getToken(c);
        return token != null && !token.isEmpty();
    }

    public static void logout(Context c) {
        SharedPreferences.Editor e = prefs(c).edit();
        e.remove(KEY_TOKEN);
        e.remove(KEY_USER_ID);
        e.remove(KEY_USERNAME);
        e.remove(KEY_EMAIL);
        e.apply();
    }

    public static void setTheme(Context c, String theme) {
        prefs(c).edit().putString(KEY_THEME, theme).apply();
    }

    public static String getTheme(Context c) {
        return prefs(c).getString(KEY_THEME, "system");
    }

    public static void setLanguage(Context c, String lang) {
        prefs(c).edit().putString(KEY_LANGUAGE, lang).apply();
    }

    public static String getLanguage(Context c) {
        return prefs(c).getString(KEY_LANGUAGE, "en");
    }

    public static void setPersona(Context c, String persona) {
        prefs(c).edit().putString(KEY_PERSONA, persona).apply();
    }

    public static String getPersona(Context c) {
        return prefs(c).getString(KEY_PERSONA, "Father Abraham");
    }

    public static void setStorySeen(Context c, boolean seen) {
        prefs(c).edit().putBoolean(KEY_STORY_SEEN, seen).apply();
    }

    public static boolean isStorySeen(Context c) {
        return prefs(c).getBoolean(KEY_STORY_SEEN, false);
    }
}
