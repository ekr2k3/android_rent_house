package com.example.btl_android_nang_cao.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.btl_android_nang_cao.LoginActivity;
import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.WelcomeActivity;
import com.example.btl_android_nang_cao.model.User;
import com.example.btl_android_nang_cao.util.RoleUiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TextView textName = view.findViewById(R.id.textName);
        TextView textEmail = view.findViewById(R.id.textEmail);
        TextView textRole = view.findViewById(R.id.textRole);
        MaterialButton btnMyPosts = view.findViewById(R.id.btnMyPosts);
        MaterialButton btnLogin = view.findViewById(R.id.btnLogin);
        MaterialButton btnLogout = view.findViewById(R.id.btnLogout);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            textName.setText("Khách");
            textEmail.setText("Chưa đăng nhập");
            textRole.setText("Vai trò: Khách");
            btnMyPosts.setVisibility(View.GONE);
            btnLogout.setVisibility(View.GONE);
            btnLogin.setVisibility(View.VISIBLE);
            btnLogin.setOnClickListener(v -> startActivity(new Intent(requireContext(), LoginActivity.class)));
            return;
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener(snapshot -> {
                    textName.setText(snapshot.getString("fullName"));
                    textEmail.setText(snapshot.getString("email"));
                    String role = snapshot.getString("role");
                    if (role == null || role.isEmpty()) {
                        role = User.ROLE_TENANT;
                    }
                    textRole.setText("Vai trò: " + role);
                    btnMyPosts.setVisibility(User.ROLE_LANDLORD.equals(role) ? View.VISIBLE : View.GONE);
                    RoleUiUtils.applyRoleBackground(view, role);
                });

        btnMyPosts.setOnClickListener(v -> startActivity(new Intent(requireContext(), MyPostsActivity.class)));
        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(requireContext(), WelcomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
