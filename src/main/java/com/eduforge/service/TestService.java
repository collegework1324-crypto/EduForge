package com.eduforge.service;

import com.eduforge.dao.ProgressDAO;
import com.eduforge.dao.QuestionDAO;
import com.eduforge.dao.TestDAO;
import com.eduforge.model.*;

import java.util.List;
import java.util.Map;

public class TestService {

    private TestDAO testDAO = new TestDAO();
    private QuestionDAO questionDAO = new QuestionDAO();
    private ProgressDAO progressDAO = new ProgressDAO();
    private GamificationService gamificationService = new GamificationService();

    public TestAttempt evaluateAndRecordTest(User user, int testId, Map<Integer, Integer> selectedOptions, int timeTakenSeconds) {
        Test test = testDAO.getTestById(testId);
        if (test == null || test.getQuestions() == null) return null;

        List<Question> questions = test.getQuestions();
        int total = questions.size();
        int correct = 0;
        int incorrect = 0;
        int score = 0;

        TestAttempt attempt = new TestAttempt();
        attempt.setUserId(user.getId());
        attempt.setTestId(testId);
        attempt.setTotalQuestions(total);
        attempt.setTimeTakenSeconds(timeTakenSeconds);
        attempt.setStatus("COMPLETED");

        for (Question q : questions) {
            Integer selectedOptId = selectedOptions.get(q.getId());
            boolean isCorrect = false;

            if (selectedOptId != null) {
                List<MCQOption> options = questionDAO.getMCQOptions(q.getId());
                for (MCQOption opt : options) {
                    if (opt.getId() == selectedOptId && opt.isCorrect()) {
                        isCorrect = true;
                        break;
                    }
                }
            }

            if (isCorrect) {
                correct++;
                score += 10;
            } else {
                incorrect++;
            }
        }

        double percentage = (total > 0) ? ((double) correct / total) * 100.0 : 0.0;
        double accuracy = percentage;

        attempt.setCorrectCount(correct);
        attempt.setIncorrectCount(incorrect);
        attempt.setScore(score);
        attempt.setPercentage(percentage);
        attempt.setAccuracy(accuracy);

        testDAO.recordTestAttempt(attempt);

        // Record individual test answers
        for (Question q : questions) {
            Integer selectedOptId = selectedOptions.get(q.getId());
            boolean isCorrect = false;
            String userAnsStr = "";
            if (selectedOptId != null) {
                List<MCQOption> options = questionDAO.getMCQOptions(q.getId());
                for (MCQOption opt : options) {
                    if (opt.getId() == selectedOptId) {
                        userAnsStr = opt.getOptionLabel();
                        if (opt.isCorrect()) isCorrect = true;
                    }
                }
            }

            TestAnswer ans = new TestAnswer();
            ans.setAttemptId(attempt.getId());
            ans.setQuestionId(q.getId());
            ans.setSelectedOptionId(selectedOptId);
            ans.setUserAnswer(userAnsStr);
            ans.setCorrect(isCorrect);
            ans.setScoreEarned(isCorrect ? 10 : 0);

            testDAO.recordTestAnswer(ans);
            progressDAO.recordPracticeSubmission(user.getId(), q.getTopicId(), isCorrect);
        }

        int xpAward = score + (percentage >= test.getPassingScore() ? 50 : 10);
        gamificationService.addXP(user, xpAward, "TEST", "Completed test: " + test.getTitle());

        return attempt;
    }
}
