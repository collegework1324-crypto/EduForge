package com.eduforge.model;

import java.sql.Timestamp;
import java.util.List;

public class Question {
    private int id;
    private int topicId;
    private String questionType; // MCQ, OUTPUT_PREDICTION, DEBUGGING, COMPLETE_CODE, PROGRAMMING
    private String questionText;
    private String difficulty; // EASY, MEDIUM, HARD
    private String codeSnippet;
    private String explanation;
    private Timestamp createdAt;

    // Associated details
    private List<MCQOption> options;
    private CodingDetail codingDetail;

    // Display fields
    private String topicTitle;
    private String subjectName;

    public Question() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTopicId() { return topicId; }
    public void setTopicId(int topicId) { this.topicId = topicId; }

    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getCodeSnippet() { return codeSnippet; }
    public void setCodeSnippet(String codeSnippet) { this.codeSnippet = codeSnippet; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public List<MCQOption> getOptions() { return options; }
    public void setOptions(List<MCQOption> options) { this.options = options; }

    public CodingDetail getCodingDetail() { return codingDetail; }
    public void setCodingDetail(CodingDetail codingDetail) { this.codingDetail = codingDetail; }

    public String getTopicTitle() { return topicTitle; }
    public void setTopicTitle(String topicTitle) { this.topicTitle = topicTitle; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
}
