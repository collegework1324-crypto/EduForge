package com.eduforge.dao;

import com.eduforge.model.PracticeAttempt;
import com.eduforge.model.StudentProgress;
import com.eduforge.util.DBConnectionUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProgressDAO {

    public StudentProgress getStudentTopicProgress(int userId, int topicId) {
        String sql = "SELECT stp.*, t.title AS topic_title, sub.name AS subject_name, sub.id AS subject_id " +
                     "FROM student_topic_progress stp " +
                     "JOIN topics t ON stp.topic_id = t.id " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "WHERE stp.user_id = ? AND stp.topic_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, topicId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapTopicProgress(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<StudentProgress> getAllTopicProgressForStudent(int userId) {
        List<StudentProgress> list = new ArrayList<>();
        String sql = "SELECT stp.*, t.title AS topic_title, sub.name AS subject_name, sub.id AS subject_id " +
                     "FROM student_topic_progress stp " +
                     "JOIN topics t ON stp.topic_id = t.id " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "WHERE stp.user_id = ? ORDER BY stp.last_accessed DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTopicProgress(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateTopicReadStatus(int userId, int topicId, boolean isRead) {
        String checkSql = "SELECT id FROM student_topic_progress WHERE user_id = ? AND topic_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setInt(1, userId);
            checkPs.setInt(2, topicId);
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next()) {
                    String updateSql = "UPDATE student_topic_progress SET is_read = ?, status = IF(status = 'NOT_STARTED', 'IN_PROGRESS', status) WHERE user_id = ? AND topic_id = ?";
                    try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                        updatePs.setBoolean(1, isRead);
                        updatePs.setInt(2, userId);
                        updatePs.setInt(3, topicId);
                        return updatePs.executeUpdate() > 0;
                    }
                } else {
                    String insertSql = "INSERT INTO student_topic_progress (user_id, topic_id, is_read, status) VALUES (?, ?, ?, 'IN_PROGRESS')";
                    try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                        insertPs.setInt(1, userId);
                        insertPs.setInt(2, topicId);
                        insertPs.setBoolean(3, isRead);
                        return insertPs.executeUpdate() > 0;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean recordPracticeSubmission(int userId, int topicId, boolean isCorrect) {
        StudentProgress progress = getStudentTopicProgress(userId, topicId);
        int attempted = (progress != null) ? progress.getQuestionsAttempted() + 1 : 1;
        int correct = (progress != null) ? (progress.getCorrectCount() + (isCorrect ? 1 : 0)) : (isCorrect ? 1 : 0);
        double accuracy = ((double) correct / attempted) * 100.0;
        String status = (accuracy >= 70.0 && attempted >= 3) ? "COMPLETED" : "IN_PROGRESS";

        String checkSql = "SELECT id FROM student_topic_progress WHERE user_id = ? AND topic_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setInt(1, userId);
            checkPs.setInt(2, topicId);
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next()) {
                    String updateSql = "UPDATE student_topic_progress SET questions_attempted = ?, correct_count = ?, accuracy = ?, status = ? WHERE user_id = ? AND topic_id = ?";
                    try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                        updatePs.setInt(1, attempted);
                        updatePs.setInt(2, correct);
                        updatePs.setDouble(3, accuracy);
                        updatePs.setString(4, status);
                        updatePs.setInt(5, userId);
                        updatePs.setInt(6, topicId);
                        return updatePs.executeUpdate() > 0;
                    }
                } else {
                    String insertSql = "INSERT INTO student_topic_progress (user_id, topic_id, is_read, questions_attempted, correct_count, accuracy, status) VALUES (?, ?, FALSE, ?, ?, ?, ?)";
                    try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                        insertPs.setInt(1, userId);
                        insertPs.setInt(2, topicId);
                        insertPs.setInt(3, attempted);
                        insertPs.setInt(4, correct);
                        insertPs.setDouble(5, accuracy);
                        insertPs.setString(6, status);
                        return insertPs.executeUpdate() > 0;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean recordPracticeAttempt(PracticeAttempt attempt) {
        String sql = "INSERT INTO practice_attempts (user_id, question_id, selected_option_id, user_answer, is_correct, xp_earned) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attempt.getUserId());
            ps.setInt(2, attempt.getQuestionId());
            if (attempt.getSelectedOptionId() != null) ps.setInt(3, attempt.getSelectedOptionId()); else ps.setNull(3, Types.INTEGER);
            ps.setString(4, attempt.getUserAnswer());
            ps.setBoolean(5, attempt.isCorrect());
            ps.setInt(6, attempt.getXpEarned());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public double getSubjectProgressPercentage(int userId, int subjectId) {
        String sql = "SELECT " +
                     "  (COUNT(CASE WHEN stp.status = 'COMPLETED' THEN 1 END) * 100.0 / COUNT(t.id)) AS progress_pct " +
                     "FROM topics t " +
                     "LEFT JOIN student_topic_progress stp ON t.id = stp.topic_id AND stp.user_id = ? " +
                     "WHERE t.subject_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("progress_pct");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public Map<Integer, Double> getSubjectProgressPercentagesForStudent(int userId) {
        Map<Integer, Double> map = new HashMap<>();
        String sql = "SELECT t.subject_id, " +
                     "  (COUNT(CASE WHEN stp.status = 'COMPLETED' THEN 1 END) * 100.0 / COUNT(t.id)) AS progress_pct " +
                     "FROM topics t " +
                     "LEFT JOIN student_topic_progress stp ON t.id = stp.topic_id AND stp.user_id = ? " +
                     "GROUP BY t.subject_id";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getInt("subject_id"), rs.getDouble("progress_pct"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public int getTotalQuestionsAttempted(int userId) {
        String sql = "SELECT COUNT(*) FROM practice_attempts WHERE user_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double getOverallAccuracy(int userId) {
        String sql = "SELECT COUNT(CASE WHEN is_correct = TRUE THEN 1 END) * 100.0 / COUNT(*) AS overall_acc " +
                     "FROM practice_attempts WHERE user_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("overall_acc");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    private StudentProgress mapTopicProgress(ResultSet rs) throws SQLException {
        StudentProgress sp = new StudentProgress();
        sp.setId(rs.getInt("id"));
        sp.setUserId(rs.getInt("user_id"));
        sp.setTopicId(rs.getInt("topic_id"));
        sp.setRead(rs.getBoolean("is_read"));
        sp.setQuestionsAttempted(rs.getInt("questions_attempted"));
        sp.setCorrectCount(rs.getInt("correct_count"));
        sp.setAccuracy(rs.getDouble("accuracy"));
        sp.setStatus(rs.getString("status"));
        sp.setLastAccessed(rs.getTimestamp("last_accessed"));
        sp.setTopicTitle(rs.getString("topic_title"));
        sp.setSubjectName(rs.getString("subject_name"));
        sp.setSubjectId(rs.getInt("subject_id"));
        return sp;
    }
}
