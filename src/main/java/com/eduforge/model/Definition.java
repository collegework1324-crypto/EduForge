package com.eduforge.model;

public class Definition {
    private int id;
    private int topicId;
    private String term;
    private String definition;
    private String importance; // HIGH, MEDIUM, LOW

    public Definition() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTopicId() { return topicId; }
    public void setTopicId(int topicId) { this.topicId = topicId; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public String getDefinition() { return definition; }
    public void setDefinition(String definition) { this.definition = definition; }

    public String getImportance() { return importance; }
    public void setImportance(String importance) { this.importance = importance; }
}
