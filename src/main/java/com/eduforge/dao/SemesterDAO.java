package com.eduforge.dao;

import com.eduforge.model.Semester;
import com.eduforge.util.DBConnectionUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SemesterDAO {

    public List<Semester> getSemestersByCourse(int courseId) {
        List<Semester> list = new ArrayList<>();
        String sql = "SELECT s.*, c.name AS course_name, " +
                     "(SELECT COUNT(*) FROM subjects sub WHERE sub.semester_id = s.id) AS sub_count " +
                     "FROM semesters s " +
                     "JOIN courses c ON s.course_id = c.id " +
                     "WHERE s.course_id = ? ORDER BY s.semester_number ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Semester sem = new Semester();
                    sem.setId(rs.getInt("id"));
                    sem.setCourseId(rs.getInt("course_id"));
                    sem.setSemesterNumber(rs.getInt("semester_number"));
                    sem.setName(rs.getString("name"));
                    sem.setCreatedAt(rs.getTimestamp("created_at"));
                    sem.setCourseName(rs.getString("course_name"));
                    sem.setSubjectCount(rs.getInt("sub_count"));
                    list.add(sem);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Semester getSemesterById(int id) {
        String sql = "SELECT s.*, c.name AS course_name, " +
                     "(SELECT COUNT(*) FROM subjects sub WHERE sub.semester_id = s.id) AS sub_count " +
                     "FROM semesters s " +
                     "JOIN courses c ON s.course_id = c.id " +
                     "WHERE s.id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Semester sem = new Semester();
                    sem.setId(rs.getInt("id"));
                    sem.setCourseId(rs.getInt("course_id"));
                    sem.setSemesterNumber(rs.getInt("semester_number"));
                    sem.setName(rs.getString("name"));
                    sem.setCreatedAt(rs.getTimestamp("created_at"));
                    sem.setCourseName(rs.getString("course_name"));
                    sem.setSubjectCount(rs.getInt("sub_count"));
                    return sem;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean createSemester(Semester sem) {
        String sql = "INSERT INTO semesters (course_id, semester_number, name) VALUES (?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sem.getCourseId());
            ps.setInt(2, sem.getSemesterNumber());
            ps.setString(3, sem.getName());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateSemester(Semester sem) {
        String sql = "UPDATE semesters SET course_id = ?, semester_number = ?, name = ? WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sem.getCourseId());
            ps.setInt(2, sem.getSemesterNumber());
            ps.setString(3, sem.getName());
            ps.setInt(4, sem.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteSemester(int id) {
        String sql = "DELETE FROM semesters WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
