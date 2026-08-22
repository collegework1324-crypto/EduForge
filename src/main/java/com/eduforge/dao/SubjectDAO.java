package com.eduforge.dao;

import com.eduforge.model.Subject;
import com.eduforge.util.DBConnectionUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SubjectDAO {

    public List<Subject> getSubjectsBySemester(int semesterId) {
        List<Subject> list = new ArrayList<>();
        String sql = "SELECT s.*, c.name AS course_name, sem.name AS semester_name, " +
                     "(SELECT COUNT(*) FROM topics t WHERE t.subject_id = s.id) AS topic_count " +
                     "FROM subjects s " +
                     "JOIN semesters sem ON s.semester_id = sem.id " +
                     "JOIN courses c ON sem.course_id = c.id " +
                     "WHERE s.semester_id = ? ORDER BY s.id ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, semesterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSubject(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Subject> getSubjectsByCourseId(int courseId) {
        List<Subject> list = new ArrayList<>();
        String sql = "SELECT s.*, c.name AS course_name, sem.name AS semester_name, " +
                     "(SELECT COUNT(*) FROM topics t WHERE t.subject_id = s.id) AS topic_count " +
                     "FROM subjects s " +
                     "JOIN semesters sem ON s.semester_id = sem.id " +
                     "JOIN courses c ON sem.course_id = c.id " +
                     "WHERE sem.course_id = ? ORDER BY s.id ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSubject(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Subject> getAllSubjects() {
        List<Subject> list = new ArrayList<>();
        String sql = "SELECT s.*, c.name AS course_name, sem.name AS semester_name, " +
                     "(SELECT COUNT(*) FROM topics t WHERE t.subject_id = s.id) AS topic_count " +
                     "FROM subjects s " +
                     "JOIN semesters sem ON s.semester_id = sem.id " +
                     "JOIN courses c ON sem.course_id = c.id " +
                     "ORDER BY s.id ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapSubject(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Subject getSubjectById(int id) {
        String sql = "SELECT s.*, c.name AS course_name, sem.name AS semester_name, " +
                     "(SELECT COUNT(*) FROM topics t WHERE t.subject_id = s.id) AS topic_count " +
                     "FROM subjects s " +
                     "JOIN semesters sem ON s.semester_id = sem.id " +
                     "JOIN courses c ON sem.course_id = c.id " +
                     "WHERE s.id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapSubject(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean createSubject(Subject subject) {
        String sql = "INSERT INTO subjects (semester_id, code, name, description, icon) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, subject.getSemesterId());
            ps.setString(2, subject.getCode());
            ps.setString(3, subject.getName());
            ps.setString(4, subject.getDescription());
            ps.setString(5, subject.getIcon() != null ? subject.getIcon() : "code");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateSubject(Subject subject) {
        String sql = "UPDATE subjects SET semester_id = ?, code = ?, name = ?, description = ?, icon = ? WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, subject.getSemesterId());
            ps.setString(2, subject.getCode());
            ps.setString(3, subject.getName());
            ps.setString(4, subject.getDescription());
            ps.setString(5, subject.getIcon());
            ps.setInt(6, subject.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteSubject(int id) {
        String sql = "DELETE FROM subjects WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Subject mapSubject(ResultSet rs) throws SQLException {
        Subject s = new Subject();
        s.setId(rs.getInt("id"));
        s.setSemesterId(rs.getInt("semester_id"));
        s.setCode(rs.getString("code"));
        s.setName(rs.getString("name"));
        s.setDescription(rs.getString("description"));
        s.setIcon(rs.getString("icon"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        s.setCourseName(rs.getString("course_name"));
        s.setSemesterName(rs.getString("semester_name"));
        s.setTopicCount(rs.getInt("topic_count"));
        return s;
    }
}
