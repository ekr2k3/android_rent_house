package com.example.btl_android_nang_cao.ui;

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
import com.example.btl_android_nang_cao.adapter.ManagePostAdapter;
import com.example.btl_android_nang_cao.model.RentalPost;
import com.example.btl_android_nang_cao.repository.PostRepository;
import com.example.btl_android_nang_cao.util.IntentKeys;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

public class MyPostsActivity extends AppCompatActivity {

    private final PostRepository postRepository = new PostRepository();
    private ManagePostAdapter adapter;
    private TextView textEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_posts);

        textEmpty = findViewById(R.id.textEmpty);
        RecyclerView recyclerPosts = findViewById(R.id.recyclerPosts);

        adapter = new ManagePostAdapter(new ManagePostAdapter.ActionListener() {
            @Override
            public void onOpen(@NonNull RentalPost post) {
                openDetail(post);
            }

            @Override
            public void onEdit(@NonNull RentalPost post) {
                Intent intent = new Intent(MyPostsActivity.this, EditPostActivity.class);
                intent.putExtra(IntentKeys.EXTRA_POST_ID, post.getId());
                startActivity(intent);
            }

            @Override
            public void onToggle(@NonNull RentalPost post) {
                togglePost(post);
            }

            @Override
            public void onDelete(@NonNull RentalPost post) {
                deletePost(post);
            }
        });

        recyclerPosts.setLayoutManager(new LinearLayoutManager(this));
        recyclerPosts.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPosts();
    }

    private void loadPosts() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            finish();
            return;
        }
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        postRepository.getPostsByOwner(uid, new PostRepository.LoadPostsCallback() {
            @Override
            public void onSuccess(@NonNull List<RentalPost> posts) {
                adapter.submitList(posts);
                textEmpty.setVisibility(posts.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(@NonNull String message) {
                Toast.makeText(MyPostsActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void openDetail(@NonNull RentalPost post) {
        Intent intent = new Intent(this, PostDetailActivity.class);
        intent.putExtra(IntentKeys.EXTRA_POST_ID, post.getId());
        startActivity(intent);
    }

    private void togglePost(@NonNull RentalPost post) {
        postRepository.setPostActive(post.getId(), !post.isActive(), new PostRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                loadPosts();
            }

            @Override
            public void onError(@NonNull String message) {
                Toast.makeText(MyPostsActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void deletePost(@NonNull RentalPost post) {
        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : "";
        postRepository.softDeletePost(post.getId(), uid, new PostRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                loadPosts();
            }

            @Override
            public void onError(@NonNull String message) {
                Toast.makeText(MyPostsActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
