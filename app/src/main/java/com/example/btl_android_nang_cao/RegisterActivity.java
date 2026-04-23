package com.example.btl_android_nang_cao;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.btl_android_nang_cao.model.User;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout layoutFullName;
    private TextInputLayout layoutPhone;
    private TextInputLayout layoutEmail;
    private TextInputLayout layoutPassword;
    private TextInputLayout layoutConfirmPassword;
    private RadioGroup radioGroupUserType;
    private TextView txtUserTypeError;
    private TextView txtTermsError;
    private CheckBox checkTerms;
    private TextInputEditText edtFullName;
    private TextInputEditText edtPhone;
    private TextInputEditText edtEmail;
    private TextInputEditText edtPassword;
    private TextInputEditText edtConfirmPassword;
    private MaterialButton btnRegister;
    private LinearProgressIndicator progressRegister;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        initViews();
        setupValidationClearers();

        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private void initViews() {
        layoutFullName = findViewById(R.id.layoutFullName);
        layoutPhone = findViewById(R.id.layoutPhone);
        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPassword = findViewById(R.id.layoutPassword);
        layoutConfirmPassword = findViewById(R.id.layoutConfirmPassword);
        radioGroupUserType = findViewById(R.id.radioGroupUserType);
        txtUserTypeError = findViewById(R.id.txtUserTypeError);
        txtTermsError = findViewById(R.id.txtTermsError);
        checkTerms = findViewById(R.id.checkTerms);

        edtFullName = findViewById(R.id.edtFullName);
        edtPhone = findViewById(R.id.edtPhone);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        progressRegister = findViewById(R.id.progressRegister);
    }

    private void setupValidationClearers() {
        attachErrorCleaner(edtFullName, layoutFullName);
        attachErrorCleaner(edtPhone, layoutPhone);
        attachErrorCleaner(edtEmail, layoutEmail);
        attachErrorCleaner(edtPassword, layoutPassword);
        attachErrorCleaner(edtConfirmPassword, layoutConfirmPassword);
        radioGroupUserType.setOnCheckedChangeListener((group, checkedId) -> clearUserTypeError());
    }

    private void attachErrorCleaner(TextInputEditText editText, TextInputLayout inputLayout) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                inputLayout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void attemptRegister() {
        clearAllErrors();

        String fullName = getTextValue(edtFullName);
        String phone = normalizePhone(getTextValue(edtPhone));
        String email = getTextValue(edtEmail);
        String password = getTextValue(edtPassword);
        String confirmPassword = getTextValue(edtConfirmPassword);
        String role = radioGroupUserType.getCheckedRadioButtonId() == R.id.radioLandlord
                ? User.ROLE_LANDLORD
                : User.ROLE_TENANT;

        if (!validateInputs(fullName, phone, email, password, confirmPassword)) {
            return;
        }

        setLoading(true);

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, authTask -> {
                    if (!authTask.isSuccessful()) {
                        setLoading(false);
                        String message = authTask.getException() != null
                                ? authTask.getException().getMessage()
                                : "Đăng ký thất bại. Vui lòng thử lại.";
                        Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();
                        return;
                    }

                    FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
                    if (firebaseUser == null) {
                        setLoading(false);
                        Toast.makeText(RegisterActivity.this, "Không lấy được thông tin người dùng sau khi đăng ký.", Toast.LENGTH_LONG).show();
                        return;
                    }

                    String uid = firebaseUser.getUid();
                    Map<String, Object> userData = new HashMap<>();
                    userData.put("uid", uid);
                    userData.put("email", email);
                    userData.put("fullName", fullName);
                    userData.put("phone", phone);
                    userData.put("role", role);
                    userData.put("isBanned", false);
                    userData.put("createdAt", FieldValue.serverTimestamp());

                    saveUserToFirestore(firebaseUser, uid, userData);
                });
    }

    private void saveUserToFirestore(@NonNull FirebaseUser firebaseUser,
                                     @NonNull String uid,
                                     @NonNull Map<String, Object> userData) {
        firestore.collection("users")
                .document(uid)
                .set(userData)
                .addOnSuccessListener(unused -> {
                    setLoading(false);
                    Toast.makeText(RegisterActivity.this, "Đăng ký thành công.", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> firebaseUser.delete()
                        .addOnCompleteListener(deleteTask -> {
                            setLoading(false);
                            String message = "Tạo tài khoản thành công nhưng lưu hồ sơ thất bại.";
                            if (!TextUtils.isEmpty(e.getMessage())) {
                                message = message + " " + e.getMessage();
                            }
                            Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();
                        }));
    }

    private boolean validateInputs(String fullName,
                                   String phone,
                                   String email,
                                   String password,
                                   String confirmPassword) {
        boolean isValid = true;

        if (TextUtils.isEmpty(fullName)) {
            layoutFullName.setError("Vui lòng nhập họ và tên.");
            isValid = false;
        } else if (fullName.trim().length() < 2) {
            layoutFullName.setError("Họ và tên phải có ít nhất 2 ký tự.");
            isValid = false;
        }

        if (radioGroupUserType.getCheckedRadioButtonId() == -1) {
            txtUserTypeError.setText("Vui lòng chọn người cho thuê hoặc người đi thuê.");
            txtUserTypeError.setVisibility(View.VISIBLE);
            isValid = false;
        }

        if (!checkTerms.isChecked()) {
            txtTermsError.setText("Vui lòng đồng ý điều khoản sử dụng.");
            txtTermsError.setVisibility(View.VISIBLE);
            isValid = false;
        }

        if (TextUtils.isEmpty(phone)) {
            layoutPhone.setError("Vui lòng nhập số điện thoại.");
            isValid = false;
        } else if (!phone.matches("^[0-9]{9,11}$")) {
            layoutPhone.setError("Số điện thoại phải gồm 9 đến 11 chữ số.");
            isValid = false;
        }

        if (TextUtils.isEmpty(email)) {
            layoutEmail.setError("Vui lòng nhập email.");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError("Email không hợp lệ.");
            isValid = false;
        }

        if (TextUtils.isEmpty(password)) {
            layoutPassword.setError("Vui lòng nhập mật khẩu.");
            isValid = false;
        } else if (password.length() < 6) {
            layoutPassword.setError("Mật khẩu phải có ít nhất 6 ký tự.");
            isValid = false;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            layoutConfirmPassword.setError("Vui lòng nhập lại mật khẩu.");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            layoutConfirmPassword.setError("Mật khẩu nhập lại không khớp.");
            isValid = false;
        }

        return isValid;
    }

    private void clearAllErrors() {
        layoutFullName.setError(null);
        layoutPhone.setError(null);
        layoutEmail.setError(null);
        layoutPassword.setError(null);
        layoutConfirmPassword.setError(null);
        clearUserTypeError();
        clearTermsError();
    }

    private void clearUserTypeError() {
        txtUserTypeError.setText(null);
        txtUserTypeError.setVisibility(View.GONE);
    }

    private void clearTermsError() {
        txtTermsError.setText(null);
        txtTermsError.setVisibility(View.GONE);
    }

    private void setLoading(boolean isLoading) {
        progressRegister.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!isLoading);
        checkTerms.setEnabled(!isLoading);
        for (int i = 0; i < radioGroupUserType.getChildCount(); i++) {
            radioGroupUserType.getChildAt(i).setEnabled(!isLoading);
        }
        edtFullName.setEnabled(!isLoading);
        edtPhone.setEnabled(!isLoading);
        edtEmail.setEnabled(!isLoading);
        edtPassword.setEnabled(!isLoading);
        edtConfirmPassword.setEnabled(!isLoading);
    }

    @NonNull
    private String getTextValue(TextInputEditText editText) {
        Editable editable = editText.getText();
        return editable == null ? "" : editable.toString().trim();
    }

    @NonNull
    private String normalizePhone(String phone) {
        return phone.replaceAll("[\\s.-]", "");
    }
}
