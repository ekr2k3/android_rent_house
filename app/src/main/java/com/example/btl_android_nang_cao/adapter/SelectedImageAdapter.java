package com.example.btl_android_nang_cao.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.model.SelectedImage;

import java.util.ArrayList;
import java.util.List;

public class SelectedImageAdapter extends RecyclerView.Adapter<SelectedImageAdapter.SelectedImageViewHolder> {

    private final List<SelectedImage> selectedImages = new ArrayList<>();
    private final OnImageRoleChangedListener listener;

    public SelectedImageAdapter(@NonNull OnImageRoleChangedListener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<SelectedImage> images) {
        selectedImages.clear();
        selectedImages.addAll(images);
        notifyDataSetChanged();
    }

    @NonNull
    public List<SelectedImage> getCurrentItems() {
        return new ArrayList<>(selectedImages);
    }

    public boolean hasPanoramaSelected() {
        for (int i = 0; i < selectedImages.size(); i++) {
            if (selectedImages.get(i).isPanorama()) {
                return true;
            }
        }
        return false;
    }

    public void togglePanorama(int position) {
        boolean shouldSelect = !selectedImages.get(position).isPanorama();
        for (int i = 0; i < selectedImages.size(); i++) {
            selectedImages.get(i).setPanorama(false);
        }
        if (shouldSelect) {
            selectedImages.get(position).setPanorama(true);
        }
        notifyDataSetChanged();
        listener.onSelectionChanged();
    }

    @NonNull
    @Override
    public SelectedImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_selected_image, parent, false);
        return new SelectedImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SelectedImageViewHolder holder, int position) {
        holder.bind(selectedImages.get(position));
    }

    @Override
    public int getItemCount() {
        return selectedImages.size();
    }

    class SelectedImageViewHolder extends RecyclerView.ViewHolder {

        private final ImageView imagePreview;
        private final TextView textName;
        private final CheckBox checkPanorama;

        SelectedImageViewHolder(@NonNull View itemView) {
            super(itemView);
            imagePreview = itemView.findViewById(R.id.imagePreview);
            textName = itemView.findViewById(R.id.textName);
            checkPanorama = itemView.findViewById(R.id.checkPanorama);
        }

        void bind(SelectedImage selectedImage) {
            Context context = imagePreview.getContext();
            Glide.with(context)
                    .load(selectedImage.getUri())
                    .centerCrop()
                    .into(imagePreview);

            textName.setText(selectedImage.getUri().getLastPathSegment());
            checkPanorama.setOnCheckedChangeListener(null);
            checkPanorama.setChecked(selectedImage.isPanorama());
            checkPanorama.setOnClickListener(v -> togglePanorama(getBindingAdapterPosition()));
        }
    }

    public interface OnImageRoleChangedListener {
        void onSelectionChanged();
    }
}
