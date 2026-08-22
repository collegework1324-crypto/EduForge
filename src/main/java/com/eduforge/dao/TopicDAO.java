package com.eduforge.dao;

import com.eduforge.model.Topic;
import com.eduforge.util.DBConnectionUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TopicDAO {

    public List<Topic> getTopicsBySubject(int subjectId) {
        List<Topic> list = new ArrayList<>();
        String sql = "SELECT t.*, sub.name AS subject_name, sem.name AS semester_name, c.name AS course_name " +
                     "FROM topics t " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "JOIN semesters sem ON sub.semester_id = sem.id " +
                     "JOIN courses c ON sem.course_id = c.id " +
                     "WHERE t.subject_id = ? ORDER BY t.topic_order ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTopic(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Topic> getAllTopics() {
        List<Topic> list = new ArrayList<>();
        String sql = "SELECT t.*, sub.name AS subject_name, sem.name AS semester_name, c.name AS course_name " +
                     "FROM topics t " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "JOIN semesters sem ON sub.semester_id = sem.id " +
                     "JOIN courses c ON sem.course_id = c.id " +
                     "ORDER BY t.id ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapTopic(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Topic getTopicById(int id) {
        String sql = "SELECT t.*, sub.name AS subject_name, sem.name AS semester_name, c.name AS course_name " +
                     "FROM topics t " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "JOIN semesters sem ON sub.semester_id = sem.id " +
                     "JOIN courses c ON sem.course_id = c.id " +
                     "WHERE t.id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapTopic(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Topic> getWeakTopicsForStudent(int userId) {
        List<Topic> list = new ArrayList<>();
        String sql = "SELECT t.*, sub.name AS subject_name, sem.name AS semester_name, c.name AS course_name, " +
                     "stp.accuracy AS user_accuracy, stp.is_read, stp.status " +
                     "FROM student_topic_progress stp " +
                     "JOIN topics t ON stp.topic_id = t.id " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "JOIN semesters sem ON sub.semester_id = sem.id " +
                     "JOIN courses c ON sem.course_id = c.id " +
                     "WHERE stp.user_id = ? AND stp.questions_attempted > 0 AND stp.accuracy < 60.0 " +
                     "ORDER BY stp.accuracy ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Topic topic = mapTopic(rs);
                    topic.setUserAccuracy(rs.getDouble("user_accuracy"));
                    topic.setRead(rs.getBoolean("is_read"));
                    topic.setStatus(rs.getString("status"));
                    list.add(topic);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean createTopic(Topic topic) {
        String sql = "INSERT INTO topics (subject_id, topic_order, title, description) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, topic.getSubjectId());
            ps.setInt(2, topic.getTopicOrder());
            ps.setString(3, topic.getTitle());
            ps.setString(4, topic.getDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateTopic(Topic topic) {
        String sql = "UPDATE topics SET subject_id = ?, topic_order = ?, title = ?, description = ? WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, topic.getSubjectId());
            ps.setInt(2, topic.getTopicOrder());
            ps.setString(3, topic.getTitle());
            ps.setString(4, topic.getDescription());
            ps.setInt(5, topic.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteTopic(int id) {
        String sql = "DELETE FROM topics WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Topic mapTopic(ResultSet rs) throws SQLException {
        Topic t = new Topic();
        t.setId(rs.getInt("id"));
        t.setSubjectId(rs.getInt("subject_id"));
        t.setTopicOrder(rs.getInt("topic_order"));
        t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description"));
        t.setCreatedAt(rs.getTimestamp("created_at"));
        t.setSubjectName(rs.getString("subject_name"));
        t.setSemesterName(rs.getString("semester_name"));
        t.setCourseName(rs.getString("course_name"));
        return t;
    }
}
