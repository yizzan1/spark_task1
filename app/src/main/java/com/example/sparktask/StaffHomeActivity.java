// File: StaffHomeActivity.java
package com.example.sparktask;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StaffHomeActivity extends AppCompatActivity implements StaffTaskAdapter.TaskInteractionListener {

    private static final String TAG = "StaffHomeActivity";
    private RecyclerView staffTasksRecyclerView;
    private TextView textNoTasksStaff;
    private ProgressBar progressBarStaff;
    private ImageView btnNotification, btnSettings;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private StaffTaskAdapter adapter;
    private List<TaskModel> taskList;

    private ActivityResultLauncher<String> filePickerLauncher;
    private TaskModel selectedTaskForUpload;
    private int selectedTaskPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_home);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        staffTasksRecyclerView = findViewById(R.id.staffTasksRecyclerView);
        textNoTasksStaff = findViewById(R.id.textNoTasksStaff);
        progressBarStaff = findViewById(R.id.progressBarStaff);
        btnNotification = findViewById(R.id.btnNotification);
        btnSettings = findViewById(R.id.btnSettings);

        taskList = new ArrayList<>();
        adapter = new StaffTaskAdapter(taskList, this, this);
        staffTasksRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        staffTasksRecyclerView.setAdapter(adapter);

        btnNotification.setOnClickListener(v -> startActivity(new Intent(this, StaffNotificationActivity.class)));
        btnSettings.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

        setupFilePicker();
        loadTasksForStaff();
    }

    private void setupFilePicker() {
        filePickerLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null && selectedTaskForUpload != null) {
                uploadToCloudinary(uri);
            }
        });
    }

    // Handle the upload to Cloudinary using an unsigned upload preset
    private void uploadToCloudinary(Uri fileUri) {
        setLoading(true);

        // ▼▼▼ THIS IS THE FINAL, CORRECT METHOD ▼▼▼
        // Use .unsigned() and pass the upload preset name.
        // This explicitly tells the SDK not to look for an API key or signature.
        MediaManager.get()
                .upload(fileUri)
                .unsigned("spark_task_preset") // <-- The definitive fix
                .callback(new UploadCallback() {
                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        String url = (String) resultData.get("secure_url");
                        updateTaskWithProof(selectedTaskForUpload, url);
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        runOnUiThread(() -> {
                            setLoading(false);
                            Toast.makeText(StaffHomeActivity.this, "Upload failed: " + error.getDescription(), Toast.LENGTH_LONG).show();
                            Log.e(TAG, "Cloudinary upload error: " + error.getDescription());
                        });
                    }

                    @Override public void onStart(String requestId) { /* Do nothing */ }
                    @Override public void onProgress(String requestId, long bytes, long totalBytes) { /* Do nothing */ }
                    @Override public void onReschedule(String requestId, ErrorInfo error) { /* Do nothing */ }

                }).dispatch();
        // ▲▲▲ END OF CORRECTION ▲▲▲
    }

    private void updateTaskWithProof(TaskModel task, String proofUrl) {
        if (task == null || task.getDocumentId() == null) {
            setLoading(false);
            Toast.makeText(this, "Error: Could not find the task to update.", Toast.LENGTH_SHORT).show();
            return;
        }
        db.collection("Tasks").document(task.getDocumentId())
                .update("proofUrl", proofUrl)
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);
                    Toast.makeText(this, "Proof uploaded successfully!", Toast.LENGTH_SHORT).show();
                    if (selectedTaskPosition != -1 && selectedTaskPosition < taskList.size()) {
                        taskList.get(selectedTaskPosition).setProofUrl(proofUrl);
                        adapter.notifyItemChanged(selectedTaskPosition);
                    }
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, "Failed to save proof link.", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onUploadClick(TaskModel task, int position) {
        selectedTaskForUpload = task;
        selectedTaskPosition = position;
        filePickerLauncher.launch("image/*, video/*");
    }

    @Override
    public void onVerifyClick(TaskModel task) {
        showCompletionDialog(task);
    }

    private void loadTasksForStaff() {
        setLoading(true);
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String staffUid = currentUser.getUid();
        db.collection("Tasks")
                .whereEqualTo("assignedToId", staffUid)
                .whereIn("status", Arrays.asList("pending", "in progress"))
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    setLoading(false);
                    if (error != null) {
                        Toast.makeText(this, "Error loading tasks: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (value != null) {
                        taskList.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            TaskModel task = doc.toObject(TaskModel.class);
                            task.setDocumentId(doc.getId());
                            taskList.add(task);
                        }
                        adapter.notifyDataSetChanged();
                        updateUI();
                    }
                });
    }

    private void showCompletionDialog(TaskModel task) {
        new AlertDialog.Builder(this)
                .setTitle("Complete Task")
                .setMessage("Are you sure you want to mark this task as complete? This will notify the admin for verification.")
                .setPositiveButton("Complete", (dialog, which) -> completeTask(task))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void completeTask(TaskModel task) {
        setLoading(true);
        db.collection("Tasks").document(task.getDocumentId())
                .update("status", "completed")
                .addOnSuccessListener(aVoid -> createNotificationForAdmin(task))
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, "Failed to complete task.", Toast.LENGTH_SHORT).show();
                });
    }

    private void createNotificationForAdmin(TaskModel task) {
        FirebaseUser staffUser = mAuth.getCurrentUser();
        String adminId = task.getAssignedById();
        if (adminId == null || staffUser == null) {
            setLoading(false);
            return;
        }

        String staffName = staffUser.getDisplayName() != null && !staffUser.getDisplayName().isEmpty() ? staffUser.getDisplayName() : "A staff member";

        Map<String, Object> notificationData = new HashMap<>();
        notificationData.put("title", "Task Completed");
        notificationData.put("message", staffName + " has completed the task: '" + task.getName() + "'. Please verify.");
        notificationData.put("recipientId", adminId);
        notificationData.put("isRead", false);
        notificationData.put("timestamp", FieldValue.serverTimestamp());

        db.collection("Notifications").add(notificationData)
                .addOnSuccessListener(documentReference -> {
                    setLoading(false);
                    Toast.makeText(this, "Task marked as complete and admin notified!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, "Task completed but failed to notify admin.", Toast.LENGTH_LONG).show();
                });
    }

    private void updateUI() {
        if (textNoTasksStaff != null) {
            textNoTasksStaff.setVisibility(taskList.isEmpty() ? View.VISIBLE : View.GONE);
        }
        if (staffTasksRecyclerView != null) {
            staffTasksRecyclerView.setVisibility(taskList.isEmpty() ? View.GONE : View.VISIBLE);
        }
    }

    private void setLoading(boolean isLoading) {
        if (progressBarStaff != null) {
            progressBarStaff.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        }
    }
}
