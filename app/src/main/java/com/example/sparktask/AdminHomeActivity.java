// File: AdminHomeActivity.java
package com.example.sparktask;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AdminHomeActivity extends AppCompatActivity {

    private static final String TAG = "AdminHomeActivity";

    private FrameLayout btnAddTask;
    private ImageView iconNotification, iconSettings;
    private RecyclerView tasksRecyclerView;
    private TextView textNoTasks;

    private FirebaseFirestore db;
    private TaskAdapter taskAdapter;
    private List<TaskModel> taskList;
    private ListenerRegistration taskListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);

        db = FirebaseFirestore.getInstance();

        btnAddTask = findViewById(R.id.btnAddTask);
        iconNotification = findViewById(R.id.iconNotification);
        iconSettings = findViewById(R.id.iconSettings);
        tasksRecyclerView = findViewById(R.id.tasksRecyclerView);
        textNoTasks = findViewById(R.id.textNoTasks);

        setupRecyclerView();
        setupListeners();
    }

    private void setupRecyclerView() {
        taskList = new ArrayList<>();
        taskAdapter = new TaskAdapter(taskList, this);
        tasksRecyclerView.setLayoutManager(new GridLayoutManager(this, 2)); // Your 2-column grid layout
        tasksRecyclerView.setAdapter(taskAdapter);
    }

    private void setupListeners() {
        btnAddTask.setOnClickListener(v -> {
            startActivity(new Intent(AdminHomeActivity.this, AddTaskActivity.class));
        });

        iconNotification.setOnClickListener(v -> {
            startActivity(new Intent(AdminHomeActivity.this, AdminNotificationActivity.class));
        });

        iconSettings.setOnClickListener(v -> {
            startActivity(new Intent(AdminHomeActivity.this, ProfileActivity.class));
        });
    }

    private void loadTasksWithRealtimeUpdates() {
        Log.d(TAG, "Setting up Firestore listener for tasks.");

        if (taskListener != null) {
            taskListener.remove();
        }

        // ▼▼▼ QUERY HAS BEEN UPDATED ▼▼▼
        // Fetch tasks that are either 'pending' or 'completed' for verification.
        // Order by status to show 'completed' tasks first.
        Query query = db.collection("Tasks")
                .whereIn("status", Arrays.asList("pending", "completed"))
                .orderBy("status", Query.Direction.ASCENDING); // "completed" comes before "pending" alphabetically
        // ▲▲▲ QUERY HAS BEEN UPDATED ▲▲▲

        taskListener = query.addSnapshotListener((value, error) -> {
            if (error != null) {
                // Specifically check for the index error, which is common with new queries
                if ("FAILED_PRECONDITION".equals(error.getCode().toString())) {
                    Log.e(TAG, "Firestore index missing! Check Logcat for the link to create it.", error);
                    Toast.makeText(this, "CRITICAL: A Firestore index is required. Please check Logcat for the link to create it.", Toast.LENGTH_LONG).show();
                } else {
                    Log.e(TAG, "Listen failed.", error);
                    Toast.makeText(this, "Error loading tasks: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
                return;
            }

            if (value != null) {
                Log.d(TAG, "Data received. Number of documents: " + value.size());
                taskList.clear();
                for (QueryDocumentSnapshot doc : value) {
                    TaskModel task = doc.toObject(TaskModel.class);
                    task.setDocumentId(doc.getId());
                    taskList.add(task);
                }
                taskAdapter.notifyDataSetChanged();

                if (taskList.isEmpty()) {
                    textNoTasks.setVisibility(View.VISIBLE);
                    tasksRecyclerView.setVisibility(View.GONE);
                } else {
                    textNoTasks.setVisibility(View.GONE);
                    tasksRecyclerView.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Load or refresh the data every time the activity becomes visible
        loadTasksWithRealtimeUpdates();
    }

    @Override
    protected void onStop() {
        super.onStop();
        // Stop listening to Firestore updates when the activity is not visible to save resources
        if (taskListener != null) {
            taskListener.remove();
            Log.d(TAG, "Task listener removed.");
        }
    }
}
