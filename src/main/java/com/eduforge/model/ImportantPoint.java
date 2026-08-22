package com.eduforge.model;

public class ImportantPoint {
    private int id;
    private int topicId;
    private String pointText;
    private int pointOrder;

    public ImportantPoint() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTopicId() { return topicId; }
    public void setTopicId(int topicId) { this.topicId = topicId; }

    public String getPointText() { return pointText; }
    public void setPointText(String pointText) { this.pointText = pointText; }

    public int getPointOrder() { return pointOrder; }
    public void setPointOrder(int pointOrder) { this.pointOrder = pointOrder; }
}
