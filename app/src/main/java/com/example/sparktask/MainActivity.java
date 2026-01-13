package com.example.sparktask;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        new Handler(Looper.getMainLooper()).postDelayed(this::checkUserStatus, 1500); // 1.5 saat
    }

    private void checkUserStatus() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            checkUserProfileAndRole(currentUser.getUid());
        } else {
            navigateTo(LoginActivity.class);
        }
    }

    private void checkUserProfileAndRole(String userId) {
        DocumentReference userRef = db.collection("Users").document(userId);
        userRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String role = documentSnapshot.getString("role");
                // Semak medan yang anda gunakan dalam RegisterActivity untuk nama penuh
                // Contoh: 'nickname' atau 'name'. Saya akan guna 'nickname' seperti dalam kod asal anda.
                String nickname = documentSnapshot.getString("nickname");

                // ========== LOGIK NAVIGASI YANG DIPERBAIKI ==========
                if (role == null || role.isEmpty()) {
                    // KES 1: Peranan belum dipilih -> paksa ke ChooseUserActivity
                    Toast.makeText(this, "Please select your role.", Toast.LENGTH_LONG).show();
                    navigateTo(ChooseUserActivity.class);
                } else if (nickname == null || nickname.isEmpty()) {
                    // KES 2: Profil belum lengkap -> paksa ke RegisterActivity
                    Toast.makeText(this, "Please complete your profile.", Toast.LENGTH_LONG).show();
                    navigateTo(RegisterActivity.class);
                } else if ("admin".equalsIgnoreCase(role)) {
                    // KES 3: Lengkap dan admin -> ke AdminHome
                    navigateTo(AdminHomeActivity.class);
                } else {
                    // KES 4: Lengkap dan staff -> ke StaffHome
                    navigateTo(StaffHomeActivity.class);
                }
                // ======================================================

            } else {
                handleNavigationError("User data not found. Please log in again.");
            }
        }).addOnFailureListener(e -> {
            handleNavigationError("Failed to get user data. Please log in again.");
        });
    }

    private void handleNavigationError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        mAuth.signOut();
        navigateTo(LoginActivity.class);
    }

    private void navigateTo(Class<?> activityClass) {
        Intent intent = new Intent(MainActivity.this, activityClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
