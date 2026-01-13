package com.example.sparktask;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etNickname, etDob, etPhone, etAddress;
    private RadioGroup radioGroupGender;
    private Button btnSubmit;
    private ProgressBar progressBar;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Inisialisasi Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Rujukan kepada elemen UI
        etNickname = findViewById(R.id.etNickname);
        etDob = findViewById(R.id.etDob);
        etPhone = findViewById(R.id.etPhone);
        radioGroupGender = findViewById(R.id.radioGroupGender);
        etAddress = findViewById(R.id.etAddress);
        btnSubmit = findViewById(R.id.btnSubmit);
        progressBar = findViewById(R.id.progressBar);

        // Semak jika pengguna sudah log masuk. Jika tidak, hantar kembali ke Login.
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Session expired. Please sign in again.", Toast.LENGTH_LONG).show();
            navigateToPage(LoginActivity.class);
            return; // Hentikan pelaksanaan jika tiada pengguna
        }

        // Listener untuk EditText tarikh lahir untuk memaparkan kalendar
        etDob.setOnClickListener(v -> showDatePickerDialog());

        // Listener untuk butang "Submit"
        btnSubmit.setOnClickListener(v -> saveProfileData());
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    String selectedDate = dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1;
                    etDob.setText(selectedDate);
                }, year, month, day);

        // Tetapkan tarikh maksimum kepada hari ini supaya pengguna tidak boleh pilih tarikh masa depan
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void saveProfileData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        // Semakan sekali lagi untuk keselamatan
        if (currentUser == null) {
            Toast.makeText(this, "Authentication error. Please log in again.", Toast.LENGTH_LONG).show();
            navigateToPage(LoginActivity.class);
            return;
        }
        String userId = currentUser.getUid();

        // Dapatkan semua data dari borang
        String nickname = etNickname.getText().toString().trim();
        String dob = etDob.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        int selectedGenderId = radioGroupGender.getCheckedRadioButtonId();
        String gender = "";
        if (selectedGenderId == R.id.radioMale) {
            gender = "Male";
        } else if (selectedGenderId == R.id.radioFemale) {
            gender = "Female";
        }

        // Validasi input: pastikan tiada medan yang kosong
        if (nickname.isEmpty()) {
            etNickname.setError("Nickname is required!");
            etNickname.requestFocus();
            return;
        }
        if (dob.isEmpty()) {
            Toast.makeText(this, "Please select your date of birth", Toast.LENGTH_SHORT).show();
            return;
        }
        if (phone.isEmpty()) {
            etPhone.setError("Phone number is required!");
            etPhone.requestFocus();
            return;
        }
        if (gender.isEmpty()) {
            Toast.makeText(this, "Please select your gender", Toast.LENGTH_SHORT).show();
            return;
        }
        if (address.isEmpty()) {
            etAddress.setError("Address is required!");
            etAddress.requestFocus();
            return;
        }

        // Tunjukkan ProgressBar
        progressBar.setVisibility(View.VISIBLE);

        // Cipta Map untuk menyimpan data profil
        Map<String, Object> profileData = new HashMap<>();
        profileData.put("nickname", nickname);
        profileData.put("dob", dob);
        profileData.put("phone", phone);
        profileData.put("gender", gender);
        profileData.put("address", address);

        // Gunakan SetOptions.merge() untuk menambah data baru tanpa memadam data sedia ada (seperti email, fullName, role)
        db.collection("Users").document(userId)
                .set(profileData, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    // Selepas berjaya menyimpan, semak peranan pengguna untuk navigasi
                    checkRoleAndNavigate(userId);
                    Toast.makeText(this, "Profile Updated Successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to update profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void checkRoleAndNavigate(String userId) {
        db.collection("Users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    progressBar.setVisibility(View.GONE); // Sembunyikan ProgressBar di sini
                    if (documentSnapshot.exists()) {
                        String role = documentSnapshot.getString("role");
                        // Semak jika peranan adalah "admin" (tidak kira huruf besar atau kecil)
                        if ("admin".equalsIgnoreCase(role)) {
                            navigateToPage(AdminHomeActivity.class);
                        } else {
                            // Anggap semua peranan lain (cth: "staff" atau kosong) akan pergi ke StaffHomeActivity
                            navigateToPage(StaffHomeActivity.class);
                        }
                    } else {
                        // Jika data pengguna tiba-tiba hilang, hantar ke Login sebagai langkah selamat
                        Toast.makeText(this, "User data not found. Please log in.", Toast.LENGTH_SHORT).show();
                        navigateToPage(LoginActivity.class);
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    // Jika gagal mendapatkan data, hantar ke Login sebagai langkah selamat
                    Toast.makeText(this, "Could not verify role. Please log in.", Toast.LENGTH_SHORT).show();
                    navigateToPage(LoginActivity.class);
                });
    }

    // Fungsi bantuan untuk navigasi yang bersih
    private void navigateToPage(Class<?> page) {
        Intent intent = new Intent(RegisterActivity.this, page);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish(); // Tutup RegisterActivity
    }
}
