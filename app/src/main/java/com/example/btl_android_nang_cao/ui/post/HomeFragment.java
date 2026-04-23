package com.example.btl_android_nang_cao.ui.post;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.adapter.PostAdapter;
import com.example.btl_android_nang_cao.model.RentalPost;
import com.example.btl_android_nang_cao.model.User;
import com.example.btl_android_nang_cao.repository.PostRepository;
import com.example.btl_android_nang_cao.ui.CreatePostActivity;
import com.example.btl_android_nang_cao.ui.FilterBottomSheet;
import com.example.btl_android_nang_cao.ui.PostDetailActivity;
import com.example.btl_android_nang_cao.util.IntentKeys;
import com.example.btl_android_nang_cao.util.RoleUiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private final PostRepository postRepository = new PostRepository();
    private final List<RentalPost> allPosts = new ArrayList<>();

    private PostAdapter postAdapter;
    private LinearProgressIndicator progress;
    private TextView textEmpty;
    private TextInputEditText edtSearch;
    private FloatingActionButton fabCreatePost;

    private double minPrice = -1;
    private double maxPrice = -1;
    private double minArea = -1;
    private double maxArea = -1;
    private String district = "";
    private String postType = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        progress = view.findViewById(R.id.progressHome);
        textEmpty = view.findViewById(R.id.textEmpty);
        edtSearch = view.findViewById(R.id.edtSearch);
        fabCreatePost = view.findViewById(R.id.fabCreatePost);
        MaterialButton btnFilter = view.findViewById(R.id.btnFilter);
        MaterialButton btnReset = view.findViewById(R.id.btnReset);
        RecyclerView recyclerPosts = view.findViewById(R.id.recyclerPosts);

        postAdapter = new PostAdapter(this::openDetail);
        recyclerPosts.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerPosts.setAdapter(postAdapter);

        btnFilter.setOnClickListener(v -> openFilter());
        btnReset.setOnClickListener(v -> resetFilter());
        fabCreatePost.setOnClickListener(v -> startActivity(new Intent(requireContext(), CreatePostActivity.class)));
        edtSearch.setOnEditorActionListener((v, actionId, event) -> {
            applyFilter();
            return false;
        });

        refreshRoleUi();
        loadPosts();
    }

    private void refreshRoleUi() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            fabCreatePost.hide();
            return;
        }
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener(snapshot -> {
                    String role = snapshot.getString("role");
                    boolean landlord = User.ROLE_LANDLORD.equals(role);
                    if (role == null || role.isEmpty()) {
                        role = User.ROLE_TENANT;
                    }
                    RoleUiUtils.applyRoleBackground(requireView(), role);
                    if (landlord) {
                        fabCreatePost.show();
                    } else {
                        fabCreatePost.hide();
                    }
                });
    }

    private void loadPosts() {
        progress.setVisibility(View.VISIBLE);
        postRepository.getAllPosts(new PostRepository.LoadPostsCallback() {
            @Override
            public void onSuccess(@NonNull List<RentalPost> posts) {
                progress.setVisibility(View.GONE);
                allPosts.clear();
                allPosts.addAll(posts);
                applyFilter();
            }

            @Override
            public void onError(@NonNull String message) {
                progress.setVisibility(View.GONE);
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void openFilter() {
        FilterBottomSheet sheet = FilterBottomSheet.newInstance(minPrice, maxPrice, minArea, maxArea, district, postType);
        sheet.setListener(filter -> {
            minPrice = filter.minPrice;
            maxPrice = filter.maxPrice;
            minArea = filter.minArea;
            maxArea = filter.maxArea;
            district = filter.district;
            postType = filter.postType;
            applyFilter();
        });
        sheet.show(getParentFragmentManager(), "FilterBottomSheet");
    }

    private void resetFilter() {
        minPrice = -1;
        maxPrice = -1;
        minArea = -1;
        maxArea = -1;
        district = "";
        postType = "";
        edtSearch.setText("");
        applyFilter();
    }

    private void applyFilter() {
        String keyword = edtSearch.getText() == null ? "" : edtSearch.getText().toString().trim().toLowerCase();
        List<RentalPost> filtered = new ArrayList<>();
        for (RentalPost post : allPosts) {
            if (!post.isActive()) {
                continue;
            }
            if (!keyword.isEmpty() && !safe(post.getTitle()).toLowerCase().contains(keyword)
                    && !safe(post.getAddress()).toLowerCase().contains(keyword)) {
                continue;
            }
            if (minPrice >= 0 && post.getPrice() < minPrice) {
                continue;
            }
            if (maxPrice >= 0 && post.getPrice() > maxPrice) {
                continue;
            }
            if (minArea >= 0 && post.getArea() < minArea) {
                continue;
            }
            if (maxArea >= 0 && post.getArea() > maxArea) {
                continue;
            }
            if (!district.isEmpty() && !safe(post.getDistrict()).toLowerCase().contains(district.toLowerCase())) {
                continue;
            }
            if (!postType.isEmpty() && !postType.equals(post.getPostType())) {
                continue;
            }
            filtered.add(post);
        }
        postAdapter.submitList(filtered);
        textEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openDetail(@NonNull RentalPost post) {
        Intent intent = new Intent(requireContext(), PostDetailActivity.class);
        intent.putExtra(IntentKeys.EXTRA_POST_ID, post.getId());
        startActivity(intent);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
