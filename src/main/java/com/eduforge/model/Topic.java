package com.eduforge.model;

import java.sql.Timestamp;

public class Topic {
    private int id;
    private int subjectId;
    private int topicOrder;
    private String title;
    private String description;
    private Timestamp createdAt;

    // Display fields
    private String subjectName;
    private String courseName;
    private String semesterName;
    private double userAccuracy;
    private boolean isRead;
    private String status;

    public Topic() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getSubjectId() { return subjectId; }
    public void setSubjectId(int subjectId) { this.subjectId = subjectId; }

    public int getTopicOrder() { return topicOrder; }
    public void setTopicOrder(int topicOrder) { this.topicOrder = topicOrder; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getSemesterName() { return semesterName; }
    public void setSemesterName(String semesterName) { this.semesterName = semesterName; }

    public double getUserAccuracy() { return userAccuracy; }
    public void setUserAccuracy(double userAccuracy) { this.userAccuracy = userAccuracy; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
