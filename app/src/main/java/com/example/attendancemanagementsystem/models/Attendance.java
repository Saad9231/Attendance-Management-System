package com.example.attendancemanagementsystem.models;

import com.google.gson.annotations.SerializedName;

public class Attendance {
    @SerializedName("id")
    private String id;
    
    @SerializedName("session_id")
    private String sessionId;
    
    @SerializedName("student_id")
    private String studentId;
    
    @SerializedName("status")
    private String status; // "PRESENT", "ABSENT"
    
    @SerializedName("marked_at")
    private String markedAt;

    public Attendance() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getMarkedAt() { return markedAt; }
    public void setMarkedAt(String markedAt) { this.markedAt = markedAt; }
}
