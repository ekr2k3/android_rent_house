package com.example.btl_android_nang_cao.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.adapter.ManagePostAdapter;
import com.example.btl_android_nang_cao.model.RentalPost;
import com.example.btl_android_nang_cao.repository.PostRepository;
import com.example.btl_android_nang_cao.ui.EditPostActivity;
import com.example.btl_android_nang_cao.ui.PostDetailActivity;
import com.example.btl_android_nang_cao.util.IntentKeys;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

public class AdminPostManagementActivity extends AppCompatActivity {

    private final PostRepository postRepository = new PostRepository();
    private ManagePostAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_post_management);

        RecyclerView recyclerPosts = findViewById(R.id.recyclerPosts);
        adapter = new ManagePostAdapter(new ManagePostAdapter.ActionListener() {
            @Override
            public void onOpen(@NonNull RentalPost post) {
                Intent intent = new Intent(AdminPostManagementActivity.this, PostDetailActivity.class);
                intent.putExtra(IntentKeys.EXTRA_POST_ID, post.getId());
                startActivity(intent);
            }

            @Override
            public void onEdit(@NonNull RentalPost post) {
                Intent intent = new Intent(AdminPostManagementActivity.this, EditPostActivity.class);
                intent.putExtra(IntentKeys.EXTRA_POST_ID, post.getId());
                startActivity(intent);
            }

            @Override
            public void onToggle(@NonNull RentalPost post) {
                postRepository.setPostActive(post.getId(), !post.isActive(), simpleReloadCallback());
            }

            @Override
            public void onDelete(@NonNull RentalPost post) {
                String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                        ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                        : "admin";
                postRepository.softDeletePost(post.getId(), uid, simpleReloadCallback());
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
        postRepository.getAllPosts(new PostRepository.LoadPostsCallback() {
            @Override
            public void onSuccess(@NonNull List<RentalPost> posts) {
                adapter.submitList(posts);
            }

            @Override
            public void onError(@NonNull String message) {
                Toast.makeText(AdminPostManagementActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private PostRepository.SimpleCallback simpleReloadCallback() {
        return new PostRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                loadPosts();
            }

            @Override
            public void onError(@NonNull String message) {
                Toast.makeText(AdminPostManagementActivity.this, message, Toast.LENGTH_LONG).show();
            }
        };
    }
}
