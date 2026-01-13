// File: AdminTaskDetailActivity.java
package com.example.sparktask;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminTaskDetailActivity extends AppCompatActivity {

    private TextView detailTaskName, detailTaskDescription, textNoProof;
    private ImageView imageProof;
    private Button btnVerify, btnReject;
    private ProgressBar progressBar;

    private FirebaseFirestore db;
    private String taskId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_task_detail);

        db = FirebaseFirestore.getInstance();

        // Initialize UI components
        detailTaskName = findViewById(R.id.detailTaskName);
        detailTaskDescription = findViewById(R.id.detailTaskDescription);
        textNoProof = findViewById(R.id.textNoProof);
        imageProof = findViewById(R.id.imageProof);
        btnVerify = findViewById(R.id.btnVerify);
        btnReject = findViewById(R.id.btnReject);
        progressBar = findViewById(R.id.detailProgressBar);

        // Get the task ID passed from the adapter
        taskId = getIntent().getStringExtra("TASK_ID");

        if (taskId != null) {
            loadTaskDetails();
        } else {
            Toast.makeText(this, "Error: Task ID not found.", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Set button listeners
        btnVerify.setOnClickListener(v -> updateTaskStatus("verified", "Task verified and archived."));
        btnReject.setOnClickListener(v -> updateTaskStatus("pending", "Task rejected and returned to staff."));
    }

    private void loadTaskDetails() {
        setLoading(true);
        db.collection("Tasks").document(taskId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    setLoading(false);
                    if (documentSnapshot.exists()) {
                        TaskModel task = documentSnapshot.toObject(TaskModel.class);
                        if (task != null) {
                            detailTaskName.setText(task.getName());
                            detailTaskDescription.setText(task.getTaskDescription());

                            // Logic to display the proof from Cloudinary URL
                            if (task.getProofUrl() != null && !task.getProofUrl().isEmpty()) {
                                imageProof.setVisibility(View.VISIBLE);
                                textNoProof.setVisibility(View.GONE);
                                // Use Glide to load the image from the URL
                                Glide.with(this)
                                        .load(task.getProofUrl())
                                        .into(imageProof);
                            } else {
                                imageProof.setVisibility(View.GONE);
                                textNoProof.setVisibility(View.VISIBLE);
                            }

                            // Enable/disable buttons based on status
                            if ("completed".equals(task.getStatus())) {
                                btnVerify.setEnabled(true);
                                btnReject.setEnabled(true);
                            } else {
                                btnVerify.setEnabled(false);
                                btnReject.setEnabled(false);
                                Toast.makeText(this, "This task is not awaiting verification.", Toast.LENGTH_LONG).show();
                            }
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, "Failed to load task details.", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateTaskStatus(String newStatus, String message) {
        setLoading(true);
        db.collection("Tasks").document(taskId)
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                    finish(); // Close this activity and go back to the list
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, "Failed to update task status.", Toast.LENGTH_SHORT).show();
                });
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }
}
