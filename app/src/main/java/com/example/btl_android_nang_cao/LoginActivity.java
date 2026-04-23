package com.example.btl_android_nang_cao;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout layoutEmail;
    private TextInputLayout layoutPassword;
    private TextInputEditText edtEmail;
    private TextInputEditText edtPassword;
    private MaterialButton btnLogin;
    private MaterialButton btnGoToRegister;
    private LinearProgressIndicator progressLogin;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        initViews();
        setupValidationClearers();

        btnLogin.setOnClickListener(v -> attemptLogin());
        btnGoToRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void initViews() {
        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPassword = findViewById(R.id.layoutPassword);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoToRegister = findViewById(R.id.btnGoToRegister);
        progressLogin = findViewById(R.id.progressLogin);
    }

    private void setupValidationClearers() {
        attachErrorCleaner(edtEmail, layoutEmail);
        attachErrorCleaner(edtPassword, layoutPassword);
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

    private void attemptLogin() {
        clearErrors();

        String email = getTextValue(edtEmail);
        String password = getTextValue(edtPassword);

        if (!validateInputs(email, password)) {
            return;
        }

        setLoading(true);

        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, authTask -> {
                    if (!authTask.isSuccessful()) {
                        setLoading(false);
                        String message = authTask.getException() != null
                                ? authTask.getException().getMessage()
                                : "Dang nhap that bai. Vui long thu lai.";
                        Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
                        return;
                    }

                    FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
                    if (firebaseUser == null) {
                        setLoading(false);
                        Toast.makeText(LoginActivity.this, "Khong lay duoc thong tin nguoi dung.", Toast.LENGTH_LONG).show();
                        return;
                    }

                    loadUserProfile(firebaseUser.getUid());
                });
    }

    private void loadUserProfile(@NonNull String uid) {
        firestore.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> handleUserDocument(uid, documentSnapshot))
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(LoginActivity.this,
                            "Khong doc duoc du lieu nguoi dung: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void handleUserDocument(@NonNull String uid, @NonNull DocumentSnapshot documentSnapshot) {
        setLoading(false);

        if (!documentSnapshot.exists()) {
            Toast.makeText(this, "Khong tim thay ho so users/" + uid + ".", Toast.LENGTH_LONG).show();
            firebaseAuth.signOut();
            return;
        }

        Boolean isAdmin = documentSnapshot.getBoolean("isAdmin");
        Intent intent = new Intent(this, Boolean.TRUE.equals(isAdmin) ? AdminActivity.class : UserActivity.class);
        intent.putExtra("uid", uid);
        startActivity(intent);
        finish();
    }

    private boolean validateInputs(String email, String password) {
        boolean isValid = true;

        if (TextUtils.isEmpty(email)) {
            layoutEmail.setError("Vui long nhap email.");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError("Email khong hop le.");
            isValid = false;
        }

        if (TextUtils.isEmpty(password)) {
            layoutPassword.setError("Vui long nhap mat khau.");
            isValid = false;
        } else if (password.length() < 6) {
            layoutPassword.setError("Mat khau phai co it nhat 6 ky tu.");
            isValid = false;
        }

        return isValid;
    }

    private void clearErrors() {
        layoutEmail.setError(null);
        layoutPassword.setError(null);
    }

    private void setLoading(boolean isLoading) {
        progressLogin.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!isLoading);
        btnGoToRegister.setEnabled(!isLoading);
        edtEmail.setEnabled(!isLoading);
        edtPassword.setEnabled(!isLoading);
    }

    @NonNull
    private String getTextValue(TextInputEditText editText) {
        Editable editable = editText.getText();
        return editable == null ? "" : editable.toString().trim();
    }
}
