package com.example.btl_android_nang_cao.repository;

import androidx.annotation.NonNull;

import com.example.btl_android_nang_cao.model.Conversation;
import com.example.btl_android_nang_cao.model.Message;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatRepository {

    public static final String COLLECTION_CONVERSATIONS = "conversations";
    public static final String SUB_MESSAGES = "messages";

    private final FirebaseFirestore firestore = FirebaseFirestore.getInstance();

    public ListenerRegistration listenConversations(@NonNull String uid, @NonNull ConversationsCallback callback) {
        return firestore.collection(COLLECTION_CONVERSATIONS)
                .whereArrayContains("participants", uid)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        callback.onError(error.getMessage() != null ? error.getMessage() : "Không tải được chat.");
                        return;
                    }
                    List<Conversation> conversations = new ArrayList<>();
                    if (snapshot != null) {
                        for (int i = 0; i < snapshot.size(); i++) {
                            Conversation conversation = snapshot.getDocuments().get(i).toObject(Conversation.class);
                            if (conversation != null) {
                                conversations.add(conversation);
                            }
                        }
                    }
                    Collections.sort(conversations, (left, right) -> {
                        if (left.getLastMessageAt() == null && right.getLastMessageAt() == null) {
                            return 0;
                        }
                        if (left.getLastMessageAt() == null) {
                            return 1;
                        }
                        if (right.getLastMessageAt() == null) {
                            return -1;
                        }
                        return right.getLastMessageAt().compareTo(left.getLastMessageAt());
                    });
                    callback.onSuccess(conversations);
                });
    }

    public ListenerRegistration listenMessages(@NonNull String conversationId, @NonNull MessagesCallback callback) {
        return firestore.collection(COLLECTION_CONVERSATIONS)
                .document(conversationId)
                .collection(SUB_MESSAGES)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        callback.onError(error.getMessage() != null ? error.getMessage() : "Không tải được tin nhắn.");
                        return;
                    }
                    List<Message> messages = new ArrayList<>();
                    if (snapshot != null) {
                        for (int i = 0; i < snapshot.size(); i++) {
                            Message message = snapshot.getDocuments().get(i).toObject(Message.class);
                            if (message != null) {
                                messages.add(message);
                            }
                        }
                    }
                    Collections.sort(messages, (left, right) -> {
                        if (left.getCreatedAt() == null && right.getCreatedAt() == null) {
                            return 0;
                        }
                        if (left.getCreatedAt() == null) {
                            return 1;
                        }
                        if (right.getCreatedAt() == null) {
                            return -1;
                        }
                        return left.getCreatedAt().compareTo(right.getCreatedAt());
                    });
                    callback.onSuccess(messages);
                });
    }

    public void startConversation(@NonNull Conversation conversation, @NonNull ConversationIdCallback callback) {
        DocumentReference ref = firestore.collection(COLLECTION_CONVERSATIONS).document();
        conversation.setId(ref.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("id", conversation.getId());
        data.put("postId", conversation.getPostId());
        data.put("postTitle", conversation.getPostTitle());
        data.put("postThumbnailUrl", conversation.getPostThumbnailUrl());
        data.put("landlordId", conversation.getLandlordId());
        data.put("landlordName", conversation.getLandlordName());
        data.put("tenantId", conversation.getTenantId());
        data.put("tenantName", conversation.getTenantName());
        data.put("participants", Arrays.asList(conversation.getLandlordId(), conversation.getTenantId()));
        data.put("lastMessage", "");
        data.put("lastMessageAt", FieldValue.serverTimestamp());
        data.put("createdAt", FieldValue.serverTimestamp());
        data.put("updatedAt", FieldValue.serverTimestamp());
        data.put("blocked", false);
        data.put("isBlocked", false);

        ref.set(data)
                .addOnSuccessListener(unused -> callback.onSuccess(ref.getId()))
                .addOnFailureListener(e -> callback.onError(e.getMessage() != null ? e.getMessage() : "Không tạo được chat."));
    }

    public void sendMessage(@NonNull String conversationId,
                            @NonNull String senderId,
                            @NonNull String receiverId,
                            @NonNull String text,
                            @NonNull UserRepository.SimpleCallback callback) {
        DocumentReference messageRef = firestore.collection(COLLECTION_CONVERSATIONS)
                .document(conversationId)
                .collection(SUB_MESSAGES)
                .document();

        Map<String, Object> message = new HashMap<>();
        message.put("id", messageRef.getId());
        message.put("conversationId", conversationId);
        message.put("senderId", senderId);
        message.put("receiverId", receiverId);
        message.put("text", text);
        message.put("type", "TEXT");
        message.put("createdAt", FieldValue.serverTimestamp());
        message.put("seen", false);
        message.put("seenAt", null);

        firestore.runBatch(batch -> {
                    batch.set(messageRef, message);
                    batch.update(firestore.collection(COLLECTION_CONVERSATIONS).document(conversationId),
                            "lastMessage", text,
                            "lastMessageAt", FieldValue.serverTimestamp(),
                            "updatedAt", FieldValue.serverTimestamp());
                })
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(e.getMessage() != null ? e.getMessage() : "Không gửi được tin nhắn."));
    }

    public interface ConversationsCallback {
        void onSuccess(@NonNull List<Conversation> conversations);

        void onError(@NonNull String message);
    }

    public interface MessagesCallback {
        void onSuccess(@NonNull List<Message> messages);

        void onError(@NonNull String message);
    }

    public interface ConversationIdCallback {
        void onSuccess(@NonNull String conversationId);

        void onError(@NonNull String message);
    }
}
