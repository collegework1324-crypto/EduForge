package com.eduforge.service;

import com.eduforge.dao.TopicDAO;
import com.eduforge.model.Topic;

import java.util.ArrayList;
import java.util.List;

public class RecommendationService {

    private TopicDAO topicDAO = new TopicDAO();

    public static class RecommendationItem {
        private Topic topic;
        private String recommendationMessage;
        private String actionUrl;

        public RecommendationItem(Topic topic, String recommendationMessage, String actionUrl) {
            this.topic = topic;
            this.recommendationMessage = recommendationMessage;
            this.actionUrl = actionUrl;
        }

        public Topic getTopic() { return topic; }
        public String getRecommendationMessage() { return recommendationMessage; }
        public String getActionUrl() { return actionUrl; }
    }

    public List<RecommendationItem> getRecommendationsForStudent(int userId) {
        List<RecommendationItem> recommendations = new ArrayList<>();
        List<Topic> weakTopics = topicDAO.getWeakTopicsForStudent(userId);

        for (Topic t : weakTopics) {
            String msg = String.format("Recommended: Practice 10 more questions on %s (Current Accuracy: %.1f%%)",
                    t.getTitle(), t.getUserAccuracy());
            String url = "practice?topicId=" + t.getId();
            recommendations.add(new RecommendationItem(t, msg, url));
        }

        if (recommendations.isEmpty()) {
            // If student has no weak topics, recommend next unread topic or general practice
            List<Topic> allTopics = topicDAO.getAllTopics();
            if (!allTopics.isEmpty()) {
                Topic sample = allTopics.get(0);
                String msg = "Great progress! Recommended: Challenge yourself with MCQs on " + sample.getTitle();
                String url = "practice?topicId=" + sample.getId();
                recommendations.add(new RecommendationItem(sample, msg, url));
            }
        }

        return recommendations;
    }
}
