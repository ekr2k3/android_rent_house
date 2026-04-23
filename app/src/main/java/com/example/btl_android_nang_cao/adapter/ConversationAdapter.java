package com.example.btl_android_nang_cao.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.model.Conversation;

import java.util.ArrayList;
import java.util.List;

public class ConversationAdapter extends RecyclerView.Adapter<ConversationAdapter.ConversationViewHolder> {

    private final List<Conversation> conversations = new ArrayList<>();
    private final String currentUid;
    private final OnConversationClickListener listener;

    public ConversationAdapter(@NonNull String currentUid, @NonNull OnConversationClickListener listener) {
        this.currentUid = currentUid;
        this.listener = listener;
    }

    public void submitList(@NonNull List<Conversation> newConversations) {
        conversations.clear();
        conversations.addAll(newConversations);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ConversationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ConversationViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_conversation, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ConversationViewHolder holder, int position) {
        holder.bind(conversations.get(position));
    }

    @Override
    public int getItemCount() {
        return conversations.size();
    }

    class ConversationViewHolder extends RecyclerView.ViewHolder {

        private final TextView textTitle;
        private final TextView textLastMessage;

        ConversationViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.textTitle);
            textLastMessage = itemView.findViewById(R.id.textLastMessage);
        }

        void bind(Conversation conversation) {
            textTitle.setText(resolveOtherUserName(conversation));
            textLastMessage.setText(resolvePreviewText(conversation));
            itemView.setOnClickListener(v -> listener.onClick(conversation));
        }

        @NonNull
        private String resolveOtherUserName(@NonNull Conversation conversation) {
            boolean currentUserIsLandlord = currentUid.equals(conversation.getLandlordId());
            String name = currentUserIsLandlord ? conversation.getTenantName() : conversation.getLandlordName();
            if (name == null || name.trim().isEmpty()) {
                name = currentUserIsLandlord ? conversation.getTenantId() : conversation.getLandlordId();
            }
            return name == null || name.trim().isEmpty() ? "Người dùng" : name;
        }

        @NonNull
        private String resolvePreviewText(@NonNull Conversation conversation) {
            String lastMessage = conversation.getLastMessage();
            if (lastMessage == null || lastMessage.trim().isEmpty()) {
                lastMessage = "Chưa có tin nhắn";
            }
            String postTitle = conversation.getPostTitle();
            if (postTitle == null || postTitle.trim().isEmpty()) {
                return lastMessage;
            }
            return "Tin: " + postTitle + " • " + lastMessage;
        }
    }

    public interface OnConversationClickListener {
        void onClick(@NonNull Conversation conversation);
    }
}
