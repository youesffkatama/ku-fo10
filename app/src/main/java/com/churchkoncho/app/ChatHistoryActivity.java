package com.churchkoncho.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.*;
import com.churchkoncho.app.api.RetrofitClient;
import com.churchkoncho.app.api.models.*;
import com.churchkoncho.app.data.PrefsManager;
import com.churchkoncho.app.databinding.ActivityChatHistoryBinding;
import com.churchkoncho.app.util.NetworkUtils;
import com.churchkoncho.app.util.SessionUtils;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.*;

public class ChatHistoryActivity extends AppCompatActivity {
    private ActivityChatHistoryBinding binding;
    private Call<ChatListResponse> listCall;
    private Call<ChatResponse> deleteCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ChurchKonchoApp.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityChatHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.rvChats.setLayoutManager(new LinearLayoutManager(this));
        binding.btnBack.setOnClickListener(v -> finish());

        binding.swipeRefresh.setColorSchemeColors(
                ContextCompat.getColor(this, R.color.accent_gold));
        binding.swipeRefresh.setOnRefreshListener(() -> loadChats());

        loadChats();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadChats();
    }

    @Override
    protected void onDestroy() {
        if (listCall != null) listCall.cancel();
        if (deleteCall != null) deleteCall.cancel();
        super.onDestroy();
    }

    private void loadChats() {
        if (!NetworkUtils.isOnline(this)) {
            binding.emptyView.setVisibility(View.VISIBLE);
            binding.rvChats.setVisibility(View.GONE);
            binding.progressBar.setVisibility(View.GONE);
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.emptyView.setVisibility(View.GONE);

        listCall = RetrofitClient.getApi(this).listChats();
        listCall.enqueue(new Callback<ChatListResponse>() {
            @Override
            public void onResponse(Call<ChatListResponse> call, Response<ChatListResponse> response) {
                if (isFinishing()) return;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null
                        && response.body().getChats() != null && !response.body().getChats().isEmpty()) {
                    List<Chat> chats = response.body().getChats();
                    binding.rvChats.setAdapter(new ChatHistoryAdapter(chats, chat -> {
                        Intent intent = new Intent(ChatHistoryActivity.this, ChatActivity.class);
                        intent.putExtra("chat_id", chat.getId());
                        intent.putExtra("chat_title", chat.getTitle());
                        startActivity(intent);
                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    }, chat -> showDeleteDialog(chat)));
                    binding.rvChats.setVisibility(View.VISIBLE);
                    binding.emptyView.setVisibility(View.GONE);
                } else {
                    binding.rvChats.setVisibility(View.GONE);
                    binding.emptyView.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<ChatListResponse> call, Throwable t) {
                if (isFinishing()) return;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                binding.emptyView.setVisibility(View.VISIBLE);
            }
        });
    }

    private void showDeleteDialog(Chat chat) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_chat)
                .setMessage(getString(R.string.delete_chat_confirm, chat.getTitle()))
                .setPositiveButton(R.string.delete, (d, w) -> deleteChat(chat.getId()))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteChat(String chatId) {
        deleteCall = RetrofitClient.getApi(this).deleteChat(chatId);
        deleteCall.enqueue(new Callback<ChatResponse>() {
            @Override
            public void onResponse(Call<ChatResponse> call, Response<ChatResponse> response) {
                if (isFinishing()) return;
                SessionUtils.showToast(ChatHistoryActivity.this, getString(R.string.chat_deleted));
                loadChats();
            }

            @Override
            public void onFailure(Call<ChatResponse> call, Throwable t) {
                if (isFinishing()) return;
                SessionUtils.showToast(ChatHistoryActivity.this, getString(R.string.delete_failed));
            }
        });
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    static class ChatHistoryAdapter extends RecyclerView.Adapter<ChatHistoryAdapter.ViewHolder> {
        private final List<Chat> chats;
        private final OnChatClickListener clickListener;
        private final OnChatLongClickListener longClickListener;

        interface OnChatClickListener { void onClick(Chat chat); }
        interface OnChatLongClickListener { void onLongClick(Chat chat); }

        ChatHistoryAdapter(List<Chat> chats, OnChatClickListener click, OnChatLongClickListener longClick) {
            this.chats = chats;
            this.clickListener = click;
            this.longClickListener = longClick;
        }

        @Override
        public ViewHolder onCreateViewHolder(@NonNull android.view.ViewGroup parent, int viewType) {
            View view = android.view.LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_chat_history, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Chat chat = chats.get(position);
            holder.tvTitle.setText(chat.getTitle() != null ? chat.getTitle() : "Chat");
            int msgCount = chat.getMessages() != null ? chat.getMessages().size() : 0;
            holder.tvSubtitle.setText(holder.itemView.getContext().getString(R.string.messages_count, msgCount));

            String timeAgo = getTimeAgo(chat.getUpdatedAt());
            holder.tvTime.setText(timeAgo);

            holder.itemView.setOnClickListener(v -> clickListener.onClick(chat));
            holder.itemView.setOnLongClickListener(v -> {
                longClickListener.onLongClick(chat);
                return true;
            });
        }

        @Override
        public int getItemCount() { return chats.size(); }

        private String getTimeAgo(String dateStr) {
            if (dateStr == null) return "";
            try {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US);
                java.util.Date date = sdf.parse(dateStr);
                if (date == null) return "";
                long diff = System.currentTimeMillis() - date.getTime();
                long mins = diff / 60000;
                if (mins < 1) return "now";
                if (mins < 60) return mins + "m";
                long hours = mins / 60;
                if (hours < 24) return hours + "h";
                long days = hours / 24;
                if (days < 7) return days + "d";
                return new java.text.SimpleDateFormat("MMM d", java.util.Locale.US).format(date);
            } catch (Exception e) {
                return "";
            }
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvSubtitle, tvTime;
            ViewHolder(View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tv_chat_title);
                tvSubtitle = itemView.findViewById(R.id.tv_chat_subtitle);
                tvTime = itemView.findViewById(R.id.tv_chat_time);
            }
        }
    }
}
