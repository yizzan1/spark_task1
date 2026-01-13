package com.example.sparktask;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView; // <-- TAMBAH IMPORT INI
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions; // <-- TAMBAH IMPORT INI

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    // ===== PERUBAHAN 1: Deklarasi komponen UI yang lebih tepat =====
    private TextView tvFullNameValue;
    private EditText etNickname, etDob, etPhone, etAddress;
    // =============================================================
    private RadioGroup radioGroupGender;
    private RadioButton radioMale, radioFemale;
    private Button btnUpdate, btnAboutUs, btnLogout;
    private ImageView btnBack;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;
    private DocumentReference userRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUser = mAuth.getCurrentUser();

        // ===== PERUBAHAN 2: Rujukan kepada semua komponen UI =====
        btnBack = findViewById(R.id.btnBack);
        tvFullNameValue = findViewById(R.id.tvFullNameValue);
        etNickname = findViewById(R.id.etNickname);
        etDob = findViewById(R.id.etDob);
        etPhone = findViewById(R.id.etPhone);
        radioGroupGender = findViewById(R.id.radioGroupGender);
        radioMale = findViewById(R.id.radioMale);
        radioFemale = findViewById(R.id.radioFemale);
        etAddress = findViewById(R.id.etAddress);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnAboutUs = findViewById(R.id.btnAboutUs);
        btnLogout = findViewById(R.id.btnLogout);
        progressBar = findViewById(R.id.progressBar);
        // ========================================================

        if (currentUser != null) {
            userRef = db.collection("Users").document(currentUser.getUid());
            loadUserProfile();
        } else {
            goToLogin();
        }

        setupListeners();
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        etDob.setOnClickListener(v -> showDatePickerDialog());
        btnUpdate.setOnClickListener(v -> updateUserProfile());
        btnAboutUs.setOnClickListener(v -> startActivity(new Intent(ProfileActivity.this, AboutUsActivity.class)));
        btnLogout.setOnClickListener(v -> showLogoutConfirmationDialog());
    }

    private void loadUserProfile() {
        setLoading(true);
        userRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                // ===== PERUBAHAN 3: Membaca SEMUA data yang relevan =====
                tvFullNameValue.setText(documentSnapshot.getString("fullName"));
                etNickname.setText(documentSnapshot.getString("nickname")); // <-- Data nickname kini dibaca
                // =======================================================
                etDob.setText(documentSnapshot.getString("dob"));
                etPhone.setText(documentSnapshot.getString("phone"));
                etAddress.setText(documentSnapshot.getString("address"));

                String gender = documentSnapshot.getString("gender");
                if (gender != null) {
                    if (gender.equals("Male")) {
                        radioMale.setChecked(true);
                    } else if (gender.equals("Female")) {
                        radioFemale.setChecked(true);
                    }
                }
            } else {
                Toast.makeText(this, "Profile not found. Please complete it.", Toast.LENGTH_LONG).show();
            }
            setLoading(false);
        }).addOnFailureListener(e -> {
            setLoading(false);
            Toast.makeText(this, "Failed to load profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void updateUserProfile() {
        // ===== PERUBAHAN 4: Mengambil data yang boleh diubah untuk dikemas kini =====
        String nickname = etNickname.getText().toString().trim();
        String dob = etDob.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        // =======================================================

        if (TextUtils.isEmpty(nickname)) {
            etNickname.setError("Nickname cannot be empty.");
            etNickname.requestFocus();
            return;
        }

        int selectedGenderId = radioGroupGender.getCheckedRadioButtonId();
        if (selectedGenderId == -1) {
            Toast.makeText(this, "Please select your gender.", Toast.LENGTH_SHORT).show();
            return;
        }
        RadioButton selectedRadioButton = findViewById(selectedGenderId);
        String gender = selectedRadioButton.getText().toString();

        setLoading(true);

        Map<String, Object> profileData = new HashMap<>();
        // ===== PERUBAHAN 5: Menyimpan semula data yang boleh diubah =====
        profileData.put("nickname", nickname); // <-- Data nickname kini disimpan
        profileData.put("dob", dob);
        profileData.put("phone", phone);
        profileData.put("gender", gender);
        profileData.put("address", address);
        // =============================================================

        // Gunakan SetOptions.merge() untuk memastikan data sedia ada (seperti fullName, email, role) tidak terpadam
        userRef.set(profileData, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);
                    Toast.makeText(ProfileActivity.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                    finish(); // Kembali ke halaman sebelumnya
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(ProfileActivity.this, "Error updating profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    etDob.setText(sdf.format(selectedDate.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    mAuth.signOut();
                    goToLogin();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void goToLogin() {
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            btnUpdate.setEnabled(false);
        } else {
            progressBar.setVisibility(View.GONE);
            btnUpdate.setEnabled(true);
        }
    }
}
