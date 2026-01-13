package com.example.sparktask;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;
import java.util.Random;

public class StaffTaskAdapter extends RecyclerView.Adapter<StaffTaskAdapter.TaskViewHolder> {

    private final List<TaskModel> taskList;
    private final Context context;
    private final TaskInteractionListener listener;
    private final int[] colors = {0xFFE8D5FF, 0xFFFFD6E8, 0xFFFFF6C5, 0xFFC5FFF8, 0xFFD6FFDA};

    public interface TaskInteractionListener {
        void onVerifyClick(TaskModel task);
        void onUploadClick(TaskModel task, int position);
    }

    public StaffTaskAdapter(List<TaskModel> taskList, Context context, TaskInteractionListener listener) {
        this.taskList = taskList;
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.staff_task_item, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskModel task = taskList.get(position);

        holder.taskName.setText(task.getName());
        holder.taskDescription.setText(task.getTaskDescription());
        holder.taskDates.setText("Start: " + task.getStartDate() + " | Due: " + task.getDueDate());
        holder.taskTime.setText(task.getTime());
        holder.cardView.setCardBackgroundColor(getRandomColor());

        // Set listener for the new upload button
        holder.btnUploadProof.setOnClickListener(v -> {
            if (listener != null) {
                listener.onUploadClick(task, position);
            }
        });

        // Control the state of the verify button and thumbnail based on proofUrl
        if (task.getProofUrl() != null && !task.getProofUrl().isEmpty()) {
            // If proof exists: enable verify button, show thumbnail, and change button text
            holder.iconVerify.setEnabled(true);
            holder.iconVerify.setAlpha(1.0f); // Make it fully visible
            holder.btnUploadProof.setText("Re-upload");

            holder.imageProofThumbnail.setVisibility(View.VISIBLE);
            Glide.with(context)
                    .load(task.getProofUrl())
                    .centerCrop()
                    .into(holder.imageProofThumbnail);
        } else {
            // If no proof: disable verify button, hide thumbnail
            holder.iconVerify.setEnabled(false);
            holder.iconVerify.setAlpha(0.3f); // Make it look faded
            holder.btnUploadProof.setText("Upload Proof");
            holder.imageProofThumbnail.setVisibility(View.GONE);
        }

        // Set listener for verify icon (it only works if enabled)
        holder.iconVerify.setOnClickListener(v -> {
            if (listener != null && holder.iconVerify.isEnabled()) {
                listener.onVerifyClick(task);
            }
        });
    }

    private int getRandomColor() {
        return colors[new Random().nextInt(colors.length)];
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    // ViewHolder now includes references to the new UI elements
    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView taskName, taskDescription, taskDates, taskTime;
        ImageView iconVerify, imageProofThumbnail;
        Button btnUploadProof;
        CardView cardView;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            taskName = itemView.findViewById(R.id.taskName);
            taskDescription = itemView.findViewById(R.id.taskDescription);
            taskDates = itemView.findViewById(R.id.taskDates);
            taskTime = itemView.findViewById(R.id.taskTime);
            iconVerify = itemView.findViewById(R.id.iconVerify);
            cardView = (CardView) itemView;
            // Get references to new UI elements
            btnUploadProof = itemView.findViewById(R.id.btnUploadProof);
            imageProofThumbnail = itemView.findViewById(R.id.imageProofThumbnail);
        }
    }
}
