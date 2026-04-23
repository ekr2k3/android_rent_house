package com.example.btl_android_nang_cao.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.model.User;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.UserViewHolder> {

    private final List<User> users = new ArrayList<>();
    private final ActionListener listener;

    public AdminUserAdapter(ActionListener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<User> newUsers) {
        users.clear();
        users.addAll(newUsers);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new UserViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_user, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        holder.bind(users.get(position));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    class UserViewHolder extends RecyclerView.ViewHolder {

        private final TextView textName;
        private final TextView textRole;
        private final MaterialButton btnBanToggle;

        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textName);
            textRole = itemView.findViewById(R.id.textRole);
            btnBanToggle = itemView.findViewById(R.id.btnBanToggle);
        }

        void bind(User user) {
            textName.setText(user.getFullName() + " - " + user.getEmail());
            textRole.setText(user.getRole() + (user.isBanned() ? " - Bị khóa" : ""));
            btnBanToggle.setText(user.isBanned() ? "Mở khóa" : "Khóa");
            btnBanToggle.setOnClickListener(v -> listener.onToggleBan(user));
        }
    }

    public interface ActionListener {
        void onToggleBan(@NonNull User user);
    }
}
