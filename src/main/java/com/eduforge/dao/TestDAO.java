package com.eduforge.dao;

import com.eduforge.model.Question;
import com.eduforge.model.Test;
import com.eduforge.model.TestAnswer;
import com.eduforge.model.TestAttempt;
import com.eduforge.util.DBConnectionUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TestDAO {

    private QuestionDAO questionDAO = new QuestionDAO();

    public List<Test> getAllTests() {
        List<Test> list = new ArrayList<>();
        String sql = "SELECT t.*, sub.name AS subject_name, top.title AS topic_title " +
                     "FROM tests t " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "LEFT JOIN topics top ON t.topic_id = top.id " +
                     "ORDER BY t.id DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapTest(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Test> getTestsBySubject(int subjectId) {
        List<Test> list = new ArrayList<>();
        String sql = "SELECT t.*, sub.name AS subject_name, top.title AS topic_title " +
                     "FROM tests t " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "LEFT JOIN topics top ON t.topic_id = top.id " +
                     "WHERE t.subject_id = ? ORDER BY t.id DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTest(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Test getTestById(int id) {
        String sql = "SELECT t.*, sub.name AS subject_name, top.title AS topic_title " +
                     "FROM tests t " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "LEFT JOIN topics top ON t.topic_id = top.id " +
                     "WHERE t.id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Test test = mapTest(rs);
                    test.setQuestions(getQuestionsForTest(conn, id));
                    return test;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Question> getQuestionsForTest(int testId) {
        try (Connection conn = DBConnectionUtil.getConnection()) {
            return getQuestionsForTest(conn, testId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public List<Question> getQuestionsForTest(Connection conn, int testId) throws SQLException {
        List<Question> list = new ArrayList<>();
        String sql = "SELECT q.*, t.title AS topic_title, sub.name AS subject_name " +
                     "FROM test_questions tq " +
                     "JOIN questions q ON tq.question_id = q.id " +
                     "JOIN topics t ON q.topic_id = t.id " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "WHERE tq.test_id = ? ORDER BY tq.question_order ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, testId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Question q = new Question();
                    q.setId(rs.getInt("id"));
                    q.setTopicId(rs.getInt("topic_id"));
                    q.setQuestionType(rs.getString("question_type"));
                    q.setQuestionText(rs.getString("question_text"));
                    q.setDifficulty(rs.getString("difficulty"));
                    q.setCodeSnippet(rs.getString("code_snippet"));
                    q.setExplanation(rs.getString("explanation"));
                    q.setTopicTitle(rs.getString("topic_title"));
                    q.setSubjectName(rs.getString("subject_name"));
                    if ("MCQ".equalsIgnoreCase(q.getQuestionType())) {
                        q.setOptions(questionDAO.getMCQOptions(conn, q.getId()));
                    }
                    list.add(q);
                }
            }
        }
        return list;
    }

    public boolean createTest(Test test, List<Integer> questionIds) {
        String sql = "INSERT INTO tests (subject_id, topic_id, title, description, test_type, time_limit_minutes, total_questions, passing_score) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, test.getSubjectId());
            if (test.getTopicId() != null) ps.setInt(2, test.getTopicId()); else ps.setNull(2, Types.INTEGER);
            ps.setString(3, test.getTitle());
            ps.setString(4, test.getDescription());
            ps.setString(5, test.getTestType());
            ps.setInt(6, test.getTimeLimitMinutes());
            ps.setInt(7, questionIds.size());
            ps.setInt(8, test.getPassingScore());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        test.setId(rs.getInt(1));
                    }
                }

                String qSql = "INSERT INTO test_questions (test_id, question_id, question_order) VALUES (?, ?, ?)";
                try (PreparedStatement qPs = conn.prepareStatement(qSql)) {
                    int order = 1;
                    for (int qId : questionIds) {
                        qPs.setInt(1, test.getId());
                        qPs.setInt(2, qId);
                        qPs.setInt(3, order++);
                        qPs.addBatch();
                    }
                    qPs.executeBatch();
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteTest(int id) {
        String sql = "DELETE FROM tests WHERE id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean recordTestAttempt(TestAttempt attempt) {
        String sql = "INSERT INTO test_attempts (user_id, test_id, total_questions, correct_count, incorrect_count, score, percentage, accuracy, time_taken_seconds, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, attempt.getUserId());
            ps.setInt(2, attempt.getTestId());
            ps.setInt(3, attempt.getTotalQuestions());
            ps.setInt(4, attempt.getCorrectCount());
            ps.setInt(5, attempt.getIncorrectCount());
            ps.setInt(6, attempt.getScore());
            ps.setDouble(7, attempt.getPercentage());
            ps.setDouble(8, attempt.getAccuracy());
            ps.setInt(9, attempt.getTimeTakenSeconds());
            ps.setString(10, attempt.getStatus() != null ? attempt.getStatus() : "COMPLETED");

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        attempt.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean recordTestAnswer(TestAnswer answer) {
        String sql = "INSERT INTO test_answers (attempt_id, question_id, selected_option_id, user_answer, is_correct, score_earned) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, answer.getAttemptId());
            ps.setInt(2, answer.getQuestionId());
            if (answer.getSelectedOptionId() != null) ps.setInt(3, answer.getSelectedOptionId()); else ps.setNull(3, Types.INTEGER);
            ps.setString(4, answer.getUserAnswer());
            ps.setBoolean(5, answer.isCorrect());
            ps.setInt(6, answer.getScoreEarned());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<TestAttempt> getTestAttemptsByUser(int userId) {
        List<TestAttempt> list = new ArrayList<>();
        String sql = "SELECT ta.*, t.title AS test_title, sub.name AS subject_name " +
                     "FROM test_attempts ta " +
                     "JOIN tests t ON ta.test_id = t.id " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "WHERE ta.user_id = ? ORDER BY ta.id DESC";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TestAttempt ta = mapAttempt(rs);
                    list.add(ta);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public TestAttempt getAttemptById(int attemptId) {
        String sql = "SELECT ta.*, t.title AS test_title, sub.name AS subject_name " +
                     "FROM test_attempts ta " +
                     "JOIN tests t ON ta.test_id = t.id " +
                     "JOIN subjects sub ON t.subject_id = sub.id " +
                     "WHERE ta.id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attemptId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TestAttempt ta = mapAttempt(rs);
                    ta.setAnswers(getAnswersForAttempt(conn, attemptId));
                    return ta;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private List<TestAnswer> getAnswersForAttempt(Connection conn, int attemptId) throws SQLException {
        List<TestAnswer> list = new ArrayList<>();
        String sql = "SELECT ans.*, q.question_text, q.question_type, q.explanation " +
                     "FROM test_answers ans " +
                     "JOIN questions q ON ans.question_id = q.id " +
                     "WHERE ans.attempt_id = ? ORDER BY ans.id ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attemptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TestAnswer ans = new TestAnswer();
                    ans.setId(rs.getInt("id"));
                    ans.setAttemptId(rs.getInt("attempt_id"));
                    ans.setQuestionId(rs.getInt("question_id"));
                    int optId = rs.getInt("selected_option_id");
                    ans.setSelectedOptionId(rs.wasNull() ? null : optId);
                    ans.setUserAnswer(rs.getString("user_answer"));
                    ans.setCorrect(rs.getBoolean("is_correct"));
                    ans.setScoreEarned(rs.getInt("score_earned"));
                    ans.setQuestionText(rs.getString("question_text"));
                    ans.setQuestionType(rs.getString("question_type"));
                    ans.setExplanation(rs.getString("explanation"));
                    list.add(ans);
                }
            }
        }
        return list;
    }

    private Test mapTest(ResultSet rs) throws SQLException {
        Test t = new Test();
        t.setId(rs.getInt("id"));
        t.setSubjectId(rs.getInt("subject_id"));
        int topId = rs.getInt("topic_id");
        t.setTopicId(rs.wasNull() ? null : topId);
        t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description"));
        t.setTestType(rs.getString("test_type"));
        t.setTimeLimitMinutes(rs.getInt("time_limit_minutes"));
        t.setTotalQuestions(rs.getInt("total_questions"));
        t.setPassingScore(rs.getInt("passing_score"));
        t.setCreatedAt(rs.getTimestamp("created_at"));
        t.setSubjectName(rs.getString("subject_name"));
        t.setTopicTitle(rs.getString("topic_title"));
        return t;
    }

    private TestAttempt mapAttempt(ResultSet rs) throws SQLException {
        TestAttempt ta = new TestAttempt();
        ta.setId(rs.getInt("id"));
        ta.setUserId(rs.getInt("user_id"));
        ta.setTestId(rs.getInt("test_id"));
        ta.setTotalQuestions(rs.getInt("total_questions"));
        ta.setCorrectCount(rs.getInt("correct_count"));
        ta.setIncorrectCount(rs.getInt("incorrect_count"));
        ta.setScore(rs.getInt("score"));
        ta.setPercentage(rs.getDouble("percentage"));
        ta.setAccuracy(rs.getDouble("accuracy"));
        ta.setTimeTakenSeconds(rs.getInt("time_taken_seconds"));
        ta.setStatus(rs.getString("status"));
        ta.setCreatedAt(rs.getTimestamp("created_at"));
        ta.setTestTitle(rs.getString("test_title"));
        ta.setSubjectName(rs.getString("subject_name"));
        return ta;
    }
}
