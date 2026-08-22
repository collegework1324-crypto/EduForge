package com.eduforge.model;

import java.sql.Timestamp;
import java.util.List;

public class LearningContent {
    private int id;
    private int topicId;
    private String conceptExplanation;
    private String simpleExplanation;
    private String summary;
    private Timestamp createdAt;

    // Associated learning entities
    private List<Definition> definitions;
    private List<Example> examples;
    private List<Formula> formulas;
    private List<ImportantPoint> importantPoints;

    public LearningContent() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTopicId() { return topicId; }
    public void setTopicId(int topicId) { this.topicId = topicId; }

    public String getConceptExplanation() { return conceptExplanation; }
    public void setConceptExplanation(String conceptExplanation) { this.conceptExplanation = conceptExplanation; }

    public String getSimpleExplanation() { return simpleExplanation; }
    public void setSimpleExplanation(String simpleExplanation) { this.simpleExplanation = simpleExplanation; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public List<Definition> getDefinitions() { return definitions; }
    public void setDefinitions(List<Definition> definitions) { this.definitions = definitions; }

    public List<Example> getExamples() { return examples; }
    public void setExamples(List<Example> examples) { this.examples = examples; }

    public List<Formula> getFormulas() { return formulas; }
    public void setFormulas(List<Formula> formulas) { this.formulas = formulas; }

    public List<ImportantPoint> getImportantPoints() { return importantPoints; }
    public void setImportantPoints(List<ImportantPoint> importantPoints) { this.importantPoints = importantPoints; }
}
