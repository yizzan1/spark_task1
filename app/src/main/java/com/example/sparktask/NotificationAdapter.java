package com.example.sparktask;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private List<NotificationModel> notificationList;
    private Context context;
    private OnNotificationDeleteListener deleteListener;

    // Interface untuk berkomunikasi dengan Activity
    public interface OnNotificationDeleteListener {
        void onDeleteClick(NotificationModel notification);
    }

    public NotificationAdapter(List<NotificationModel> notificationList, Context context, OnNotificationDeleteListener listener) {
        this.notificationList = notificationList;
        this.context = context;
        this.deleteListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.notification_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NotificationModel item = notificationList.get(position);

        holder.title.setText(item.getTitle());
        holder.message.setText(item.getMessage());

        if (item.getTimestamp() != null) {
            holder.timestamp.setText(
                    new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                            .format(item.getTimestamp())
            );
        } else {
            holder.timestamp.setText("Just now");
        }

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDeleteClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, message, timestamp;
        ImageView btnDelete, iconNotification;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.notificationTitle);
            message = itemView.findViewById(R.id.notificationMessage);
            timestamp = itemView.findViewById(R.id.notificationTimestamp);
            btnDelete = itemView.findViewById(R.id.btnDeleteNotification);
            iconNotification = itemView.findViewById(R.id.iconNotification);
        }
    }
}
