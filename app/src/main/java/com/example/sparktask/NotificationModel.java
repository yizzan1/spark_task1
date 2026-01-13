package com.example.sparktask;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class NotificationModel {
    private String documentId; // Untuk rujukan pemadaman
    private String title;
    private String message;
    private String userId; // ID penerima (Admin)
    private boolean isRead;
    private Date timestamp; // Guna java.util.Date untuk @ServerTimestamp

    public NotificationModel() {
        // Konstruktor kosong diperlukan oleh Firestore
    }

    // Getter dan Setter
    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    @ServerTimestamp // Firestore akan mengisi ini secara automatik
    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
}
