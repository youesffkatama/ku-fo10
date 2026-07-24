package com.churchkoncho.app;

import android.content.Context;
import android.text.SpannableStringBuilder;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.churchkoncho.app.api.models.Chat;
import com.churchkoncho.app.util.MarkdownUtils;

public class ChatAdapter extends ListAdapter<Chat.Message, ChatAdapter.MsgViewHolder> {

    private static final DiffUtil.ItemCallback<Chat.Message> DIFF = new DiffUtil.ItemCallback<Chat.Message>() {
        @Override
        public boolean areItemsTheSame(@NonNull Chat.Message a, @NonNull Chat.Message b) {
            return a == b;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Chat.Message a, @NonNull Chat.Message b) {
            return a.getRole().equals(b.getRole())
                    && (a.getContent() == null ? b.getContent() == null : a.getContent().equals(b.getContent()));
        }

        @Override
        public Object getChangePayload(@NonNull Chat.Message oldItem, @NonNull Chat.Message newItem) {
            return Boolean.TRUE;
        }
    };

    public ChatAdapter() {
        super(DIFF);
    }

    @Override
    public int getItemViewType(int position) {
        return "user".equals(getItem(position).getRole()) ? 0 : 1;
    }

    @NonNull
    @Override
    public MsgViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = viewType == 0 ? R.layout.item_message_user : R.layout.item_message_ai;
        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new MsgViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MsgViewHolder holder, int position) {
        Chat.Message msg = getItem(position);
        Context ctx = holder.itemView.getContext();
        String content = msg.getContent();

        if ("...".equals(content)) {
            holder.tvContent.setText(ctx.getString(R.string.typing));
            holder.tvContent.setAlpha(0.5f);
        } else if ("user".equals(msg.getRole())) {
            holder.tvContent.setText(content);
            holder.tvContent.setAlpha(1.0f);
        } else {
            SpannableStringBuilder rendered = MarkdownUtils.render(
                    content,
                    ContextCompat.getColor(ctx, R.color.msg_ai_text),
                    ContextCompat.getColor(ctx, R.color.accent_gold),
                    ContextCompat.getColor(ctx, R.color.accent_green));
            holder.tvContent.setText(rendered);
            holder.tvContent.setAlpha(1.0f);
        }
    }

    public void updateMessages(java.util.List<Chat.Message> newMessages) {
        submitList(new java.util.ArrayList<>(newMessages));
    }

    public void appendMessage(Chat.Message msg) {
        java.util.List<Chat.Message> current = getCurrentList();
        java.util.List<Chat.Message> updated = new java.util.ArrayList<>(current);
        updated.add(msg);
        submitList(updated);
    }

    public void updateLastMessage(String text) {
        java.util.List<Chat.Message> current = getCurrentList();
        if (!current.isEmpty()) {
            java.util.List<Chat.Message> updated = new java.util.ArrayList<>(current);
            Chat.Message last = updated.get(updated.size() - 1);
            if ("assistant".equals(last.getRole())) {
                last.setContent(text);
                submitList(updated);
            }
        }
    }

    public void removeLastIfTyping() {
        java.util.List<Chat.Message> current = getCurrentList();
        if (!current.isEmpty()) {
            Chat.Message last = current.get(current.size() - 1);
            if ("...".equals(last.getContent())) {
                java.util.List<Chat.Message> updated = new java.util.ArrayList<>(current);
                updated.remove(updated.size() - 1);
                submitList(updated);
            }
        }
    }

    static class MsgViewHolder extends RecyclerView.ViewHolder {
        TextView tvContent;
        MsgViewHolder(View itemView) {
            super(itemView);
            tvContent = itemView.findViewById(R.id.tv_content);
        }
    }
}
