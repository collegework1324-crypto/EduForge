package com.eduforge.dao;

import com.eduforge.model.CodingDetail;
import com.eduforge.model.MCQOption;
import com.eduforge.model.Question;
import com.eduforge.util.DBConnectionUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuestionDAO {

    public List<Question> getQuestionsByTopic(int topicId) {
        List<Question> list = new ArrayList<>();
        String sql = "SELECT q.*, t.title AS topic_title, sub.name AS subject_name " +
                     "FROM questions q " +
                     "JOIN topics t ON q.topic_id = t.id " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "WHERE q.topic_id = ? ORDER BY q.id ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, topicId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapQuestion(rs));
                }
            }
            populateQuestionDetailsForList(list, conn);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Question> getQuestionsByTopicAndType(int topicId, String questionType) {
        List<Question> list = new ArrayList<>();
        String sql = "SELECT q.*, t.title AS topic_title, sub.name AS subject_name " +
                     "FROM questions q " +
                     "JOIN topics t ON q.topic_id = t.id " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "WHERE q.topic_id = ? AND q.question_type = ? ORDER BY q.id ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, topicId);
            ps.setString(2, questionType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapQuestion(rs));
                }
            }
            populateQuestionDetailsForList(list, conn);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Question> getQuestionsByType(String questionType) {
        List<Question> list = new ArrayList<>();
        String sql = "SELECT q.*, t.title AS topic_title, sub.name AS subject_name " +
                     "FROM questions q " +
                     "JOIN topics t ON q.topic_id = t.id " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "WHERE q.question_type = ? ORDER BY q.id ASC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, questionType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapQuestion(rs));
                }
            }
            populateQuestionDetailsForList(list, conn);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Question> getAllQuestions() {
        List<Question> list = new ArrayList<>();
        String sql = "SELECT q.*, t.title AS topic_title, sub.name AS subject_name " +
                     "FROM questions q " +
                     "JOIN topics t ON q.topic_id = t.id " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "ORDER BY q.id DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapQuestion(rs));
            }
            populateQuestionDetailsForList(list, conn);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Question getQuestionById(int id) {
        String sql = "SELECT q.*, t.title AS topic_title, sub.name AS subject_name " +
                     "FROM questions q " +
                     "JOIN topics t ON q.topic_id = t.id " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "WHERE q.id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Question q = mapQuestion(rs);
                    populateQuestionDetails(q, conn);
                    return q;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean createQuestion(Question q) {
        String sql = "INSERT INTO questions (topic_id, question_type, question_text, difficulty, code_snippet, explanation) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, q.getTopicId());
            ps.setString(2, q.getQuestionType());
            ps.setString(3, q.getQuestionText());
            ps.setString(4, q.getDifficulty() != null ? q.getDifficulty() : "EASY");
            ps.setString(5, q.getCodeSnippet());
            ps.setString(6, q.getExplanation());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        q.setId(rs.getInt(1));
                    }
                }

                // If MCQ, save options
                if ("MCQ".equalsIgnoreCase(q.getQuestionType()) && q.getOptions() != null) {
                    for (MCQOption opt : q.getOptions()) {
                        opt.setQuestionId(q.getId());
                        addMCQOption(opt, conn);
                    }
                }

                // If Coding, save coding details
                if ("PROGRAMMING".equalsIgnoreCase(q.getQuestionType()) && q.getCodingDetail() != null) {
                    q.getCodingDetail().setQuestionId(q.getId());
                    addCodingDetail(q.getCodingDetail(), conn);
                }

                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteQuestion(int id) {
        String sql = "DELETE FROM questions WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void addMCQOption(MCQOption opt, Connection conn) throws SQLException {
        String sql = "INSERT INTO mcq_options (question_id, option_label, option_text, is_correct) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, opt.getQuestionId());
            ps.setString(2, opt.getOptionLabel());
            ps.setString(3, opt.getOptionText());
            ps.setBoolean(4, opt.isCorrect());
            ps.executeUpdate();
        }
    }

    private void addCodingDetail(CodingDetail cd, Connection conn) throws SQLException {
        String sql = "INSERT INTO coding_details (question_id, problem_statement, input_format, output_format, sample_input, sample_output, reference_solution, language) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cd.getQuestionId());
            ps.setString(2, cd.getProblemStatement());
            ps.setString(3, cd.getInputFormat());
            ps.setString(4, cd.getOutputFormat());
            ps.setString(5, cd.getSampleInput());
            ps.setString(6, cd.getSampleOutput());
            ps.setString(7, cd.getReferenceSolution());
            ps.setString(8, cd.getLanguage() != null ? cd.getLanguage() : "Java");
            ps.executeUpdate();
        }
    }

    public List<MCQOption> getMCQOptions(int questionId) {
        try (Connection conn = DBConnectionUtil.getConnection()) {
            return getMCQOptions(conn, questionId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public List<MCQOption> getMCQOptions(Connection conn, int questionId) throws SQLException {
        List<MCQOption> list = new ArrayList<>();
        String sql = "SELECT * FROM mcq_options WHERE question_id = ? ORDER BY option_label ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MCQOption opt = new MCQOption();
                    opt.setId(rs.getInt("id"));
                    opt.setQuestionId(rs.getInt("question_id"));
                    opt.setOptionLabel(rs.getString("option_label"));
                    opt.setOptionText(rs.getString("option_text"));
                    opt.setCorrect(rs.getBoolean("is_correct"));
                    list.add(opt);
                }
            }
        }
        return list;
    }

    public CodingDetail getCodingDetail(int questionId) {
        try (Connection conn = DBConnectionUtil.getConnection()) {
            return getCodingDetail(conn, questionId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public CodingDetail getCodingDetail(Connection conn, int questionId) throws SQLException {
        String sql = "SELECT * FROM coding_details WHERE question_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    CodingDetail cd = new CodingDetail();
                    cd.setId(rs.getInt("id"));
                    cd.setQuestionId(rs.getInt("question_id"));
                    cd.setProblemStatement(rs.getString("problem_statement"));
                    cd.setInputFormat(rs.getString("input_format"));
                    cd.setOutputFormat(rs.getString("output_format"));
                    cd.setSampleInput(rs.getString("sample_input"));
                    cd.setSampleOutput(rs.getString("sample_output"));
                    cd.setReferenceSolution(rs.getString("reference_solution"));
                    cd.setLanguage(rs.getString("language"));
                    return cd;
                }
            }
        }
        return null;
    }

    public void populateQuestionDetailsForList(List<Question> list, Connection conn) throws SQLException {
        if (list == null || list.isEmpty()) return;

        List<Integer> mcqQuestionIds = new ArrayList<>();
        List<Integer> progQuestionIds = new ArrayList<>();
        Map<Integer, Question> questionMap = new HashMap<>();

        for (Question q : list) {
            questionMap.put(q.getId(), q);
            if ("MCQ".equalsIgnoreCase(q.getQuestionType())) {
                q.setOptions(new ArrayList<>());
                mcqQuestionIds.add(q.getId());
            } else if ("PROGRAMMING".equalsIgnoreCase(q.getQuestionType())) {
                progQuestionIds.add(q.getId());
            }
        }

        // 1. Batch load MCQ options in a single SQL query
        if (!mcqQuestionIds.isEmpty()) {
            StringBuilder sb = new StringBuilder("SELECT * FROM mcq_options WHERE question_id IN (");
            for (int i = 0; i < mcqQuestionIds.size(); i++) {
                sb.append(i > 0 ? ",?" : "?");
            }
            sb.append(") ORDER BY question_id, option_label ASC");

            try (PreparedStatement ps = conn.prepareStatement(sb.toString())) {
                for (int i = 0; i < mcqQuestionIds.size(); i++) {
                    ps.setInt(i + 1, mcqQuestionIds.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int qId = rs.getInt("question_id");
                        Question q = questionMap.get(qId);
                        if (q != null && q.getOptions() != null) {
                            MCQOption opt = new MCQOption();
                            opt.setId(rs.getInt("id"));
                            opt.setQuestionId(qId);
                            opt.setOptionLabel(rs.getString("option_label"));
                            opt.setOptionText(rs.getString("option_text"));
                            opt.setCorrect(rs.getBoolean("is_correct"));
                            q.getOptions().add(opt);
                        }
                    }
                }
            }
        }

        // 2. Batch load Coding details in a single SQL query
        if (!progQuestionIds.isEmpty()) {
            StringBuilder sb = new StringBuilder("SELECT * FROM coding_details WHERE question_id IN (");
            for (int i = 0; i < progQuestionIds.size(); i++) {
                sb.append(i > 0 ? ",?" : "?");
            }
            sb.append(")");

            try (PreparedStatement ps = conn.prepareStatement(sb.toString())) {
                for (int i = 0; i < progQuestionIds.size(); i++) {
                    ps.setInt(i + 1, progQuestionIds.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int qId = rs.getInt("question_id");
                        Question q = questionMap.get(qId);
                        if (q != null) {
                            CodingDetail cd = new CodingDetail();
                            cd.setId(rs.getInt("id"));
                            cd.setQuestionId(qId);
                            cd.setProblemStatement(rs.getString("problem_statement"));
                            cd.setInputFormat(rs.getString("input_format"));
                            cd.setOutputFormat(rs.getString("output_format"));
                            cd.setSampleInput(rs.getString("sample_input"));
                            cd.setSampleOutput(rs.getString("sample_output"));
                            cd.setReferenceSolution(rs.getString("reference_solution"));
                            cd.setLanguage(rs.getString("language"));
                            q.setCodingDetail(cd);
                        }
                    }
                }
            }
        }
    }

    private Question mapQuestion(ResultSet rs) throws SQLException {
        Question q = new Question();
        q.setId(rs.getInt("id"));
        q.setTopicId(rs.getInt("topic_id"));
        q.setQuestionType(rs.getString("question_type"));
        q.setQuestionText(rs.getString("question_text"));
        q.setDifficulty(rs.getString("difficulty"));
        q.setCodeSnippet(rs.getString("code_snippet"));
        q.setExplanation(rs.getString("explanation"));
        q.setCreatedAt(rs.getTimestamp("created_at"));
        q.setTopicTitle(rs.getString("topic_title"));
        q.setSubjectName(rs.getString("subject_name"));
        return q;
    }

    private void populateQuestionDetails(Question q, Connection conn) throws SQLException {
        if ("MCQ".equalsIgnoreCase(q.getQuestionType())) {
            q.setOptions(getMCQOptions(conn, q.getId()));
        } else if ("PROGRAMMING".equalsIgnoreCase(q.getQuestionType())) {
            q.setCodingDetail(getCodingDetail(conn, q.getId()));
        }
    }
}
