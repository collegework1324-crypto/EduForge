package com.eduforge.model;

public class Example {
    private int id;
    private int topicId;
    private String title;
    private String codeOrText;
    private String explanation;
    private String language;

    public Example() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTopicId() { return topicId; }
    public void setTopicId(int topicId) { this.topicId = topicId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCodeOrText() { return codeOrText; }
    public void setCodeOrText(String codeOrText) { this.codeOrText = codeOrText; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
}
