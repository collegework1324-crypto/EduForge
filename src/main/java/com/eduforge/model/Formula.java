package com.eduforge.model;

public class Formula {
    private int id;
    private int topicId;
    private String title;
    private String formulaText;
    private String explanation;

    public Formula() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTopicId() { return topicId; }
    public void setTopicId(int topicId) { this.topicId = topicId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getFormulaText() { return formulaText; }
    public void setFormulaText(String formulaText) { this.formulaText = formulaText; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
}
