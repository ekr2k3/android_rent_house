package com.example.btl_android_nang_cao.repository;

import androidx.annotation.NonNull;

import com.example.btl_android_nang_cao.model.RentalPost;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PostRepository {

    public static final String COLLECTION_POSTS = "posts";

    private final FirebaseFirestore firestore;

    public PostRepository() {
        firestore = FirebaseFirestore.getInstance();
    }

    public void createPost(@NonNull RentalPost post, @NonNull CreatePostCallback callback) {
        String documentId = firestore.collection(COLLECTION_POSTS).document().getId();
        post.setId(documentId);

        firestore.collection(COLLECTION_POSTS)
                .document(documentId)
                .set(toFirestoreMap(post))
                .addOnSuccessListener(unused -> callback.onSuccess(documentId))
                .addOnFailureListener(e -> callback.onError(e.getMessage() != null ? e.getMessage() : "Không tạo được bài đăng."));
    }

    public void getAllPosts(@NonNull LoadPostsCallback callback) {
        firestore.collection(COLLECTION_POSTS)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<RentalPost> posts = new ArrayList<>();
                    for (int i = 0; i < queryDocumentSnapshots.size(); i++) {
                        RentalPost post = queryDocumentSnapshots.getDocuments().get(i).toObject(RentalPost.class);
                        if (post != null && post.isActive()) {
                            posts.add(post);
                        }
                    }
                    callback.onSuccess(posts);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage() != null ? e.getMessage() : "Không tải được danh sách bài đăng."));
    }

    public void getPostById(@NonNull String id, @NonNull LoadPostCallback callback) {
        firestore.collection(COLLECTION_POSTS)
                .document(id)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    RentalPost post = documentSnapshot.toObject(RentalPost.class);
                    if (post == null) {
                        callback.onError("Không tìm thấy bài đăng.");
                        return;
                    }
                    callback.onSuccess(post);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage() != null ? e.getMessage() : "Không tải được bài đăng."));
    }

    public void getPostsByOwner(@NonNull String ownerId, @NonNull LoadPostsCallback callback) {
        firestore.collection(COLLECTION_POSTS)
                .whereEqualTo("ownerId", ownerId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<RentalPost> posts = new ArrayList<>();
                    for (int i = 0; i < queryDocumentSnapshots.size(); i++) {
                        RentalPost post = queryDocumentSnapshots.getDocuments().get(i).toObject(RentalPost.class);
                        if (post != null) {
                            posts.add(post);
                        }
                    }
                    Collections.sort(posts, (left, right) -> {
                        if (left.getCreatedAt() == null && right.getCreatedAt() == null) {
                            return 0;
                        }
                        if (left.getCreatedAt() == null) {
                            return 1;
                        }
                        if (right.getCreatedAt() == null) {
                            return -1;
                        }
                        return right.getCreatedAt().compareTo(left.getCreatedAt());
                    });
                    callback.onSuccess(posts);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage() != null ? e.getMessage() : "Không tải được bài đăng của bạn."));
    }

    public void updatePost(@NonNull RentalPost post, @NonNull SimpleCallback callback) {
        Map<String, Object> data = toFirestoreMap(post);
        data.put("createdAt", post.getCreatedAt());
        data.put("updatedAt", FieldValue.serverTimestamp());
        firestore.collection(COLLECTION_POSTS)
                .document(post.getId())
                .update(data)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(e.getMessage() != null ? e.getMessage() : "Không cập nhật được bài đăng."));
    }

    public void setPostActive(@NonNull String postId, boolean active, @NonNull SimpleCallback callback) {
        Map<String, Object> data = new HashMap<>();
        data.put("active", active);
        data.put("isActive", active);
        data.put("status", active ? "ACTIVE" : "HIDDEN");
        data.put("updatedAt", FieldValue.serverTimestamp());
        firestore.collection(COLLECTION_POSTS)
                .document(postId)
                .update(data)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(e.getMessage() != null ? e.getMessage() : "Không đổi trạng thái bài đăng."));
    }

    public void softDeletePost(@NonNull String postId, @NonNull String deletedBy, @NonNull SimpleCallback callback) {
        Map<String, Object> data = new HashMap<>();
        data.put("active", false);
        data.put("isActive", false);
        data.put("status", "DELETED");
        data.put("deletedBy", deletedBy);
        data.put("deletedAt", FieldValue.serverTimestamp());
        data.put("updatedAt", FieldValue.serverTimestamp());
        firestore.collection(COLLECTION_POSTS)
                .document(postId)
                .update(data)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(e.getMessage() != null ? e.getMessage() : "Không xóa được bài đăng."));
    }

    @NonNull
    private Map<String, Object> toFirestoreMap(@NonNull RentalPost post) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", post.getId());
        data.put("ownerId", post.getOwnerId());
        data.put("ownerName", post.getOwnerName());
        data.put("ownerPhone", post.getOwnerPhone());
        data.put("title", post.getTitle());
        data.put("price", post.getPrice());
        data.put("area", post.getArea());
        data.put("address", post.getAddress());
        data.put("district", post.getDistrict());
        data.put("description", post.getDescription());
        data.put("postType", post.getPostType());
        data.put("imageUrls", post.getImageUrls());
        data.put("panorama360Url", post.getPanorama360Url());
        data.put("thumbnailUrl", post.getThumbnailUrl());
        data.put("latitude", post.getLatitude());
        data.put("longitude", post.getLongitude());
        data.put("active", post.isActive());
        data.put("isActive", post.isActive());
        data.put("status", post.isActive() ? "ACTIVE" : "HIDDEN");
        data.put("createdAt", FieldValue.serverTimestamp());
        data.put("updatedAt", FieldValue.serverTimestamp());
        return data;
    }

    public interface CreatePostCallback {
        void onSuccess(@NonNull String postId);

        void onError(@NonNull String message);
    }

    public interface LoadPostsCallback {
        void onSuccess(@NonNull List<RentalPost> posts);

        void onError(@NonNull String message);
    }

    public interface LoadPostCallback {
        void onSuccess(@NonNull RentalPost post);

        void onError(@NonNull String message);
    }

    public interface SimpleCallback {
        void onSuccess();

        void onError(@NonNull String message);
    }
}
