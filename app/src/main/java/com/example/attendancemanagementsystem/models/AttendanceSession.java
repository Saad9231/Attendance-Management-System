package com.example.attendancemanagementsystem.models;

import com.google.gson.annotations.SerializedName;

public class AttendanceSession {
    @SerializedName("id")
    private String id;
    
    @SerializedName("class_id")
    private String classId;
    
    @SerializedName("subject_id")
    private String subjectId;
    
    @SerializedName("teacher_id")
    private String teacherId;
    
    @SerializedName("qr_token")
    private String qrToken;
    
    @SerializedName("started_at")
    private String startedAt;
    
    @SerializedName("expires_at")
    private String expiresAt;
    
    @SerializedName("status")
    private String status; // "ACTIVE", "EXPIRED", "CLOSED"

    public AttendanceSession() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }
    public String getSubjectId() { return subjectId; }
    public void setSubjectId(String subjectId) { this.subjectId = subjectId; }
    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }
    public String getQrToken() { return qrToken; }
    public void setQrToken(String qrToken) { this.qrToken = qrToken; }
    public String getStartedAt() { return startedAt; }
    public void setStartedAt(String startedAt) { this.startedAt = startedAt; }
    public String getExpiresAt() { return expiresAt; }
    public void setExpiresAt(String expiresAt) { this.expiresAt = expiresAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
