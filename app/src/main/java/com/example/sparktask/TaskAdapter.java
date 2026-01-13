// File: TaskAdapter.java
package com.example.sparktask;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private final List<TaskModel> taskList;
    private final Context context;
    private final List<Integer> colorCodes;

    public TaskAdapter(List<TaskModel> taskList, Context context) {
        this.taskList = taskList;
        this.context = context;

        // Initialize the color list once for efficiency
        colorCodes = new ArrayList<>();
        colorCodes.add(R.color.pastel_pink);
        colorCodes.add(R.color.pastel_yellow);
        colorCodes.add(R.color.pastel_green);
        colorCodes.add(R.color.pastel_blue);
        colorCodes.add(R.color.pastel_purple);
        colorCodes.add(R.color.pastel_orange);
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.task_item, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskModel task = taskList.get(position);

        // Populate the UI with data
        holder.taskName.setText(task.getName());
        holder.taskDescription.setText(task.getTaskDescription());
        holder.taskDate.setText("Due: " + task.getDueDate());
        holder.taskTime.setText(task.getTime());

        // ▼▼▼ NEW LOGIC FOR STATUS AND COLOR ▼▼▼
        if ("completed".equals(task.getStatus())) {
            // This task is waiting for admin verification
            holder.taskStatus.setVisibility(View.VISIBLE);
            holder.taskStatus.setText("Awaiting Verification");
            holder.cardView.setCardBackgroundColor(ContextCompat.getColor(context, getRandomColor())); // A distinct color
        } else {
            // This is a normal pending task
            holder.taskStatus.setVisibility(View.GONE); // Hide status text for pending tasks
            holder.cardView.setCardBackgroundColor(ContextCompat.getColor(context, getRandomColor()));
        }
        // ▲▲▲ END OF NEW LOGIC ▲▲▲

        // ▼▼▼ CLICK LISTENER FOR THE ENTIRE CARD ▼▼▼
        // This is how the admin navigates to the new detail page
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, AdminTaskDetailActivity.class);
            // Pass the unique ID of the task to the detail activity
            intent.putExtra("TASK_ID", task.getDocumentId());
            context.startActivity(intent);
        });
        // ▲▲▲ END OF CLICK LISTENER ▲▲▲

        // Edit button functionality (preserved from your original code)
        holder.iconEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddTaskActivity.class);
            intent.putExtra("TASK_ID", task.getDocumentId());
            context.startActivity(intent);
        });

        // Delete button functionality (preserved from your original code)
        holder.iconDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Task")
                    .setMessage("Are you sure you want to delete this task?")
                    .setPositiveButton("Yes", (dialog, which) -> deleteTask(task.getDocumentId()))
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    private void deleteTask(String taskId) {
        FirebaseFirestore.getInstance().collection("Tasks").document(taskId)
                .delete()
                .addOnSuccessListener(aVoid -> Toast.makeText(context, "Task deleted", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(context, "Error deleting task", Toast.LENGTH_SHORT).show());
    }

    private int getRandomColor() {
        return colorCodes.get(new Random().nextInt(colorCodes.size()));
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    // ViewHolder is updated to include the new taskStatus TextView
    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView taskName, taskDescription, taskDate, taskTime;
        TextView taskStatus; // New TextView for the verification status
        ImageView iconEdit, iconDelete;
        CardView cardView;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            taskName = itemView.findViewById(R.id.taskNameLabel);
            taskDescription = itemView.findViewById(R.id.taskDescription);
            taskDate = itemView.findViewById(R.id.taskDate);
            taskTime = itemView.findViewById(R.id.taskTime);
            iconEdit = itemView.findViewById(R.id.iconEdit);
            iconDelete = itemView.findViewById(R.id.iconDelete);
            cardView = itemView.findViewById(R.id.taskCard);
            taskStatus = itemView.findViewById(R.id.taskStatus); // Get reference from layout
        }
    }
}
