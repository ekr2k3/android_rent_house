package com.example.btl_android_nang_cao.ui.admin;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.adapter.AdminUserAdapter;
import com.example.btl_android_nang_cao.model.User;
import com.example.btl_android_nang_cao.repository.UserRepository;

import java.util.List;

public class AdminUserManagementActivity extends AppCompatActivity {

    private final UserRepository userRepository = new UserRepository();
    private AdminUserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_user_management);

        RecyclerView recyclerUsers = findViewById(R.id.recyclerUsers);
        adapter = new AdminUserAdapter(user -> userRepository.setBanned(user.getUid(), !user.isBanned(), new UserRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                loadUsers();
            }

            @Override
            public void onError(@NonNull String message) {
                Toast.makeText(AdminUserManagementActivity.this, message, Toast.LENGTH_LONG).show();
            }
        }));
        recyclerUsers.setLayoutManager(new LinearLayoutManager(this));
        recyclerUsers.setAdapter(adapter);
        loadUsers();
    }

    private void loadUsers() {
        userRepository.getAllUsers(new UserRepository.UsersCallback() {
            @Override
            public void onSuccess(@NonNull List<User> users) {
                adapter.submitList(users);
            }

            @Override
            public void onError(@NonNull String message) {
                Toast.makeText(AdminUserManagementActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
