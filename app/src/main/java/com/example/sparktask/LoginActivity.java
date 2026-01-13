package com.example.sparktask;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log; // <-- TAMBAH IMPORT INI
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging; // <-- TAMBAH IMPORT INI

public class LoginActivity extends AppCompatActivity {

    private EditText editTextEmail, editTextPassword;
    private Button btnSignIn;
    private TextView textSignUpLink, textForgotPassword;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private static final String TAG = "LoginActivity"; // Tambah TAG untuk log

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inisialisasi (kod anda sudah betul)
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        btnSignIn = findViewById(R.id.btnSignIn);
        textSignUpLink = findViewById(R.id.textSignUpLink);
        textForgotPassword = findViewById(R.id.textForgotPassword);
        progressBar = findViewById(R.id.progressBar);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnSignIn.setOnClickListener(v -> loginUser());
        textSignUpLink.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, SignUpActivity.class)));
        textForgotPassword.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class)));
    }

    private void loginUser() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        // Validasi input (kod anda sudah betul)
        if (email.isEmpty()) { editTextEmail.setError("Email is required!"); editTextEmail.requestFocus(); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { editTextEmail.setError("Please provide a valid email!"); editTextEmail.requestFocus(); return; }
        if (password.isEmpty()) { editTextPassword.setError("Password is required!"); editTextPassword.requestFocus(); return; }
        if (password.length() < 6) { editTextPassword.setError("Min password length should be 6 characters!"); editTextPassword.requestFocus(); return; }

        progressBar.setVisibility(View.VISIBLE);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Jika berjaya log masuk, dapatkan token FCM sebelum navigasi
                        getFcmTokenAndProceed();
                    } else {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(LoginActivity.this, "Authentication failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void getFcmTokenAndProceed() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(tokenTask -> {
                    if (!tokenTask.isSuccessful()) {
                        Log.w(TAG, "Fetching FCM registration token failed", tokenTask.getException());
                        // Walaupun gagal dapat token, teruskan aliran log masuk
                        checkUserRole(mAuth.getCurrentUser().getUid());
                        return;
                    }
                    // Dapatkan token
                    String token = tokenTask.getResult();
                    Log.d(TAG, "Current FCM Token: " + token);

                    // Panggil fungsi statik untuk simpan token ke Firestore
                    MyFirebaseMessagingService.sendRegistrationToServer(token);

                    // Sekarang barulah semak peranan pengguna
                    checkUserRole(mAuth.getCurrentUser().getUid());
                });
    }

    private void checkUserRole(String uid) {
        DocumentReference docRef = db.collection("Users").document(uid);
        docRef.get().addOnSuccessListener(documentSnapshot -> {
            progressBar.setVisibility(View.GONE);
            if (documentSnapshot.exists()) {
                String role = documentSnapshot.getString("role");
                if (role != null) {
                    if ("admin".equals(role)) {
                        Toast.makeText(LoginActivity.this, "Login Successful. Welcome Admin!", Toast.LENGTH_SHORT).show();
                        navigateToPage(AdminHomeActivity.class);
                    } else { // Anggap semua selain admin adalah staff
                        Toast.makeText(LoginActivity.this, "Login Successful. Welcome Staff!", Toast.LENGTH_SHORT).show();
                        navigateToPage(StaffHomeActivity.class);
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "User role not found. Please complete profile.", Toast.LENGTH_LONG).show();
                    navigateToPage(RegisterActivity.class);
                }
            } else {
                Toast.makeText(LoginActivity.this, "User data not found. Please sign up again.", Toast.LENGTH_LONG).show();
                mAuth.signOut();
            }
        }).addOnFailureListener(e -> {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(LoginActivity.this, "Failed to fetch user role: " + e.getMessage(), Toast.LENGTH_LONG).show();
        });
    }

    private void navigateToPage(Class<?> page) {
        Intent intent = new Intent(LoginActivity.this, page);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
