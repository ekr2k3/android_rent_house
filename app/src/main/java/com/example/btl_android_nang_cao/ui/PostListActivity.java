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

import com.example.btl_android_nang_cao.LoginActivity;
import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.adapter.PostAdapter;
import com.example.btl_android_nang_cao.model.RentalPost;
import com.example.btl_android_nang_cao.model.User;
import com.example.btl_android_nang_cao.repository.PostRepository;
import com.example.btl_android_nang_cao.util.IntentKeys;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class PostListActivity extends AppCompatActivity {

    private LinearProgressIndicator progressIndicator;
    private RecyclerView recyclerPosts;
    private TextView textEmpty;
    private TextView textRoleStatus;
    private MaterialButton btnAuthAction;
    private FloatingActionButton fabCreatePost;

    private PostAdapter postAdapter;
    private PostRepository postRepository;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    private boolean currentUserIsLandlord;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_list);

        initViews();
        initDependencies();
        setupRecyclerView();
        setupActions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPosts();
        refreshUserRoleState();
    }

    private void initViews() {
        progressIndicator = findViewById(R.id.progressPosts);
        recyclerPosts = findViewById(R.id.recyclerPosts);
        textEmpty = findViewById(R.id.textEmpty);
        textRoleStatus = findViewById(R.id.textRoleStatus);
        btnAuthAction = findViewById(R.id.btnAuthAction);
        fabCreatePost = findViewById(R.id.fabCreatePost);
    }

    private void initDependencies() {
        postRepository = new PostRepository();
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
    }

    private void setupRecyclerView() {
        postAdapter = new PostAdapter(this::openPostDetail);
        recyclerPosts.setLayoutManager(new LinearLayoutManager(this));
        recyclerPosts.setAdapter(postAdapter);
    }

    private void setupActions() {
        btnAuthAction.setOnClickListener(v -> {
            if (firebaseAuth.getCurrentUser() == null) {
                startActivity(new Intent(PostListActivity.this, LoginActivity.class));
                return;
            }

            firebaseAuth.signOut();
            currentUserIsLandlord = false;
            refreshUserRoleState();
            Toast.makeText(this, "Đã đăng xuất.", Toast.LENGTH_SHORT).show();
        });

        fabCreatePost.setOnClickListener(v -> {
            if (!currentUserIsLandlord) {
                Toast.makeText(this, "Chỉ tài khoản cho thuê mới được đăng bài.", Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(new Intent(PostListActivity.this, CreatePostActivity.class));
        });
    }

    private void loadPosts() {
        showLoading(true);
        postRepository.getAllPosts(new PostRepository.LoadPostsCallback() {
            @Override
            public void onSuccess(@NonNull List<RentalPost> posts) {
                showLoading(false);
                postAdapter.submitList(posts);
                textEmpty.setVisibility(posts.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(@NonNull String message) {
                showLoading(false);
                textEmpty.setVisibility(View.VISIBLE);
                textEmpty.setText(message);
                Toast.makeText(PostListActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void refreshUserRoleState() {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            currentUserIsLandlord = false;
            textRoleStatus.setText("Bạn đang xem danh sách với chế độ khách. Đăng nhập tài khoản cho thuê để đăng bài.");
            btnAuthAction.setText("Đăng nhập");
            fabCreatePost.hide();
            return;
        }

        btnAuthAction.setText("Đăng xuất");
        textRoleStatus.setText("Đang kiểm tra vai trò tài khoản...");

        firestore.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    currentUserIsLandlord = User.ROLE_LANDLORD.equals(documentSnapshot.getString("role"));
                    if (currentUserIsLandlord) {
                        textRoleStatus.setText("Tài khoản cho thuê đã sẵn sàng đăng bài mới.");
                        fabCreatePost.show();
                    } else {
                        textRoleStatus.setText("Tài khoản hiện tại là người đi thuê. Bạn chỉ có thể xem bài đăng.");
                        fabCreatePost.hide();
                    }
                })
                .addOnFailureListener(e -> {
                    currentUserIsLandlord = false;
                    textRoleStatus.setText("Không đọc được vai trò người dùng. Tạm thời chỉ xem bài đăng.");
                    fabCreatePost.hide();
                });
    }

    private void openPostDetail(@NonNull RentalPost post) {
        Intent intent = new Intent(this, PostDetailActivity.class);
        intent.putExtra(IntentKeys.EXTRA_POST_ID, post.getId());
        startActivity(intent);
    }

    private void showLoading(boolean isLoading) {
        progressIndicator.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }
}
