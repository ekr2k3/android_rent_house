package com.example.btl_android_nang_cao.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.adapter.PostAdapter;
import com.example.btl_android_nang_cao.model.RentalPost;
import com.example.btl_android_nang_cao.repository.PostRepository;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class NearbyFragment extends Fragment {

    private final PostRepository postRepository = new PostRepository();
    private PostAdapter adapter;
    private TextView textStatus;
    private FusedLocationProviderClient fusedLocationClient;

    private final ActivityResultLauncher<String> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    loadNearbyPosts();
                } else {
                    textStatus.setText("Cần quyền vị trí để tìm phòng quanh đây.");
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_nearby, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        textStatus = view.findViewById(R.id.textStatus);
        MaterialButton btnFindNearby = view.findViewById(R.id.btnFindNearby);
        RecyclerView recyclerNearby = view.findViewById(R.id.recyclerNearby);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        adapter = new PostAdapter(post -> {
            android.content.Intent intent = new android.content.Intent(requireContext(), PostDetailActivity.class);
            intent.putExtra(com.example.btl_android_nang_cao.util.IntentKeys.EXTRA_POST_ID, post.getId());
            startActivity(intent);
        });
        recyclerNearby.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerNearby.setAdapter(adapter);

        btnFindNearby.setOnClickListener(v -> checkLocationPermission());
    }

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            loadNearbyPosts();
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void loadNearbyPosts() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        textStatus.setText("Đang lấy vị trí...");
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location == null) {
                        textStatus.setText("Chưa lấy được vị trí. Hãy bật GPS và thử lại.");
                        return;
                    }
                    loadPostsSortedByDistance(location);
                })
                .addOnFailureListener(e -> Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void loadPostsSortedByDistance(Location currentLocation) {
        textStatus.setText("Đang tìm phòng quanh đây...");
        postRepository.getAllPosts(new PostRepository.LoadPostsCallback() {
            @Override
            public void onSuccess(@NonNull List<RentalPost> posts) {
                List<RentalPost> withLocation = new ArrayList<>();
                for (RentalPost post : posts) {
                    if (post.isActive() && post.getLatitude() != 0 && post.getLongitude() != 0) {
                        withLocation.add(post);
                    }
                }
                withLocation.sort(Comparator.comparingDouble(post -> distanceTo(currentLocation, post)));
                adapter.submitList(withLocation);
                textStatus.setText(withLocation.isEmpty() ? "Chưa có bài đăng có tọa độ." : "Sắp xếp theo khoảng cách gần nhất.");
            }

            @Override
            public void onError(@NonNull String message) {
                textStatus.setText(message);
            }
        });
    }

    private double distanceTo(Location currentLocation, RentalPost post) {
        float[] result = new float[1];
        Location.distanceBetween(currentLocation.getLatitude(), currentLocation.getLongitude(), post.getLatitude(), post.getLongitude(), result);
        return result[0];
    }
}
