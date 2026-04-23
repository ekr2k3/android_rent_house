package com.example.btl_android_nang_cao.repository;

import androidx.annotation.NonNull;

import com.example.btl_android_nang_cao.model.User;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserRepository {

    public static final String COLLECTION_USERS = "users";

    private final FirebaseFirestore firestore = FirebaseFirestore.getInstance();

    public void getUser(@NonNull String uid, @NonNull UserCallback callback) {
        firestore.collection(COLLECTION_USERS)
                .document(uid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    User user = snapshot.toObject(User.class);
                    if (user == null) {
                        callback.onError("Không tìm thấy người dùng.");
                        return;
                    }
                    callback.onSuccess(user);
                })
                .addOnFailureListener(e -> callback.onError(messageOf(e)));
    }

    public void getAllUsers(@NonNull UsersCallback callback) {
        firestore.collection(COLLECTION_USERS)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<User> users = new ArrayList<>();
                    for (int i = 0; i < snapshot.size(); i++) {
                        User user = snapshot.getDocuments().get(i).toObject(User.class);
                        if (user != null) {
                            users.add(user);
                        }
                    }
                    callback.onSuccess(users);
                })
                .addOnFailureListener(e -> callback.onError(messageOf(e)));
    }

    public void setBanned(@NonNull String uid, boolean banned, @NonNull SimpleCallback callback) {
        Map<String, Object> data = new HashMap<>();
        data.put("isBanned", banned);
        data.put("banned", banned);
        data.put("updatedAt", FieldValue.serverTimestamp());
        firestore.collection(COLLECTION_USERS)
                .document(uid)
                .update(data)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(messageOf(e)));
    }

    private String messageOf(Exception e) {
        return e.getMessage() != null ? e.getMessage() : "Loi Firestore.";
    }

    public interface UserCallback {
        void onSuccess(@NonNull User user);

        void onError(@NonNull String message);
    }

    public interface UsersCallback {
        void onSuccess(@NonNull List<User> users);

        void onError(@NonNull String message);
    }

    public interface SimpleCallback {
        void onSuccess();

        void onError(@NonNull String message);
    }
}
