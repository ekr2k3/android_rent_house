package com.example.btl_android_nang_cao.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.adapter.SelectedImageAdapter;
import com.example.btl_android_nang_cao.model.RentalPost;
import com.example.btl_android_nang_cao.model.SelectedImage;
import com.example.btl_android_nang_cao.model.User;
import com.example.btl_android_nang_cao.repository.CloudinaryRepository;
import com.example.btl_android_nang_cao.repository.PostRepository;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class CreatePostActivity extends AppCompatActivity {

    private TextInputLayout layoutTitle;
    private TextInputLayout layoutPrice;
    private TextInputLayout layoutAddress;
    private TextInputLayout layoutDistrict;
    private TextInputLayout layoutArea;
    private TextInputLayout layoutDescription;
    private TextInputEditText edtTitle;
    private TextInputEditText edtPrice;
    private TextInputEditText edtAddress;
    private TextInputEditText edtDistrict;
    private TextInputEditText edtArea;
    private TextInputEditText edtDescription;
    private RadioGroup radioGroupPostType;
    private MaterialButton btnPickImages;
    private MaterialButton btnUseCurrentLocation;
    private MaterialButton btnCreatePost;
    private RecyclerView recyclerSelectedImages;
    private TextView textSelectedCount;
    private TextView textLocationStatus;
    private TextView textUploadStatus;
    private LinearProgressIndicator progressUpload;

    private SelectedImageAdapter selectedImageAdapter;
    private CloudinaryRepository cloudinaryRepository;
    private PostRepository postRepository;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;
    private FusedLocationProviderClient fusedLocationProviderClient;

    private boolean hasLandlordPermission;
    private String currentOwnerName = "";
    private String currentOwnerPhone = "";
    private double selectedLatitude;
    private double selectedLongitude;

    private final ActivityResultLauncher<String[]> pickImagesLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenMultipleDocuments(), this::handleImagesPicked);

    private final ActivityResultLauncher<String> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    loadCurrentLocation();
                } else {
                    Toast.makeText(this, "Cần quyền vị trí để gắn tọa độ bài đăng.", Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_post);

        initViews();
        initDependencies();
        setupSelectedImagesList();
        setupActions();
        verifyLandlordRole();
    }

    private void initViews() {
        layoutTitle = findViewById(R.id.layoutTitle);
        layoutPrice = findViewById(R.id.layoutPrice);
        layoutAddress = findViewById(R.id.layoutAddress);
        layoutDistrict = findViewById(R.id.layoutDistrict);
        layoutArea = findViewById(R.id.layoutArea);
        layoutDescription = findViewById(R.id.layoutDescription);
        edtTitle = findViewById(R.id.edtTitle);
        edtPrice = findViewById(R.id.edtPrice);
        edtAddress = findViewById(R.id.edtAddress);
        edtDistrict = findViewById(R.id.edtDistrict);
        edtArea = findViewById(R.id.edtArea);
        edtDescription = findViewById(R.id.edtDescription);
        radioGroupPostType = findViewById(R.id.radioGroupPostType);
        btnPickImages = findViewById(R.id.btnPickImages);
        btnUseCurrentLocation = findViewById(R.id.btnUseCurrentLocation);
        btnCreatePost = findViewById(R.id.btnCreatePost);
        recyclerSelectedImages = findViewById(R.id.recyclerSelectedImages);
        textSelectedCount = findViewById(R.id.textSelectedCount);
        textLocationStatus = findViewById(R.id.textLocationStatus);
        textUploadStatus = findViewById(R.id.textUploadStatus);
        progressUpload = findViewById(R.id.progressUpload);
    }

    private void initDependencies() {
        selectedImageAdapter = new SelectedImageAdapter(this::updateSelectedImageStatus);
        cloudinaryRepository = new CloudinaryRepository();
        postRepository = new PostRepository();
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
    }

    private void setupSelectedImagesList() {
        recyclerSelectedImages.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerSelectedImages.setAdapter(selectedImageAdapter);
        updateSelectedImageStatus();
    }

    private void setupActions() {
        btnPickImages.setOnClickListener(v -> pickImagesLauncher.launch(new String[]{"image/*"}));
        btnUseCurrentLocation.setOnClickListener(v -> requestCurrentLocation());
        btnCreatePost.setOnClickListener(v -> submitPost());
    }

    private void requestCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            loadCurrentLocation();
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void loadCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationProviderClient.getLastLocation()
                .addOnSuccessListener(this::handleLocationResult)
                .addOnFailureListener(e -> Toast.makeText(this, "Không lấy được vị trí: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void handleLocationResult(Location location) {
        if (location == null) {
            textLocationStatus.setText("Chưa lấy được tọa độ. Hãy bật GPS và thử lại.");
            return;
        }
        selectedLatitude = location.getLatitude();
        selectedLongitude = location.getLongitude();
        textLocationStatus.setText("Tọa độ: " + selectedLatitude + ", " + selectedLongitude);
    }

    private void verifyLandlordRole() {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Cần đăng nhập tài khoản cho thuê trước khi đăng bài.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setLoading(true, "Đang kiểm tra quyền đăng bài...");

        firestore.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    hasLandlordPermission = User.ROLE_LANDLORD.equals(documentSnapshot.getString("role"));
                    String fullName = documentSnapshot.getString("fullName");
                    currentOwnerName = fullName != null ? fullName : "";
                    String phone = documentSnapshot.getString("phone");
                    currentOwnerPhone = phone != null ? phone : "";
                    setLoading(false, "");

                    if (!hasLandlordPermission) {
                        Toast.makeText(this, "Tài khoản hiện tại không có vai trò cho thuê.", Toast.LENGTH_LONG).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    setLoading(false, "");
                    Toast.makeText(this, "Không xác minh được vai trò người dùng.", Toast.LENGTH_LONG).show();
                    finish();
                });
    }

    private void handleImagesPicked(List<Uri> uris) {
        if (uris == null || uris.isEmpty()) {
            return;
        }

        List<SelectedImage> images = new ArrayList<>();
        for (int i = 0; i < uris.size(); i++) {
            images.add(new SelectedImage(uris.get(i)));
        }

        if (images.size() > 7) {
            images = images.subList(0, 7);
            Toast.makeText(this, "Chỉ lấy tối đa 7 ảnh: 6 ảnh thường và 1 ảnh 360.", Toast.LENGTH_LONG).show();
        }

        selectedImageAdapter.submitList(images);
        updateSelectedImageStatus();
    }

    private void updateSelectedImageStatus() {
        List<SelectedImage> currentItems = selectedImageAdapter.getCurrentItems();
        int panoramaCount = selectedImageAdapter.hasPanoramaSelected() ? 1 : 0;
        textSelectedCount.setText("Đã chọn " + currentItems.size() + " ảnh. Ảnh 360: " + panoramaCount);
    }

    private void submitPost() {
        clearInputErrors();

        if (!hasLandlordPermission) {
            Toast.makeText(this, "Chỉ tài khoản cho thuê mới được đăng bài.", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = getTextValue(edtTitle);
        String priceText = getTextValue(edtPrice);
        String address = getTextValue(edtAddress);
        String district = getTextValue(edtDistrict);
        String areaText = getTextValue(edtArea);
        String description = getTextValue(edtDescription);
        String postType = radioGroupPostType.getCheckedRadioButtonId() == R.id.radioRoommate ? "ROOMMATE" : "RENT";

        List<SelectedImage> selectedImages = selectedImageAdapter.getCurrentItems();
        if (!validateInputs(title, priceText, address, district, areaText, description, selectedImages)) {
            return;
        }

        double price = Double.parseDouble(priceText);
        double area = Double.parseDouble(areaText);

        setLoading(true, "Đang upload ảnh lên Cloudinary...");

        cloudinaryRepository.uploadImages(this, selectedImages, new CloudinaryRepository.MultiUploadCallback() {
            @Override
            public void onProgress(int uploadedCount, int totalCount) {
                progressUpload.setMax(totalCount);
                progressUpload.setProgressCompat(uploadedCount, true);
                textUploadStatus.setText("Đang upload " + uploadedCount + "/" + totalCount + " ảnh...");
            }

            @Override
            public void onSuccess(@NonNull List<String> imageUrls, @NonNull String panorama360Url) {
                createFirestorePost(title, price, address, district, area, description, postType, imageUrls, panorama360Url);
            }

            @Override
            public void onError(@NonNull String message) {
                setLoading(false, "");
                Toast.makeText(CreatePostActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void createFirestorePost(String title,
                                     double price,
                                     String address,
                                     String district,
                                     double area,
                                     String description,
                                     String postType,
                                     @NonNull List<String> imageUrls,
                                     @NonNull String panorama360Url) {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        RentalPost rentalPost = new RentalPost();
        rentalPost.setTitle(title);
        rentalPost.setPrice(price);
        rentalPost.setAddress(address);
        rentalPost.setDistrict(district);
        rentalPost.setArea(area);
        rentalPost.setDescription(description);
        rentalPost.setPostType(postType);
        rentalPost.setImageUrls(imageUrls);
        rentalPost.setPanorama360Url(panorama360Url);
        rentalPost.setThumbnailUrl(resolveThumbnailUrl(imageUrls, panorama360Url));
        rentalPost.setOwnerId(currentUser != null ? currentUser.getUid() : null);
        rentalPost.setOwnerName(currentOwnerName);
        rentalPost.setOwnerPhone(currentOwnerPhone);
        rentalPost.setLatitude(selectedLatitude);
        rentalPost.setLongitude(selectedLongitude);
        rentalPost.setActive(true);

        postRepository.createPost(rentalPost, new PostRepository.CreatePostCallback() {
            @Override
            public void onSuccess(@NonNull String postId) {
                setLoading(false, "");
                Toast.makeText(CreatePostActivity.this, "Đăng bài thành công.", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(@NonNull String message) {
                setLoading(false, "");
                Toast.makeText(CreatePostActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private boolean validateInputs(String title,
                                   String priceText,
                                   String address,
                                   String district,
                                   String areaText,
                                   String description,
                                   @NonNull List<SelectedImage> selectedImages) {
        boolean isValid = true;

        if (TextUtils.isEmpty(title)) {
            layoutTitle.setError("Nhập tiêu đề bài đăng.");
            isValid = false;
        }

        if (TextUtils.isEmpty(priceText)) {
            layoutPrice.setError("Nhập giá thuê.");
            isValid = false;
        } else if (!isPositiveNumber(priceText)) {
            layoutPrice.setError("Giá thuê phải là số dương.");
            isValid = false;
        }

        if (TextUtils.isEmpty(address)) {
            layoutAddress.setError("Nhập địa chỉ.");
            isValid = false;
        }

        if (TextUtils.isEmpty(district)) {
            layoutDistrict.setError("Nhập quận / huyện.");
            isValid = false;
        }

        if (TextUtils.isEmpty(areaText)) {
            layoutArea.setError("Nhập diện tích.");
            isValid = false;
        } else if (!isPositiveNumber(areaText)) {
            layoutArea.setError("Diện tích phải là số dương.");
            isValid = false;
        }

        if (TextUtils.isEmpty(description)) {
            layoutDescription.setError("Nhập mô tả bài đăng.");
            isValid = false;
        } else if (description.length() < 10) {
            layoutDescription.setError("Mô tả cần ít nhất 10 ký tự.");
            isValid = false;
        }

        if (selectedImages.isEmpty()) {
            Toast.makeText(this, "Hãy chọn ít nhất 1 ảnh từ thư viện.", Toast.LENGTH_LONG).show();
            isValid = false;
        }

        int normalImageCount = 0;
        int panoramaCount = 0;
        for (int i = 0; i < selectedImages.size(); i++) {
            if (selectedImages.get(i).isPanorama()) {
                panoramaCount++;
            } else {
                normalImageCount++;
            }
        }
        if (normalImageCount > 6) {
            Toast.makeText(this, "Chỉ được chọn tối đa 6 ảnh thường.", Toast.LENGTH_LONG).show();
            isValid = false;
        }
        if (panoramaCount > 1) {
            Toast.makeText(this, "Chỉ được đánh dấu 1 ảnh 360.", Toast.LENGTH_LONG).show();
            isValid = false;
        }

        return isValid;
    }

    private void clearInputErrors() {
        layoutTitle.setError(null);
        layoutPrice.setError(null);
        layoutAddress.setError(null);
        layoutDistrict.setError(null);
        layoutArea.setError(null);
        layoutDescription.setError(null);
    }

    private boolean isPositiveNumber(String rawValue) {
        try {
            return Double.parseDouble(rawValue) > 0;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    @NonNull
    private String getTextValue(TextInputEditText editText) {
        Editable editable = editText.getText();
        return editable == null ? "" : editable.toString().trim();
    }

    private void setLoading(boolean isLoading, @NonNull String statusMessage) {
        progressUpload.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnPickImages.setEnabled(!isLoading);
        btnUseCurrentLocation.setEnabled(!isLoading);
        btnCreatePost.setEnabled(!isLoading);
        edtTitle.setEnabled(!isLoading);
        edtPrice.setEnabled(!isLoading);
        edtAddress.setEnabled(!isLoading);
        edtDistrict.setEnabled(!isLoading);
        edtArea.setEnabled(!isLoading);
        edtDescription.setEnabled(!isLoading);
        radioGroupPostType.setEnabled(!isLoading);
        recyclerSelectedImages.setAlpha(isLoading ? 0.5f : 1f);
        textUploadStatus.setText(statusMessage);
        textUploadStatus.setVisibility(TextUtils.isEmpty(statusMessage) ? View.GONE : View.VISIBLE);
    }

    @NonNull
    private String resolveThumbnailUrl(@NonNull List<String> imageUrls, @NonNull String panorama360Url) {
        if (!imageUrls.isEmpty()) {
            return imageUrls.get(0);
        }
        return panorama360Url;
    }
}
