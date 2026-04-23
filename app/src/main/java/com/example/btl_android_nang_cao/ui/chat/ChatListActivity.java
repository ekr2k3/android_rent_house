package com.example.btl_android_nang_cao.ui.chat;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.adapter.ConversationAdapter;
import com.example.btl_android_nang_cao.model.Conversation;
import com.example.btl_android_nang_cao.model.User;
import com.example.btl_android_nang_cao.repository.ChatRepository;
import com.example.btl_android_nang_cao.util.RoleUiUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

public class ChatListActivity extends AppCompatActivity {

    private final ChatRepository chatRepository = new ChatRepository();
    private ConversationAdapter adapter;
    private TextView textEmpty;
    private ListenerRegistration registration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);

        textEmpty = findViewById(R.id.textEmpty);
        RecyclerView recyclerChats = findViewById(R.id.recyclerChats);

        String currentUid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : "";
        adapter = new ConversationAdapter(currentUid, this::openChat);
        recyclerChats.setLayoutManager(new LinearLayoutManager(this));
        recyclerChats.setAdapter(adapter);
        applyRoleBackground();
    }

    @Override
    protected void onStart() {
        super.onStart();
        listenChats();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (registration != null) {
            registration.remove();
        }
    }

    private void listenChats() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            finish();
            return;
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        registration = chatRepository.listenConversations(uid, new ChatRepository.ConversationsCallback() {
            @Override
            public void onSuccess(@NonNull List<Conversation> conversations) {
                adapter.submitList(conversations);
                textEmpty.setVisibility(conversations.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(@NonNull String message) {
                Toast.makeText(ChatListActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void openChat(@NonNull Conversation conversation) {
        Intent intent = new Intent(this, ChatDetailActivity.class);
        intent.putExtra("conversationId", conversation.getId());
        intent.putExtra("receiverId", getOtherParticipant(conversation));
        startActivity(intent);
    }

    private String getOtherParticipant(Conversation conversation) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        return uid.equals(conversation.getLandlordId()) ? conversation.getTenantId() : conversation.getLandlordId();
    }

    private void applyRoleBackground() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            return;
        }
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener(snapshot -> {
                    String role = snapshot.getString("role");
                    if (role == null || role.isEmpty()) {
                        role = User.ROLE_TENANT;
                    }
                    RoleUiUtils.applyRoleBackground(findViewById(android.R.id.content), role);
                });
    }
}
