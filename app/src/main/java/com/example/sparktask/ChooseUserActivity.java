package com.example.sparktask;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.google.firebase.firestore.FirebaseFirestore;

public class ChooseUserActivity extends AppCompatActivity {

    private Button btnAdmin, btnStaff;
    private ProgressBar progressBar;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private FirebaseAuth.AuthStateListener mAuthListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_user);

        mAuth = FirebaseAuth.getInstance();

        db = FirebaseFirestore.getInstance();

        btnAdmin = findViewById(R.id.btnAdmin);
        btnStaff = findViewById(R.id.btnStaff);
        progressBar = findViewById(R.id.progressBar);

        btnAdmin.setVisibility(View.GONE);
        btnStaff.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);

        mAuthListener = new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {
                FirebaseUser user = firebaseAuth.getCurrentUser();
                if (user != null) {
                    mAuth.removeAuthStateListener(this);

                    progressBar.setVisibility(View.GONE);
                    btnAdmin.setVisibility(View.VISIBLE);
                    btnStaff.setVisibility(View.VISIBLE);

                    btnAdmin.setOnClickListener(v -> updateUserRole(user.getUid(), "admin"));
                    btnStaff.setOnClickListener(v -> updateUserRole(user.getUid(), "staff"));
                }
            }
        };
    }

    private void updateUserRole(String userId, String role) {
        progressBar.setVisibility(View.VISIBLE);
        btnAdmin.setEnabled(false);
        btnStaff.setEnabled(false);

        db.collection("Users").document(userId)
                .update("role", role)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Role selected! Please complete your profile.", Toast.LENGTH_LONG).show();

                    Intent intent = new Intent(ChooseUserActivity.this, RegisterActivity.class);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to update role: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    btnAdmin.setEnabled(true);
                    btnStaff.setEnabled(true);
                });
    }

    @Override
    protected void onStart() {
        super.onStart();
        mAuth.addAuthStateListener(mAuthListener);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (mAuthListener != null) {
            mAuth.removeAuthStateListener(mAuthListener);
        }
    }
}
