package com.eduforge.model;

import java.sql.Timestamp;

public class Badge {
    private int id;
    private String code;
    private String title;
    private String description;
    private String icon;
    private int xpThreshold;
    private String conditionType;

    // Display fields
    private boolean isEarned;
    private Timestamp awardedAt;

    public Badge() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public int getXpThreshold() { return xpThreshold; }
    public void setXpThreshold(int xpThreshold) { this.xpThreshold = xpThreshold; }

    public String getConditionType() { return conditionType; }
    public void setConditionType(String conditionType) { this.conditionType = conditionType; }

    public boolean isEarned() { return isEarned; }
    public void setEarned(boolean earned) { isEarned = earned; }

    public Timestamp getAwardedAt() { return awardedAt; }
    public void setAwardedAt(Timestamp awardedAt) { this.awardedAt = awardedAt; }
}
