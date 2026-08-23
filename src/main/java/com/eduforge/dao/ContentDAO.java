package com.eduforge.dao;

import com.eduforge.model.*;
import com.eduforge.util.DBConnectionUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContentDAO {

    public LearningContent getContentByTopic(int topicId) {
        String sql = "SELECT * FROM learning_content WHERE topic_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, topicId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LearningContent content = new LearningContent();
                    content.setId(rs.getInt("id"));
                    content.setTopicId(rs.getInt("topic_id"));
                    content.setConceptExplanation(rs.getString("concept_explanation"));
                    content.setSimpleExplanation(rs.getString("simple_explanation"));
                    content.setSummary(rs.getString("summary"));
                    content.setCreatedAt(rs.getTimestamp("created_at"));

                    // Pass open connection to prevent nested connection pool acquisition
                    content.setDefinitions(getDefinitionsByTopic(conn, topicId));
                    content.setExamples(getExamplesByTopic(conn, topicId));
                    content.setFormulas(getFormulasByTopic(conn, topicId));
                    content.setImportantPoints(getImportantPointsByTopic(conn, topicId));
                    return content;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean saveOrUpdateContent(LearningContent content) {
        String checkSql = "SELECT id FROM learning_content WHERE topic_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setInt(1, content.getTopicId());
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next()) {
                    String updateSql = "UPDATE learning_content SET concept_explanation = ?, simple_explanation = ?, summary = ? WHERE topic_id = ?";
                    try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                        updatePs.setString(1, content.getConceptExplanation());
                        updatePs.setString(2, content.getSimpleExplanation());
                        updatePs.setString(3, content.getSummary());
                        updatePs.setInt(4, content.getTopicId());
                        return updatePs.executeUpdate() > 0;
                    }
                } else {
                    String insertSql = "INSERT INTO learning_content (topic_id, concept_explanation, simple_explanation, summary) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                        insertPs.setInt(1, content.getTopicId());
                        insertPs.setString(2, content.getConceptExplanation());
                        insertPs.setString(3, content.getSimpleExplanation());
                        insertPs.setString(4, content.getSummary());
                        return insertPs.executeUpdate() > 0;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Definition> getDefinitionsByTopic(int topicId) {
        try (Connection conn = DBConnectionUtil.getConnection()) {
            return getDefinitionsByTopic(conn, topicId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public List<Definition> getDefinitionsByTopic(Connection conn, int topicId) throws SQLException {
        List<Definition> list = new ArrayList<>();
        String sql = "SELECT * FROM definitions WHERE topic_id = ? ORDER BY id ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, topicId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Definition d = new Definition();
                    d.setId(rs.getInt("id"));
                    d.setTopicId(rs.getInt("topic_id"));
                    d.setTerm(rs.getString("term"));
                    d.setDefinition(rs.getString("definition"));
                    d.setImportance(rs.getString("importance"));
                    list.add(d);
                }
            }
        }
        return list;
    }

    public boolean addDefinition(Definition d) {
        String sql = "INSERT INTO definitions (topic_id, term, definition, importance) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, d.getTopicId());
            ps.setString(2, d.getTerm());
            ps.setString(3, d.getDefinition());
            ps.setString(4, d.getImportance() != null ? d.getImportance() : "HIGH");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteDefinition(int id) {
        String sql = "DELETE FROM definitions WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Example> getExamplesByTopic(int topicId) {
        try (Connection conn = DBConnectionUtil.getConnection()) {
            return getExamplesByTopic(conn, topicId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public List<Example> getExamplesByTopic(Connection conn, int topicId) throws SQLException {
        List<Example> list = new ArrayList<>();
        String sql = "SELECT * FROM examples WHERE topic_id = ? ORDER BY id ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, topicId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Example ex = new Example();
                    ex.setId(rs.getInt("id"));
                    ex.setTopicId(rs.getInt("topic_id"));
                    ex.setTitle(rs.getString("title"));
                    ex.setCodeOrText(rs.getString("code_or_text"));
                    ex.setExplanation(rs.getString("explanation"));
                    ex.setLanguage(rs.getString("language"));
                    list.add(ex);
                }
            }
        }
        return list;
    }

    public boolean addExample(Example ex) {
        String sql = "INSERT INTO examples (topic_id, title, code_or_text, explanation, language) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ex.getTopicId());
            ps.setString(2, ex.getTitle());
            ps.setString(3, ex.getCodeOrText());
            ps.setString(4, ex.getExplanation());
            ps.setString(5, ex.getLanguage() != null ? ex.getLanguage() : "Java");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteExample(int id) {
        String sql = "DELETE FROM examples WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Formula> getFormulasByTopic(int topicId) {
        try (Connection conn = DBConnectionUtil.getConnection()) {
            return getFormulasByTopic(conn, topicId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public List<Formula> getFormulasByTopic(Connection conn, int topicId) throws SQLException {
        List<Formula> list = new ArrayList<>();
        String sql = "SELECT * FROM formulas WHERE topic_id = ? ORDER BY id ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, topicId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Formula f = new Formula();
                    f.setId(rs.getInt("id"));
                    f.setTopicId(rs.getInt("topic_id"));
                    f.setTitle(rs.getString("title"));
                    f.setFormulaText(rs.getString("formula_text"));
                    f.setExplanation(rs.getString("explanation"));
                    list.add(f);
                }
            }
        }
        return list;
    }

    public boolean addFormula(Formula f) {
        String sql = "INSERT INTO formulas (topic_id, title, formula_text, explanation) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, f.getTopicId());
            ps.setString(2, f.getTitle());
            ps.setString(3, f.getFormulaText());
            ps.setString(4, f.getExplanation());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteFormula(int id) {
        String sql = "DELETE FROM formulas WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<ImportantPoint> getImportantPointsByTopic(int topicId) {
        try (Connection conn = DBConnectionUtil.getConnection()) {
            return getImportantPointsByTopic(conn, topicId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public List<ImportantPoint> getImportantPointsByTopic(Connection conn, int topicId) throws SQLException {
        List<ImportantPoint> list = new ArrayList<>();
        String sql = "SELECT * FROM important_points WHERE topic_id = ? ORDER BY point_order ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, topicId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ImportantPoint p = new ImportantPoint();
                    p.setId(rs.getInt("id"));
                    p.setTopicId(rs.getInt("topic_id"));
                    p.setPointText(rs.getString("point_text"));
                    p.setPointOrder(rs.getInt("point_order"));
                    list.add(p);
                }
            }
        }
        return list;
    }

    public boolean addImportantPoint(ImportantPoint p) {
        String sql = "INSERT INTO important_points (topic_id, point_text, point_order) VALUES (?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getTopicId());
            ps.setString(2, p.getPointText());
            ps.setInt(3, p.getPointOrder());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteImportantPoint(int id) {
        String sql = "DELETE FROM important_points WHERE id = ?";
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
