package com.example.sparktask;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddTaskActivity extends AppCompatActivity {

    private EditText inputName, inputTask, inputStartDate, inputDueDate, inputTime, inputEmail;
    private Button btnSubmit;
    private ImageView btnBack;
    private ProgressBar progressBar;
    private TextView textTitle;

    private FirebaseFirestore db;
    private String existingTaskId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        db = FirebaseFirestore.getInstance();

        inputName = findViewById(R.id.inputName);
        inputTask = findViewById(R.id.inputTask);
        inputStartDate = findViewById(R.id.inputStartDate);
        inputDueDate = findViewById(R.id.inputDueDate);
        inputTime = findViewById(R.id.inputTime);
        inputEmail = findViewById(R.id.inputEmail);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);
        textTitle = findViewById(R.id.textTitle);

        setupListeners();

        if (getIntent().hasExtra("TASK_ID")) {
            existingTaskId = getIntent().getStringExtra("TASK_ID");
            textTitle.setText("EDIT TASK");
            btnSubmit.setText("Update Task");
            loadExistingTaskData();
        }
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> onBackPressed());
        btnSubmit.setOnClickListener(v -> validateAndSaveTask());
        inputStartDate.setOnClickListener(v -> showDatePickerDialog(inputStartDate));
        inputDueDate.setOnClickListener(v -> showDatePickerDialog(inputDueDate));
        inputTime.setOnClickListener(v -> showTimePickerDialog());
    }

    private void showDatePickerDialog(final EditText dateField) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(selectedYear, selectedMonth, selectedDay);
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    dateField.setText(sdf.format(selectedDate.getTime()));
                }, year, month, day);

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void showTimePickerDialog() {
        final Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, selectedHour, selectedMinute) -> {
                    String time = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute);
                    inputTime.setText(time);
                }, hour, minute, true); // true for 24-hour format

        timePickerDialog.show();
    }

    private void validateAndSaveTask() {
        String name = inputName.getText().toString().trim();
        String taskDescription = inputTask.getText().toString().trim();
        String startDate = inputStartDate.getText().toString().trim();
        String dueDate = inputDueDate.getText().toString().trim();
        String time = inputTime.getText().toString().trim();
        String email = inputEmail.getText().toString().trim();

        if (name.isEmpty()) { inputName.setError("Task name is required"); inputName.requestFocus(); return; }
        if (taskDescription.isEmpty()) { inputTask.setError("Task description is required"); inputTask.requestFocus(); return; }
        if (startDate.isEmpty()) { Toast.makeText(this, "Please select a start date", Toast.LENGTH_SHORT).show(); return; }
        if (dueDate.isEmpty()) { Toast.makeText(this, "Please select a due date", Toast.LENGTH_SHORT).show(); return; }
        if (time.isEmpty()) { Toast.makeText(this, "Please select a time", Toast.LENGTH_SHORT).show(); return; }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) { inputEmail.setError("Enter a valid staff email"); inputEmail.requestFocus(); return; }

        setLoading(true);

        db.collection("Users")
                .whereEqualTo("email", email)
                .whereEqualTo("role", "staff")
                .limit(1)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        String staffId = task.getResult().getDocuments().get(0).getId();
                        saveTaskToFirestore(name, taskDescription, startDate, dueDate, time, email, staffId);
                    } else {
                        setLoading(false);
                        Toast.makeText(AddTaskActivity.this, "Staff with this email not found or is not a staff member.", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveTaskToFirestore(String name, String desc, String startDate, String dueDate, String time, String email, String staffId) {
        Map<String, Object> taskData = new HashMap<>();
        taskData.put("name", name);
        taskData.put("taskDescription", desc);
        taskData.put("startDate", startDate);
        taskData.put("dueDate", dueDate);
        taskData.put("time", time);
        taskData.put("assignedToEmail", email);
        taskData.put("assignedToId", staffId);
        taskData.put("assignedById", FirebaseAuth.getInstance().getCurrentUser().getUid());

        DocumentReference taskRef;
        if (existingTaskId != null) {
            taskRef = db.collection("Tasks").document(existingTaskId);
        } else {
            taskRef = db.collection("Tasks").document();
            taskData.put("status", "pending");
            taskData.put("createdAt", FieldValue.serverTimestamp());
        }

        taskRef.set(taskData, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);
                    Toast.makeText(this, "Task " + (existingTaskId != null ? "updated" : "added") + " successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, "Error saving task: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void loadExistingTaskData() {
        setLoading(true);
        db.collection("Tasks").document(existingTaskId).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                inputName.setText(documentSnapshot.getString("name"));
                inputTask.setText(documentSnapshot.getString("taskDescription"));
                inputStartDate.setText(documentSnapshot.getString("startDate"));
                inputDueDate.setText(documentSnapshot.getString("dueDate"));
                inputTime.setText(documentSnapshot.getString("time"));
                inputEmail.setText(documentSnapshot.getString("assignedToEmail"));
            } else {
                Toast.makeText(this, "Task data not found.", Toast.LENGTH_SHORT).show();
                finish();
            }
            setLoading(false);
        }).addOnFailureListener(e -> {
            setLoading(false);
            Toast.makeText(this, "Failed to load task.", Toast.LENGTH_SHORT).show();
        });
    }

    private void setLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            btnSubmit.setEnabled(false);
        } else {
            progressBar.setVisibility(View.GONE);
            btnSubmit.setEnabled(true);
        }
    }
}
