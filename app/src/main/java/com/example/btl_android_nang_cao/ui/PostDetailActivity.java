package com.example.btl_android_nang_cao.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.adapter.PostImageAdapter;
import com.example.btl_android_nang_cao.model.Conversation;
import com.example.btl_android_nang_cao.model.RentalPost;
import com.example.btl_android_nang_cao.repository.ChatRepository;
import com.example.btl_android_nang_cao.repository.PostRepository;
import com.example.btl_android_nang_cao.repository.UserRepository;
import com.example.btl_android_nang_cao.util.CurrencyUtils;
import com.example.btl_android_nang_cao.util.IntentKeys;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;

import java.text.DateFormat;
import java.util.List;
import java.util.Locale;

public class PostDetailActivity extends AppCompatActivity {

    private LinearProgressIndicator progressDetail;
    private RecyclerView recyclerImages;
    private TextView textTitle;
    private TextView textPrice;
    private TextView textAddress;
    private TextView textArea;
    private TextView textPostMeta;
    private TextView textOwnPostNotice;
    private TextView textDescription;
    private TextView textCreatedAt;
    private TextView textOwnerId;
    private TextView textNoImages;
    private TextView textPanoramaStatus;
    private MaterialButton btnViewPanorama;
    private MaterialButton btnChat;

    private PostRepository postRepository;
    private ChatRepository chatRepository;
    private UserRepository userRepository;
    private PostImageAdapter postImageAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_detail);

        initViews();
        setupImageList();

        postRepository = new PostRepository();
        chatRepository = new ChatRepository();
        userRepository = new UserRepository();

        String postId = getIntent().getStringExtra(IntentKeys.EXTRA_POST_ID);
        if (TextUtils.isEmpty(postId)) {
            Toast.makeText(this, "Thiếu mã bài đăng.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        loadPost(postId);
    }

    private void initViews() {
        progressDetail = findViewById(R.id.progressDetail);
        recyclerImages = findViewById(R.id.recyclerImages);
        textTitle = findViewById(R.id.textTitle);
        textPrice = findViewById(R.id.textPrice);
        textAddress = findViewById(R.id.textAddress);
        textArea = findViewById(R.id.textArea);
        textPostMeta = findViewById(R.id.textPostMeta);
        textOwnPostNotice = findViewById(R.id.textOwnPostNotice);
        textDescription = findViewById(R.id.textDescription);
        textCreatedAt = findViewById(R.id.textCreatedAt);
        textOwnerId = findViewById(R.id.textOwnerId);
        textNoImages = findViewById(R.id.textNoImages);
        textPanoramaStatus = findViewById(R.id.textPanoramaStatus);
        btnViewPanorama = findViewById(R.id.btnViewPanorama);
        btnChat = findViewById(R.id.btnChat);
    }

    private void setupImageList() {
        postImageAdapter = new PostImageAdapter();
        recyclerImages.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerImages.setAdapter(postImageAdapter);
    }

    private void loadPost(@NonNull String postId) {
        progressDetail.setVisibility(View.VISIBLE);
        postRepository.getPostById(postId, new PostRepository.LoadPostCallback() {
            @Override
            public void onSuccess(@NonNull RentalPost post) {
                progressDetail.setVisibility(View.GONE);
                bindPost(post);
            }

            @Override
            public void onError(@NonNull String message) {
                progressDetail.setVisibility(View.GONE);
                Toast.makeText(PostDetailActivity.this, message, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void bindPost(@NonNull RentalPost post) {
        textTitle.setText(post.getTitle());
        textPrice.setText(CurrencyUtils.formatVnd(post.getPrice()));
        textAddress.setText(post.getAddress());
        textArea.setText(post.getArea() + " m²");
        String postTypeLabel = "ROOMMATE".equals(post.getPostType()) ? "Tìm người ở ghép" : "Cho thuê";
        textPostMeta.setText(postTypeLabel + " - " + safeText(post.getDistrict()));
        textDescription.setText(post.getDescription());
        textCreatedAt.setText(formatDate(post.getCreatedAt()));
        String ownerText = TextUtils.isEmpty(post.getOwnerName()) ? post.getOwnerId() : post.getOwnerName();
        textOwnerId.setText(TextUtils.isEmpty(ownerText) ? "Không có thông tin người đăng" : "Người đăng: " + ownerText);

        boolean isMine = FirebaseAuth.getInstance().getCurrentUser() != null
                && FirebaseAuth.getInstance().getCurrentUser().getUid().equals(post.getOwnerId());
        textOwnPostNotice.setVisibility(isMine ? View.VISIBLE : View.GONE);
        btnChat.setVisibility(isMine ? View.GONE : View.VISIBLE);

        List<String> regularImages = post.getImageUrls();
        postImageAdapter.submitList(regularImages);
        textNoImages.setVisibility(regularImages == null || regularImages.isEmpty() ? View.VISIBLE : View.GONE);

        if (TextUtils.isEmpty(post.getPanorama360Url())) {
            textPanoramaStatus.setText("Bài này chưa có ảnh 360. Khi đăng bài, hãy tick 'Ảnh 360' ở một ảnh đã chọn.");
            btnViewPanorama.setEnabled(false);
            btnViewPanorama.setAlpha(0.55f);
            btnViewPanorama.setText("Chưa có ảnh 360");
            btnViewPanorama.setOnClickListener(v ->
                    Toast.makeText(this, "Bài đăng này chưa có panorama360Url.", Toast.LENGTH_SHORT).show());
        } else {
            textPanoramaStatus.setText("Có ảnh 360. Bấm nút bên dưới để xem bằng cảm biến hoặc vuốt tay.");
            btnViewPanorama.setEnabled(true);
            btnViewPanorama.setAlpha(1f);
            btnViewPanorama.setText("Xem ảnh 360");
            btnViewPanorama.setOnClickListener(v -> {
                Intent intent = new Intent(PostDetailActivity.this, PanoramaViewerActivity.class);
                intent.putExtra(IntentKeys.EXTRA_PANORAMA_URL, post.getPanorama360Url());
                startActivity(intent);
            });
        }

        btnChat.setOnClickListener(v -> startChat(post));
    }

    private void startChat(@NonNull RentalPost post) {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "Đăng nhập để nhắn tin.", Toast.LENGTH_SHORT).show();
            return;
        }
        String currentUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        if (currentUid.equals(post.getOwnerId())) {
            Toast.makeText(this, "Đây là bài đăng của bạn.", Toast.LENGTH_SHORT).show();
            return;
        }

        userRepository.getUser(currentUid, new UserRepository.UserCallback() {
            @Override
            public void onSuccess(@NonNull com.example.btl_android_nang_cao.model.User user) {
                createConversation(post, currentUid, safeUserName(user.getFullName(), user.getEmail()));
            }

            @Override
            public void onError(@NonNull String message) {
                String fallbackName = FirebaseAuth.getInstance().getCurrentUser() != null
                        ? FirebaseAuth.getInstance().getCurrentUser().getEmail()
                        : currentUid;
                createConversation(post, currentUid, fallbackName);
            }
        });
    }

    private void createConversation(@NonNull RentalPost post, @NonNull String currentUid, @NonNull String tenantName) {
        Conversation conversation = new Conversation();
        conversation.setPostId(post.getId());
        conversation.setPostTitle(post.getTitle());
        conversation.setPostThumbnailUrl(post.getThumbnailUrl());
        conversation.setLandlordId(post.getOwnerId());
        conversation.setLandlordName(safeUserName(post.getOwnerName(), post.getOwnerPhone()));
        conversation.setTenantId(currentUid);
        conversation.setTenantName(tenantName);

        chatRepository.startConversation(conversation, new ChatRepository.ConversationIdCallback() {
            @Override
            public void onSuccess(@NonNull String conversationId) {
                Intent intent = new Intent(PostDetailActivity.this, com.example.btl_android_nang_cao.ui.chat.ChatDetailActivity.class);
                intent.putExtra("conversationId", conversationId);
                intent.putExtra("receiverId", post.getOwnerId());
                startActivity(intent);
            }

            @Override
            public void onError(@NonNull String message) {
                Toast.makeText(PostDetailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    @NonNull
    private String safeUserName(String name, String fallback) {
        if (!TextUtils.isEmpty(name)) {
            return name;
        }
        return TextUtils.isEmpty(fallback) ? "Người dùng" : fallback;
    }

    @NonNull
    private String formatDate(com.google.firebase.Timestamp timestamp) {
        if (timestamp == null) {
            return "Chưa có thời gian đăng";
        }
        return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, new Locale("vi", "VN"))
                .format(timestamp.toDate());
    }

    @NonNull
    private String safeText(String value) {
        return TextUtils.isEmpty(value) ? "Chưa cập nhật" : value;
    }
}
