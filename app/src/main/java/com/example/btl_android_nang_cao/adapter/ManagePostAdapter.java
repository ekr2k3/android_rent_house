package com.example.btl_android_nang_cao.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.model.RentalPost;
import com.example.btl_android_nang_cao.util.CurrencyUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class ManagePostAdapter extends RecyclerView.Adapter<ManagePostAdapter.PostViewHolder> {

    private final List<RentalPost> posts = new ArrayList<>();
    private final ActionListener listener;

    public ManagePostAdapter(ActionListener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<RentalPost> newPosts) {
        posts.clear();
        posts.addAll(newPosts);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new PostViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_manage_post, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        holder.bind(posts.get(position));
    }

    @Override
    public int getItemCount() {
        return posts.size();
    }

    class PostViewHolder extends RecyclerView.ViewHolder {

        private final ImageView imageThumb;
        private final TextView textTitle;
        private final TextView textMeta;
        private final TextView textStatus;
        private final MaterialButton btnEdit;
        private final MaterialButton btnToggle;
        private final MaterialButton btnDelete;

        PostViewHolder(@NonNull View itemView) {
            super(itemView);
            imageThumb = itemView.findViewById(R.id.imageThumb);
            textTitle = itemView.findViewById(R.id.textTitle);
            textMeta = itemView.findViewById(R.id.textMeta);
            textStatus = itemView.findViewById(R.id.textStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnToggle = itemView.findViewById(R.id.btnToggle);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        void bind(RentalPost post) {
            textTitle.setText(post.getTitle());
            textMeta.setText(CurrencyUtils.formatVnd(post.getPrice()) + " - " + post.getDistrict());
            textStatus.setText(post.isActive() ? "Đang hiển thị" : "Đang ẩn");
            btnToggle.setText(post.isActive() ? "Ẩn" : "Hiện");

            String imageUrl = post.getThumbnailUrl();
            Glide.with(imageThumb.getContext())
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_launcher_background)
                    .centerCrop()
                    .into(imageThumb);

            itemView.setOnClickListener(v -> listener.onOpen(post));
            btnEdit.setOnClickListener(v -> listener.onEdit(post));
            btnToggle.setOnClickListener(v -> listener.onToggle(post));
            btnDelete.setOnClickListener(v -> listener.onDelete(post));
        }
    }

    public interface ActionListener {
        void onOpen(@NonNull RentalPost post);

        void onEdit(@NonNull RentalPost post);

        void onToggle(@NonNull RentalPost post);

        void onDelete(@NonNull RentalPost post);
    }
}
