package com.example.btl_android_nang_cao.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.model.RentalPost;
import com.example.btl_android_nang_cao.repository.PostRepository;
import com.example.btl_android_nang_cao.util.IntentKeys;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class EditPostActivity extends AppCompatActivity {

    private final PostRepository postRepository = new PostRepository();

    private TextInputLayout layoutTitle;
    private TextInputLayout layoutPrice;
    private TextInputLayout layoutArea;
    private TextInputEditText edtTitle;
    private TextInputEditText edtPrice;
    private TextInputEditText edtArea;
    private TextInputEditText edtAddress;
    private TextInputEditText edtDistrict;
    private TextInputEditText edtDescription;
    private RentalPost currentPost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_post);

        layoutTitle = findViewById(R.id.layoutTitle);
        layoutPrice = findViewById(R.id.layoutPrice);
        layoutArea = findViewById(R.id.layoutArea);
        edtTitle = findViewById(R.id.edtTitle);
        edtPrice = findViewById(R.id.edtPrice);
        edtArea = findViewById(R.id.edtArea);
        edtAddress = findViewById(R.id.edtAddress);
        edtDistrict = findViewById(R.id.edtDistrict);
        edtDescription = findViewById(R.id.edtDescription);
        MaterialButton btnSave = findViewById(R.id.btnSave);

        String postId = getIntent().getStringExtra(IntentKeys.EXTRA_POST_ID);
        if (TextUtils.isEmpty(postId)) {
            finish();
            return;
        }

        btnSave.setOnClickListener(v -> savePost());
        loadPost(postId);
    }

    private void loadPost(String postId) {
        postRepository.getPostById(postId, new PostRepository.LoadPostCallback() {
            @Override
            public void onSuccess(@NonNull RentalPost post) {
                currentPost = post;
                edtTitle.setText(post.getTitle());
                edtPrice.setText(String.valueOf(post.getPrice()));
                edtArea.setText(String.valueOf(post.getArea()));
                edtAddress.setText(post.getAddress());
                edtDistrict.setText(post.getDistrict());
                edtDescription.setText(post.getDescription());
            }

            @Override
            public void onError(@NonNull String message) {
                Toast.makeText(EditPostActivity.this, message, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void savePost() {
        if (currentPost == null) {
            return;
        }

        layoutTitle.setError(null);
        layoutPrice.setError(null);
        layoutArea.setError(null);

        String title = textOf(edtTitle);
        String price = textOf(edtPrice);
        String area = textOf(edtArea);
        if (title.isEmpty()) {
            layoutTitle.setError("Nhập tiêu đề.");
            return;
        }
        if (price.isEmpty()) {
            layoutPrice.setError("Nhập giá.");
            return;
        }
        if (area.isEmpty()) {
            layoutArea.setError("Nhập diện tích.");
            return;
        }

        currentPost.setTitle(title);
        currentPost.setPrice(Double.parseDouble(price));
        currentPost.setArea(Double.parseDouble(area));
        currentPost.setAddress(textOf(edtAddress));
        currentPost.setDistrict(textOf(edtDistrict));
        currentPost.setDescription(textOf(edtDescription));

        postRepository.updatePost(currentPost, new PostRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(EditPostActivity.this, "Đã lưu bài đăng.", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(@NonNull String message) {
                Toast.makeText(EditPostActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private String textOf(TextInputEditText editText) {
        Editable editable = editText.getText();
        return editable == null ? "" : editable.toString().trim();
    }
}
