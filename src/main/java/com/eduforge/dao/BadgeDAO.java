package com.eduforge.dao;

import com.eduforge.model.Badge;
import com.eduforge.util.DBConnectionUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BadgeDAO {

    public List<Badge> getAllBadgesWithUserStatus(int userId) {
        List<Badge> list = new ArrayList<>();
        String sql = "SELECT b.*, sb.awarded_at " +
                     "FROM badges b " +
                     "LEFT JOIN student_badges sb ON b.id = sb.badge_id AND sb.user_id = ? " +
                     "ORDER BY b.id ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Badge b = mapBadge(rs);
                    Timestamp awarded = rs.getTimestamp("awarded_at");
                    b.setEarned(awarded != null);
                    b.setAwardedAt(awarded);
                    list.add(b);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Badge> getEarnedBadges(int userId) {
        List<Badge> list = new ArrayList<>();
        String sql = "SELECT b.*, sb.awarded_at " +
                     "FROM student_badges sb " +
                     "JOIN badges b ON sb.badge_id = b.id " +
                     "WHERE sb.user_id = ? ORDER BY sb.awarded_at DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Badge b = mapBadge(rs);
                    b.setEarned(true);
                    b.setAwardedAt(rs.getTimestamp("awarded_at"));
                    list.add(b);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean awardBadgeToStudent(int userId, int badgeId) {
        String sql = "INSERT IGNORE INTO student_badges (user_id, badge_id) VALUES (?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, badgeId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean createBadge(Badge b) {
        String sql = "INSERT INTO badges (code, title, description, icon, xp_threshold, condition_type) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getCode());
            ps.setString(2, b.getTitle());
            ps.setString(3, b.getDescription());
            ps.setString(4, b.getIcon() != null ? b.getIcon() : "award");
            ps.setInt(5, b.getXpThreshold());
            ps.setString(6, b.getConditionType() != null ? b.getConditionType() : "GENERAL");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateBadge(Badge b) {
        String sql = "UPDATE badges SET code = ?, title = ?, description = ?, icon = ?, xp_threshold = ?, condition_type = ? WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getCode());
            ps.setString(2, b.getTitle());
            ps.setString(3, b.getDescription());
            ps.setString(4, b.getIcon());
            ps.setInt(5, b.getXpThreshold());
            ps.setString(6, b.getConditionType());
            ps.setInt(7, b.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteBadge(int id) {
        String sql = "DELETE FROM badges WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Badge mapBadge(ResultSet rs) throws SQLException {
        Badge b = new Badge();
        b.setId(rs.getInt("id"));
        b.setCode(rs.getString("code"));
        b.setTitle(rs.getString("title"));
        b.setDescription(rs.getString("description"));
        b.setIcon(rs.getString("icon"));
        b.setXpThreshold(rs.getInt("xp_threshold"));
        b.setConditionType(rs.getString("condition_type"));
        return b;
    }
}
