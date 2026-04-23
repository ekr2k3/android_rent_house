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
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.PostViewHolder> {

    private final List<RentalPost> posts = new ArrayList<>();
    private final OnPostClickListener listener;

    public PostAdapter(@NonNull OnPostClickListener listener) {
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
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_post, parent, false);
        return new PostViewHolder(view);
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
        private final TextView textPrice;
        private final TextView textAddress;
        private final TextView textPanoramaTag;
        private final TextView textOwnPostTag;

        PostViewHolder(@NonNull View itemView) {
            super(itemView);
            imageThumb = itemView.findViewById(R.id.imageThumb);
            textTitle = itemView.findViewById(R.id.textTitle);
            textPrice = itemView.findViewById(R.id.textPrice);
            textAddress = itemView.findViewById(R.id.textAddress);
            textPanoramaTag = itemView.findViewById(R.id.textPanoramaTag);
            textOwnPostTag = itemView.findViewById(R.id.textOwnPostTag);
        }

        void bind(RentalPost post) {
            textTitle.setText(post.getTitle());
            textPrice.setText(CurrencyUtils.formatVnd(post.getPrice()));
            String address = post.getDistrict() != null && !post.getDistrict().isEmpty()
                    ? post.getDistrict() + " - " + post.getAddress()
                    : post.getAddress();
            textAddress.setText(address);
            textPanoramaTag.setVisibility(post.getPanorama360Url().isEmpty() ? View.GONE : View.VISIBLE);
            boolean isMine = FirebaseAuth.getInstance().getCurrentUser() != null
                    && FirebaseAuth.getInstance().getCurrentUser().getUid().equals(post.getOwnerId());
            textOwnPostTag.setVisibility(isMine ? View.VISIBLE : View.GONE);
            itemView.setAlpha(isMine ? 0.92f : 1f);
            itemView.setBackgroundColor(isMine ? 0xFFFFF8ED : 0x00000000);

            String imageUrl = post.getThumbnailUrl();
            if ((imageUrl == null || imageUrl.isEmpty()) && post.getImageUrls() != null && !post.getImageUrls().isEmpty()) {
                imageUrl = post.getImageUrls().get(0);
            } else if (imageUrl == null || imageUrl.isEmpty()) {
                imageUrl = post.getPanorama360Url();
            }

            Glide.with(imageThumb.getContext())
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_launcher_background)
                    .centerCrop()
                    .into(imageThumb);

            itemView.setOnClickListener(v -> listener.onPostClick(post));
        }
    }

    public interface OnPostClickListener {
        void onPostClick(@NonNull RentalPost post);
    }
}
