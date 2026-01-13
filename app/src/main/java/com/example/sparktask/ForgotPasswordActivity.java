package com.example.sparktask;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText etEmail;
    private Button btnSubmit;
    private ProgressBar progressBar;
    private ImageView btnBack; // Tambah rujukan untuk butang back

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        // Rujukan UI yang betul, sepadan dengan XML
        etEmail = findViewById(R.id.etEmail);
        btnSubmit = findViewById(R.id.btnSubmit);
        progressBar = findViewById(R.id.progressBar); // Kini akan ditemui
        btnBack = findViewById(R.id.btnBack);       // Kini akan ditemui

        // Inisialisasi Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Tambah listener untuk butang back
        btnBack.setOnClickListener(v -> finish()); // finish() akan menutup activity semasa

        btnSubmit.setOnClickListener(v -> sendPasswordResetEmail());
    }

    private void sendPasswordResetEmail() {
        String email = etEmail.getText().toString().trim();

        // Validasi input
        if (email.isEmpty()) {
            etEmail.setError("Email is required.");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please provide a valid email address.");
            etEmail.requestFocus();
            return;
        }

        setLoading(true); // Tunjukkan ProgressBar

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        setLoading(false); // Sembunyikan ProgressBar

                        if (task.isSuccessful()) {
                            Toast.makeText(ForgotPasswordActivity.this,
                                    "Password reset link sent! Check your email inbox (and spam folder).",
                                    Toast.LENGTH_LONG).show();
                            // Kembali ke halaman Login selepas berjaya
                            finish();
                        } else {
                            // Tunjukkan mesej ralat yang lebih deskriptif
                            String errorMessage = task.getException() != null ?
                                    task.getException().getMessage() : "An unknown error occurred.";
                            Toast.makeText(ForgotPasswordActivity.this, "Failed: " + errorMessage, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    // Fungsi bantuan untuk menguruskan ProgressBar dan keadaan butang
    private void setLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            btnSubmit.setEnabled(false); // Lumpuhkan butang untuk elak klik berganda
        } else {
            progressBar.setVisibility(View.GONE);
            btnSubmit.setEnabled(true); // Aktifkan semula butang
        }
    }
}
