package com.example.sparktask;

// import android.media.Ringtone; // <-- BUANG IMPORT INI
// import android.media.RingtoneManager; // <-- BUANG IMPORT INI
// import android.net.Uri; // <-- BUANG IMPORT INI
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class StaffNotificationActivity extends AppCompatActivity {

    private ImageView btnBack;
    private RecyclerView recyclerView;
    private TextView textNoNotification;
    private ProgressBar progressBar;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private NotificationAdapter adapter;
    private List<NotificationModel> notificationList;
    private ListenerRegistration notificationListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_notification);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        btnBack = findViewById(R.id.btnBackStaff);
        recyclerView = findViewById(R.id.recyclerNotificationsStaff);
        textNoNotification = findViewById(R.id.textNoNotificationStaff);
        progressBar = findViewById(R.id.progressBarNotificationsStaff);

        setupRecyclerView();

        btnBack.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        notificationList = new ArrayList<>();
        adapter = new NotificationAdapter(notificationList, this, this::showDeleteConfirmationDialog);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        recyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
    }

    private void loadNotifications() {
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        setLoading(true);

        String currentStaffId = mAuth.getCurrentUser().getUid();

        if (notificationListener != null) {
            notificationListener.remove();
        }

        notificationListener = db.collection("Notifications")
                .whereEqualTo("recipientId", currentStaffId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, e) -> {
                    setLoading(false);
                    if (e != null) {
                        if ("FAILED_PRECONDITION".equals(e.getCode().toString())) {
                            Toast.makeText(this, "Query requires an index. Check Logcat for the URL.", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                        return;
                    }

                    if (snapshots != null) {
                        for (DocumentChange dc : snapshots.getDocumentChanges()) {
                            switch (dc.getType()) {
                                case ADDED:
                                    NotificationModel newNotification = dc.getDocument().toObject(NotificationModel.class);
                                    newNotification.setDocumentId(dc.getDocument().getId());
                                    // Guna stream untuk elak duplikasi
                                    if (notificationList.stream().noneMatch(n -> n.getDocumentId().equals(newNotification.getDocumentId()))) {
                                        notificationList.add(0, newNotification);
                                        adapter.notifyItemInserted(0);
                                        // Panggilan playNotificationSound() telah dibuang dari sini
                                    }
                                    break;
                                case REMOVED:
                                    String removedDocId = dc.getDocument().getId();
                                    for (int i = 0; i < notificationList.size(); i++) {
                                        if (notificationList.get(i).getDocumentId().equals(removedDocId)) {
                                            notificationList.remove(i);
                                            adapter.notifyItemRemoved(i);
                                            break;
                                        }
                                    }
                                    break;
                            }
                        }
                        updateUI();
                    }
                });
    }

    // ===== FUNGSI playNotificationSound() TELAH DIBUANG SEPENUHNYA =====

    private void deleteNotification(NotificationModel notification) {
        if (notification == null || notification.getDocumentId() == null) {
            Toast.makeText(this, "Cannot delete notification: Missing ID", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("Notifications").document(notification.getDocumentId())
                .delete()
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Notification deleted", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to delete notification: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void showDeleteConfirmationDialog(NotificationModel notification) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Notification")
                .setMessage("Are you sure you want to delete this notification?")
                .setPositiveButton("Delete", (dialog, which) -> deleteNotification(notification))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateUI() {
        if (notificationList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            textNoNotification.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            textNoNotification.setVisibility(View.GONE);
        }
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadNotifications();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (notificationListener != null) {
            notificationListener.remove();
        }
    }
}
