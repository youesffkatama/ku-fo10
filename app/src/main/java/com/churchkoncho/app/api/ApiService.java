package com.churchkoncho.app.api;

import com.churchkoncho.app.api.models.*;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.*;
import java.util.Map;

public interface ApiService {

    // ── Auth ──
    @POST("api/auth/register")
    Call<AuthResponse> register(@Body Map<String, String> body);

    @POST("api/auth/login")
    Call<AuthResponse> login(@Body Map<String, String> body);

    @GET("api/auth/me")
    Call<AuthResponse> getProfile();

    @PUT("api/auth/persona")
    Call<AuthResponse> updatePersona(@Body Map<String, String> body);

    @PUT("api/auth/settings")
    Call<AuthResponse> updateSettings(@Body Map<String, Object> body);

    @POST("api/auth/story-seen")
    Call<AuthResponse> markStorySeen();

    // ── Chat ──
    @GET("api/chat")
    Call<ChatListResponse> listChats();

    @POST("api/chat")
    Call<ChatResponse> createChat(@Body Map<String, String> body);

    @GET("api/chat/{id}")
    Call<ChatResponse> getChat(@Path("id") String chatId);

    @POST("api/chat/{id}/messages")
    Call<MessageResponse> addMessage(@Path("id") String chatId, @Body Map<String, Object> body);

    @PUT("api/chat/{id}")
    Call<ChatResponse> updateChat(@Path("id") String chatId, @Body Map<String, String> body);

    @DELETE("api/chat/{id}")
    Call<ChatResponse> deleteChat(@Path("id") String chatId);

    // ── AI ──
    @POST("api/ai/chat")
    Call<AiChatResponse> aiChat(@Body Map<String, Object> body);

    @Streaming
    @POST("api/ai/chat/stream")
    Call<ResponseBody> aiChatStream(@Body Map<String, Object> body);

    @POST("api/ai/explain")
    Call<AiExplainResponse> aiExplain(@Body Map<String, String> body);

    @POST("api/ai/bible-search")
    Call<BibleSearchResponse> bibleSearch(@Body Map<String, String> body);

    @GET("api/ai/bible-books")
    Call<BibleBookResponse> bibleBooks();

    @GET("api/ai/bible-book/{name}")
    Call<BibleBookDetailResponse> bibleBookDetail(@Path("name") String name);
}
