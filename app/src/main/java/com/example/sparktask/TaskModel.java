// File: TaskModel.java
package com.example.sparktask;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class TaskModel {
    // Existing fields
    private String documentId;
    private String taskDescription;
    private String status;
    private Date createdAt;
    private String name;
    private String startDate;
    private String dueDate;
    private String time;
    private String assignedToEmail;
    private String assignedToId;
    private String assignedById;

    // ----- NEW FIELD TO BE ADDED -----
    private String proofUrl; // This will store the URL from Cloudinary

    // Empty constructor (required by Firestore)
    public TaskModel() {
    }

    // --- Existing Getters and Setters ---
    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getTaskDescription() { return taskDescription; }
    public void setTaskDescription(String taskDescription) { this.taskDescription = taskDescription; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @ServerTimestamp
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getAssignedToEmail() { return assignedToEmail; }
    public void setAssignedToEmail(String assignedToEmail) { this.assignedToEmail = assignedToEmail; }

    public String getAssignedToId() { return assignedToId; }
    public void setAssignedToId(String assignedToId) { this.assignedToId = assignedToId; }

    public String getAssignedById() { return assignedById; }
    public void setAssignedById(String assignedById) { this.assignedById = assignedById; }

    // --- NEW GETTER AND SETTER FOR THE UPLOAD FEATURE ---
    public String getProofUrl() {
        return proofUrl;
    }
    public void setProofUrl(String proofUrl) {
        this.proofUrl = proofUrl;
    }
}
