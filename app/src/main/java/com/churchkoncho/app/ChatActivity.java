package com.churchkoncho.app;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.churchkoncho.app.api.RetrofitClient;
import com.churchkoncho.app.api.models.*;
import com.churchkoncho.app.data.PrefsManager;
import com.churchkoncho.app.databinding.ActivityChatBinding;
import com.churchkoncho.app.util.MarkdownUtils;
import com.churchkoncho.app.util.NetworkUtils;
import okhttp3.ResponseBody;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatActivity extends AppCompatActivity {
    private ActivityChatBinding binding;
    private ChatAdapter adapter;
    private String chatId = null;
    private Call<ResponseBody> streamCall;
    private Thread streamThread;
    private volatile boolean isStreaming = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ChurchKonchoApp.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adapter = new ChatAdapter();
        LinearLayoutManager lm = new LinearLayoutManager(this);
        lm.setStackFromEnd(true);
        binding.rvMessages.setLayoutManager(lm);
        binding.rvMessages.setAdapter(adapter);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnSend.setOnClickListener(v -> sendMessage());
        binding.btnNewChat.setOnClickListener(v -> startNewChat());

        binding.etMessage.setOnEditorActionListener((v, id, event) -> {
            if (id == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });

        String intentChatId = getIntent().getStringExtra("chat_id");
        String intentChatTitle = getIntent().getStringExtra("chat_title");
        boolean newChat = getIntent().getBooleanExtra("new_chat", false);

        if (intentChatId != null) {
            loadChat(intentChatId);
        } else if (!newChat) {
            loadRecentChat();
        } else {
            showEmpty();
        }
    }

    @Override
    protected void onDestroy() {
        isStreaming = false;
        if (streamCall != null) streamCall.cancel();
        if (streamThread != null) streamThread.interrupt();
        super.onDestroy();
    }

    private void loadRecentChat() {
        if (!NetworkUtils.isOnline(this)) {
            showEmpty();
            return;
        }
        binding.shimmerLayout.setVisibility(View.VISIBLE);
        binding.shimmerLayout.startShimmer();
        binding.emptyView.setVisibility(View.GONE);
        binding.rvMessages.setVisibility(View.GONE);

        RetrofitClient.getApi(this).listChats().enqueue(new Callback<ChatListResponse>() {
            @Override
            public void onResponse(Call<ChatListResponse> call, Response<ChatListResponse> response) {
                if (isFinishing()) return;
                if (response.isSuccessful() && response.body() != null
                        && response.body().getChats() != null && !response.body().getChats().isEmpty()) {
                    loadChat(response.body().getChats().get(0).getId());
                } else {
                    hideShimmer();
                    showEmpty();
                }
            }

            @Override
            public void onFailure(Call<ChatListResponse> call, Throwable t) {
                if (isFinishing()) return;
                hideShimmer();
                showEmpty();
            }
        });
    }

    private void loadChat(String id) {
        chatId = id;
        if (!NetworkUtils.isOnline(this)) return;

        binding.shimmerLayout.setVisibility(View.VISIBLE);
        binding.shimmerLayout.startShimmer();
        binding.emptyView.setVisibility(View.GONE);

        RetrofitClient.getApi(this).getChat(id).enqueue(new Callback<ChatResponse>() {
            @Override
            public void onResponse(Call<ChatResponse> call, Response<ChatResponse> response) {
                if (isFinishing()) return;
                hideShimmer();
                if (response.isSuccessful() && response.body() != null
                        && response.body().getChat() != null
                        && response.body().getChat().getMessages() != null
                        && !response.body().getChat().getMessages().isEmpty()) {
                    adapter.updateMessages(response.body().getChat().getMessages());
                    binding.rvMessages.scrollToPosition(adapter.getItemCount() - 1);
                    showMessages();
                } else {
                    showEmpty();
                }
            }

            @Override
            public void onFailure(Call<ChatResponse> call, Throwable t) {
                if (isFinishing()) return;
                hideShimmer();
                showEmpty();
            }
        });
    }

    private void hideShimmer() {
        binding.shimmerLayout.stopShimmer();
        binding.shimmerLayout.setVisibility(View.GONE);
    }

    private void startNewChat() {
        chatId = null;
        adapter.updateMessages(new ArrayList<>());
        showEmpty();
        binding.etMessage.setText("");
        binding.etMessage.requestFocus();
    }

    private void showEmpty() {
        binding.emptyView.setVisibility(View.VISIBLE);
        binding.rvMessages.setVisibility(View.GONE);
    }

    private void showMessages() {
        binding.emptyView.setVisibility(View.GONE);
        binding.rvMessages.setVisibility(View.VISIBLE);
    }

    private void sendMessage() {
        String text = binding.etMessage.getText().toString().trim();
        if (text.isEmpty() || isStreaming) return;

        if (!NetworkUtils.isOnline(this)) {
            com.churchkoncho.app.util.SessionUtils.showToast(this, getString(R.string.error_network));
            return;
        }

        adapter.appendMessage(new Chat.Message("user", text));
        binding.rvMessages.scrollToPosition(adapter.getItemCount() - 1);
        binding.etMessage.setText("");
        showMessages();

        if (chatId == null) {
            createChatAndSend(text);
        } else {
            addUserMessageAndStream(text);
        }
    }

    private void createChatAndSend(String text) {
        Map<String, String> body = new HashMap<>();
        body.put("title", text.length() > 50 ? text.substring(0, 50) + "..." : text);
        body.put("mode", "ask");

        RetrofitClient.getApi(this).createChat(body).enqueue(new Callback<ChatResponse>() {
            @Override
            public void onResponse(Call<ChatResponse> call, Response<ChatResponse> response) {
                if (isFinishing()) return;
                if (response.isSuccessful() && response.body() != null
                        && response.body().getChat() != null) {
                    chatId = response.body().getChat().getId();
                    streamMessage(text);
                } else {
                    removeTypingAndAddError();
                }
            }

            @Override
            public void onFailure(Call<ChatResponse> call, Throwable t) {
                if (isFinishing()) return;
                removeTypingAndAddError();
            }
        });
    }

    private void addUserMessageAndStream(String text) {
        Map<String, Object> body = new HashMap<>();
        body.put("role", "user");
        body.put("content", text);
        body.put("mode", "ask");

        RetrofitClient.getApi(this).addMessage(chatId, body).enqueue(new Callback<MessageResponse>() {
            @Override
            public void onResponse(Call<MessageResponse> call, Response<MessageResponse> response) {
                if (isFinishing()) return;
                streamMessage(text);
            }

            @Override
            public void onFailure(Call<MessageResponse> call, Throwable t) {
                if (isFinishing()) return;
                removeTypingAndAddError();
            }
        });
    }


    private void streamMessage(String text) {
        setLoading(true);
        isStreaming = true;

        Map<String, Object> body = new HashMap<>();
        body.put("message", text);
        if (chatId != null) body.put("chat_id", chatId);
        body.put("mode", "ask");

        streamCall = RetrofitClient.getApi(this).aiChatStream(body);
        streamCall.enqueue(new retrofit2.Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (isFinishing()) {
                    safeClose(response);
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    streamThread = new Thread(() -> {
                        StringBuilder content = new StringBuilder();
                        try {
                            BufferedReader reader = new BufferedReader(
                                    new InputStreamReader(response.body().byteStream()));
                            String line;
                            while ((line = reader.readLine()) != null && isStreaming) {
                                if (line.startsWith("data: ")) {
                                    String json = line.substring(6).trim();
                                    if ("[DONE]".equals(json)) break;
                                    if (json.isEmpty()) continue;
                                    try {
                                        org.json.JSONObject obj = new org.json.JSONObject(json);
                                        String type = obj.optString("type", "");
                                        if ("chunk".equals(type)) {
                                            content.append(obj.optString("content", ""));
                                            final String snapshot = content.toString();
                                            runOnUiThread(() -> {
                                                if (!isFinishing()) {
                                                    binding.rvMessages.post(() -> {
                                                        adapter.updateLastMessage(snapshot);
                                                        binding.rvMessages.scrollToPosition(adapter.getItemCount() - 1);
                                                    });
                                                }
                                            });
                                        } else if ("done".equals(type)) {
                                            break;
                                        }
                                    } catch (Exception ignored) {}
                                }
                            }
                            reader.close();
                            final int len = content.length();
                            runOnUiThread(() -> {
                                if (!isFinishing()) {
                                    isStreaming = false;
                                    setLoading(false);
                                    if (len == 0) removeTypingAndAddError();
                                }
                            });
                        } catch (Exception e) {
                            runOnUiThread(() -> {
                                if (!isFinishing()) {
                                    isStreaming = false;
                                    setLoading(false);
                                    if (content.length() == 0) removeTypingAndAddError();
                                }
                            });
                        }
                    });
                    streamThread.start();
                } else {
                    isStreaming = false;
                    setLoading(false);
                    removeTypingAndAddError();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                if (isFinishing() || call.isCanceled()) return;
                isStreaming = false;
                setLoading(false);
                removeTypingAndAddError();
            }
        });
    }

    private void safeClose(Response<ResponseBody> response) {
        try { response.body().close(); } catch (Exception ignored) {}
    }

    private void removeTypingAndAddError() {
        adapter.removeLastIfTyping();
        adapter.appendMessage(new Chat.Message("assistant", getString(R.string.error_chat_failed)));
        binding.rvMessages.scrollToPosition(adapter.getItemCount() - 1);
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnSend.setEnabled(!loading);
        binding.etMessage.setEnabled(!loading);
        if (loading) {
            adapter.appendMessage(new Chat.Message("assistant", "..."));
            binding.rvMessages.scrollToPosition(adapter.getItemCount() - 1);
        }
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
