package com.eduforge.model;

import java.sql.Timestamp;

public class Course {
    private int id;
    private String code;
    private String name;
    private String description;
    private String icon;
    private Timestamp createdAt;
    private int semesterCount;

    public Course() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public int getSemesterCount() { return semesterCount; }
    public void setSemesterCount(int semesterCount) { this.semesterCount = semesterCount; }
}
