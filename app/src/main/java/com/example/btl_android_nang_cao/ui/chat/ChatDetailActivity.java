package com.example.btl_android_nang_cao.ui.chat;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.adapter.MessageAdapter;
import com.example.btl_android_nang_cao.model.Message;
import com.example.btl_android_nang_cao.repository.ChatRepository;
import com.example.btl_android_nang_cao.repository.UserRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

public class ChatDetailActivity extends AppCompatActivity {

    private final ChatRepository chatRepository = new ChatRepository();
    private MessageAdapter adapter;
    private ListenerRegistration registration;
    private TextInputEditText edtMessage;
    private String conversationId;
    private String receiverId;
    private String currentUid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_detail);

        conversationId = getIntent().getStringExtra("conversationId");
        receiverId = getIntent().getStringExtra("receiverId");
        currentUid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : "";

        if (TextUtils.isEmpty(conversationId) || TextUtils.isEmpty(receiverId) || TextUtils.isEmpty(currentUid)) {
            finish();
            return;
        }

        edtMessage = findViewById(R.id.edtMessage);
        MaterialButton btnSend = findViewById(R.id.btnSend);
        RecyclerView recyclerMessages = findViewById(R.id.recyclerMessages);

        adapter = new MessageAdapter(currentUid);
        recyclerMessages.setLayoutManager(new LinearLayoutManager(this));
        recyclerMessages.setAdapter(adapter);

        btnSend.setOnClickListener(v -> sendMessage());
    }

    @Override
    protected void onStart() {
        super.onStart();
        registration = chatRepository.listenMessages(conversationId, new ChatRepository.MessagesCallback() {
            @Override
            public void onSuccess(@NonNull List<Message> messages) {
                adapter.submitList(messages);
            }

            @Override
            public void onError(@NonNull String message) {
                Toast.makeText(ChatDetailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (registration != null) {
            registration.remove();
        }
    }

    private void sendMessage() {
        String text = edtMessage.getText() == null ? "" : edtMessage.getText().toString().trim();
        if (text.isEmpty()) {
            return;
        }
        chatRepository.sendMessage(conversationId, currentUid, receiverId, text, new UserRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                edtMessage.setText("");
            }

            @Override
            public void onError(@NonNull String message) {
                Toast.makeText(ChatDetailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
