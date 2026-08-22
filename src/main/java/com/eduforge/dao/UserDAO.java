package com.eduforge.dao;

import com.eduforge.model.User;
import com.eduforge.util.DBConnectionUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User findByEmail(String email) {
        String sql = "SELECT u.*, c.name AS course_name, s.name AS semester_name " +
                     "FROM users u " +
                     "LEFT JOIN courses c ON u.course_id = c.id " +
                     "LEFT JOIN semesters s ON u.semester_id = s.id " +
                     "WHERE u.email = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public User findById(int id) {
        String sql = "SELECT u.*, c.name AS course_name, s.name AS semester_name " +
                     "FROM users u " +
                     "LEFT JOIN courses c ON u.course_id = c.id " +
                     "LEFT JOIN semesters s ON u.semester_id = s.id " +
                     "WHERE u.id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean createStudent(User user) {
        String sql = "INSERT INTO users (name, email, password_hash, salt, role, course_id, semester_id, xp, level, streak_count, last_active_date) " +
                     "VALUES (?, ?, ?, ?, 'STUDENT', ?, ?, 0, 1, 1, CURDATE())";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getSalt());
            if (user.getCourseId() != null) ps.setInt(5, user.getCourseId()); else ps.setNull(5, Types.INTEGER);
            if (user.getSemesterId() != null) ps.setInt(6, user.getSemesterId()); else ps.setNull(6, Types.INTEGER);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateUser(User user) {
        String sql = "UPDATE users SET name = ?, course_id = ?, semester_id = ?, status = ? WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            if (user.getCourseId() != null) ps.setInt(2, user.getCourseId()); else ps.setNull(2, Types.INTEGER);
            if (user.getSemesterId() != null) ps.setInt(3, user.getSemesterId()); else ps.setNull(3, Types.INTEGER);
            ps.setString(4, user.getStatus() != null ? user.getStatus() : "ACTIVE");
            ps.setInt(5, user.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateXPAndLevel(int userId, int newXp, int newLevel) {
        String sql = "UPDATE users SET xp = ?, level = ? WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newXp);
            ps.setInt(2, newLevel);
            ps.setInt(3, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateStreak(int userId, int streakCount) {
        String sql = "UPDATE users SET streak_count = ?, last_active_date = CURDATE() WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, streakCount);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.*, c.name AS course_name, s.name AS semester_name " +
                     "FROM users u " +
                     "LEFT JOIN courses c ON u.course_id = c.id " +
                     "LEFT JOIN semesters s ON u.semester_id = s.id " +
                     "ORDER BY u.id DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean deleteUser(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updatePassword(int userId, String newHash, String newSalt) {
        String sql = "UPDATE users SET password_hash = ?, salt = ? WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setString(2, newSalt);
            ps.setInt(3, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int getTotalStudentCount() {
        String sql = "SELECT COUNT(*) FROM users WHERE role = 'STUDENT'";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setSalt(rs.getString("salt"));
        u.setRole(rs.getString("role"));
        int cId = rs.getInt("course_id");
        u.setCourseId(rs.wasNull() ? null : cId);
        int sId = rs.getInt("semester_id");
        u.setSemesterId(rs.wasNull() ? null : sId);
        u.setXp(rs.getInt("xp"));
        u.setLevel(rs.getInt("level"));
        u.setStreakCount(rs.getInt("streak_count"));
        u.setLastActiveDate(rs.getDate("last_active_date"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        u.setStatus(rs.getString("status"));
        u.setCourseName(rs.getString("course_name"));
        u.setSemesterName(rs.getString("semester_name"));
        return u;
    }
}
