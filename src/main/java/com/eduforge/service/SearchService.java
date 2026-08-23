package com.eduforge.service;

import com.eduforge.util.DBConnectionUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SearchService {

    public static class SearchResultItem {
        private String category; // Course, Subject, Topic, Definition, Question
        private String title;
        private String snippet;
        private String linkUrl;

        public SearchResultItem(String category, String title, String snippet, String linkUrl) {
            this.category = category;
            this.title = title;
            this.snippet = snippet;
            this.linkUrl = linkUrl;
        }

        public String getCategory() { return category; }
        public String getTitle() { return title; }
        public String getSnippet() { return snippet; }
        public String getLinkUrl() { return linkUrl; }
    }

    public List<SearchResultItem> search(String query) {
        List<SearchResultItem> results = new ArrayList<>();
        if (query == null || query.trim().length() < 2) return results;

        String searchTerm = "%" + query.trim() + "%";

        try (Connection conn = DBConnectionUtil.getConnection()) {

            // Search Courses
            String courseSql = "SELECT id, name, description FROM courses WHERE name LIKE ? OR description LIKE ? LIMIT 5";
            try (PreparedStatement ps = conn.prepareStatement(courseSql)) {
                ps.setString(1, searchTerm);
                ps.setString(2, searchTerm);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        results.add(new SearchResultItem("Course", rs.getString("name"),
                                rs.getString("description"), "courses"));
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }

            // Search Subjects
            String subjectSql = "SELECT id, name, description FROM subjects WHERE name LIKE ? OR description LIKE ? LIMIT 5";
            try (PreparedStatement ps = conn.prepareStatement(subjectSql)) {
                ps.setString(1, searchTerm);
                ps.setString(2, searchTerm);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        results.add(new SearchResultItem("Subject", rs.getString("name"),
                                rs.getString("description"), "topics?subjectId=" + rs.getInt("id")));
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }

            // Search Topics
            String topicSql = "SELECT id, title, description FROM topics WHERE title LIKE ? OR description LIKE ? LIMIT 5";
            try (PreparedStatement ps = conn.prepareStatement(topicSql)) {
                ps.setString(1, searchTerm);
                ps.setString(2, searchTerm);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        results.add(new SearchResultItem("Topic", rs.getString("title"),
                                rs.getString("description"), "learn?topicId=" + rs.getInt("id")));
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }

            // Search Definitions
            String defSql = "SELECT d.id, d.term, d.definition, d.topic_id, t.title AS topic_title FROM definitions d JOIN topics t ON d.topic_id = t.id WHERE d.term LIKE ? OR d.definition LIKE ? LIMIT 5";
            try (PreparedStatement ps = conn.prepareStatement(defSql)) {
                ps.setString(1, searchTerm);
                ps.setString(2, searchTerm);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        results.add(new SearchResultItem("Definition", rs.getString("term") + " (in " + rs.getString("topic_title") + ")",
                                rs.getString("definition"), "learn?topicId=" + rs.getInt("topic_id")));
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return results;
    }
}
