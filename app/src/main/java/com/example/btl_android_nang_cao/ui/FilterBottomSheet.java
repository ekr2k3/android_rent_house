package com.example.btl_android_nang_cao.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.btl_android_nang_cao.R;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class FilterBottomSheet extends BottomSheetDialogFragment {

    private FilterListener listener;

    public static FilterBottomSheet newInstance(double minPrice, double maxPrice, double minArea, double maxArea, String district, String postType) {
        Bundle args = new Bundle();
        args.putDouble("minPrice", minPrice);
        args.putDouble("maxPrice", maxPrice);
        args.putDouble("minArea", minArea);
        args.putDouble("maxArea", maxArea);
        args.putString("district", district);
        args.putString("postType", postType);
        FilterBottomSheet sheet = new FilterBottomSheet();
        sheet.setArguments(args);
        return sheet;
    }

    public void setListener(FilterListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_filter, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TextInputEditText edtMinPrice = view.findViewById(R.id.edtMinPrice);
        TextInputEditText edtMaxPrice = view.findViewById(R.id.edtMaxPrice);
        TextInputEditText edtMinArea = view.findViewById(R.id.edtMinArea);
        TextInputEditText edtMaxArea = view.findViewById(R.id.edtMaxArea);
        TextInputEditText edtDistrict = view.findViewById(R.id.edtDistrict);
        TextInputEditText edtPostType = view.findViewById(R.id.edtPostType);
        MaterialButton btnApply = view.findViewById(R.id.btnApplyFilter);

        Bundle args = getArguments();
        if (args != null) {
            fillIfPositive(edtMinPrice, args.getDouble("minPrice"));
            fillIfPositive(edtMaxPrice, args.getDouble("maxPrice"));
            fillIfPositive(edtMinArea, args.getDouble("minArea"));
            fillIfPositive(edtMaxArea, args.getDouble("maxArea"));
            edtDistrict.setText(args.getString("district", ""));
            edtPostType.setText(args.getString("postType", ""));
        }

        btnApply.setOnClickListener(v -> {
            if (listener != null) {
                FilterData filter = new FilterData();
                filter.minPrice = parseDouble(edtMinPrice);
                filter.maxPrice = parseDouble(edtMaxPrice);
                filter.minArea = parseDouble(edtMinArea);
                filter.maxArea = parseDouble(edtMaxArea);
                filter.district = textOf(edtDistrict);
                filter.postType = textOf(edtPostType).toUpperCase();
                listener.onApply(filter);
            }
            dismiss();
        });
    }

    private void fillIfPositive(TextInputEditText editText, double value) {
        if (value >= 0) {
            editText.setText(String.valueOf(value));
        }
    }

    private double parseDouble(TextInputEditText editText) {
        try {
            String raw = textOf(editText);
            return raw.isEmpty() ? -1 : Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    public interface FilterListener {
        void onApply(FilterData filter);
    }

    public static class FilterData {
        public double minPrice = -1;
        public double maxPrice = -1;
        public double minArea = -1;
        public double maxArea = -1;
        public String district = "";
        public String postType = "";
    }
}
