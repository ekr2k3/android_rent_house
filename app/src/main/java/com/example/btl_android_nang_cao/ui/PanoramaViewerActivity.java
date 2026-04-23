package com.example.btl_android_nang_cao.ui;

import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.ViewTreeObserver;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.example.btl_android_nang_cao.R;
import com.example.btl_android_nang_cao.util.IntentKeys;
import com.example.btl_android_nang_cao.util.PanoramaUtils;
import com.google.android.material.button.MaterialButton;

public class PanoramaViewerActivity extends AppCompatActivity implements SensorEventListener {

    private AppCompatImageView imagePanorama;
    private TextView textSensorState;
    private TextView textOverlayHint;
    private TextView textRatioWarning;
    private MaterialButton btnToggleSensor;

    private SensorManager sensorManager;
    private Sensor rotationSensor;
    private boolean sensorEnabled = true;
    private boolean sensorRegistered;

    private final float[] rotationMatrix = new float[9];
    private final float[] orientationAngles = new float[3];

    private float baseYawDegrees;
    private float basePitchDegrees;
    private boolean hasBaseOrientation;

    private float currentYawDegrees;
    private float currentPitchDegrees;
    private float touchYawOffsetDegrees;
    private float touchPitchOffsetDegrees;
    private float lastTouchX;
    private float lastTouchY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_panorama_viewer);

        imagePanorama = findViewById(R.id.imagePanorama);
        textSensorState = findViewById(R.id.textSensorState);
        textOverlayHint = findViewById(R.id.textOverlayHint);
        textRatioWarning = findViewById(R.id.textRatioWarning);
        ImageButton btnClose = findViewById(R.id.btnClose);
        MaterialButton btnResetView = findViewById(R.id.btnResetView);
        btnToggleSensor = findViewById(R.id.btnToggleSensor);

        imagePanorama.setScaleType(AppCompatImageView.ScaleType.MATRIX);
        imagePanorama.setOnTouchListener((view, event) -> handlePanoramaTouch(event));
        btnClose.setOnClickListener(v -> finish());
        btnResetView.setOnClickListener(v -> resetView());
        btnToggleSensor.setOnClickListener(v -> toggleSensorMode());

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR);
        }

        String panoramaUrl = getIntent().getStringExtra(IntentKeys.EXTRA_PANORAMA_URL);
        if (TextUtils.isEmpty(panoramaUrl)) {
            Toast.makeText(this, "Không có URL ảnh 360.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        if (rotationSensor == null) {
            sensorEnabled = false;
            btnToggleSensor.setText("Cảm biến: Tắt");
            btnToggleSensor.setEnabled(false);
            textSensorState.setText("Thiết bị này không hỗ trợ TYPE_GAME_ROTATION_VECTOR.");
        } else {
            textSensorState.setText("Xoay điện thoại hoặc vuốt tay để thay đổi góc nhìn ảnh 360 demo.");
        }

        imagePanorama.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                imagePanorama.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                updatePanoramaMatrix();
            }
        });

        Glide.with(this)
                .load(panoramaUrl)
                .into(new CustomTarget<Drawable>() {
                    @Override
                    public void onResourceReady(@NonNull Drawable resource, @Nullable Transition<? super Drawable> transition) {
                        imagePanorama.setImageDrawable(resource);
                        validatePanoramaRatio(resource);
                        updatePanoramaMatrix();
                    }

                    @Override
                    public void onLoadCleared(@Nullable Drawable placeholder) {
                        imagePanorama.setImageDrawable(placeholder);
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerSensorIfNeeded();
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterSensor();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_GAME_ROTATION_VECTOR) {
            return;
        }

        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values);
        SensorManager.getOrientation(rotationMatrix, orientationAngles);

        float yawDegrees = (float) Math.toDegrees(orientationAngles[0]);
        float pitchDegrees = (float) Math.toDegrees(orientationAngles[1]);

        if (!hasBaseOrientation) {
            baseYawDegrees = yawDegrees;
            basePitchDegrees = pitchDegrees;
            hasBaseOrientation = true;
        }

        currentYawDegrees = normalizeDelta(yawDegrees - baseYawDegrees);
        currentPitchDegrees = normalizeDelta(pitchDegrees - basePitchDegrees);
        updatePanoramaMatrix();
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    private void toggleSensorMode() {
        sensorEnabled = !sensorEnabled;
        btnToggleSensor.setText(sensorEnabled ? "Cảm biến: Bật" : "Cảm biến: Tắt");
        if (sensorEnabled) {
            hasBaseOrientation = false;
            registerSensorIfNeeded();
            textOverlayHint.setText("Cảm biến bật. Di chuyển điện thoại hoặc vuốt để xem ảnh 360.");
        } else {
            unregisterSensor();
            currentYawDegrees = 0f;
            currentPitchDegrees = 0f;
            updatePanoramaMatrix();
            textOverlayHint.setText("Cảm biến tắt. Vuốt tay trên ảnh để xoay góc nhìn.");
        }
    }

    private void registerSensorIfNeeded() {
        if (!sensorEnabled || sensorRegistered || sensorManager == null || rotationSensor == null) {
            return;
        }
        sensorManager.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_GAME);
        sensorRegistered = true;
    }

    private void unregisterSensor() {
        if (sensorManager != null && sensorRegistered) {
            sensorManager.unregisterListener(this);
            sensorRegistered = false;
        }
    }

    private void resetView() {
        hasBaseOrientation = false;
        currentYawDegrees = 0f;
        currentPitchDegrees = 0f;
        touchYawOffsetDegrees = 0f;
        touchPitchOffsetDegrees = 0f;
        updatePanoramaMatrix();
    }

    private void validatePanoramaRatio(@NonNull Drawable drawable) {
        int width = drawable.getIntrinsicWidth();
        int height = drawable.getIntrinsicHeight();
        if (!PanoramaUtils.isNearEquirectangularRatio(width, height)) {
            textRatioWarning.setText(PanoramaUtils.buildRatioWarning(width, height));
            textRatioWarning.setVisibility(android.view.View.VISIBLE);
            Toast.makeText(this, "Ảnh 360 không gần tỉ lệ 2:1.", Toast.LENGTH_LONG).show();
        } else {
            textRatioWarning.setVisibility(android.view.View.GONE);
        }
    }

    private boolean handlePanoramaTouch(@NonNull MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                lastTouchX = event.getX();
                lastTouchY = event.getY();
                return true;
            case MotionEvent.ACTION_MOVE:
                float dx = event.getX() - lastTouchX;
                float dy = event.getY() - lastTouchY;
                lastTouchX = event.getX();
                lastTouchY = event.getY();

                touchYawOffsetDegrees -= dx * 0.12f;
                touchPitchOffsetDegrees += dy * 0.12f;
                updatePanoramaMatrix();
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                return true;
            default:
                return false;
        }
    }

    private void updatePanoramaMatrix() {
        Drawable drawable = imagePanorama.getDrawable();
        if (drawable == null) {
            return;
        }

        int viewWidth = imagePanorama.getWidth();
        int viewHeight = imagePanorama.getHeight();
        if (viewWidth == 0 || viewHeight == 0) {
            return;
        }

        float drawableWidth = drawable.getIntrinsicWidth();
        float drawableHeight = drawable.getIntrinsicHeight();
        if (drawableWidth <= 0 || drawableHeight <= 0) {
            return;
        }

        Matrix matrix = new Matrix();

        // Demo viewer 360 đơn giản: ảnh equirectangular được pan theo yaw/pitch.
        // Muốn viewer chuẩn hơn thì nên render panorama lên sphere/OpenGL.
        float scale = Math.max((float) viewHeight / drawableHeight, (float) viewWidth / drawableWidth);
        float scaledWidth = drawableWidth * scale;
        float scaledHeight = drawableHeight * scale;
        float extraWidth = Math.max(0f, scaledWidth - viewWidth);
        float extraHeight = Math.max(0f, scaledHeight - viewHeight);

        float yawRange = 90f;
        float pitchRange = 45f;
        float displayYaw = normalizeDelta(currentYawDegrees + touchYawOffsetDegrees);
        float displayPitch = clamp(currentPitchDegrees + touchPitchOffsetDegrees, -pitchRange, pitchRange);
        float normalizedYaw = (clamp(displayYaw, -yawRange, yawRange) + yawRange) / (yawRange * 2f);
        float normalizedPitch = (displayPitch + pitchRange) / (pitchRange * 2f);

        float offsetX = extraWidth * normalizedYaw;
        float offsetY = extraHeight * normalizedPitch;

        matrix.postScale(scale, scale);
        matrix.postTranslate(-offsetX, -offsetY);

        imagePanorama.setImageMatrix(matrix);
        textSensorState.setText("Yaw: " + Math.round(displayYaw) + "°, Pitch: " + Math.round(displayPitch) + "°");
    }

    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(value, max));
    }

    private float normalizeDelta(float delta) {
        while (delta > 180f) {
            delta -= 360f;
        }
        while (delta < -180f) {
            delta += 360f;
        }
        return delta;
    }
}
