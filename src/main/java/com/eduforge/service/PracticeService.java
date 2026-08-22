package com.eduforge.service;

import com.eduforge.dao.ProgressDAO;
import com.eduforge.dao.QuestionDAO;
import com.eduforge.model.MCQOption;
import com.eduforge.model.PracticeAttempt;
import com.eduforge.model.Question;
import com.eduforge.model.User;

import java.util.List;

public class PracticeService {

    private QuestionDAO questionDAO = new QuestionDAO();
    private ProgressDAO progressDAO = new ProgressDAO();
    private GamificationService gamificationService = new GamificationService();

    public static class PracticeResult {
        private boolean isCorrect;
        private int xpEarned;
        private String explanation;
        private String correctOptionText;

        public PracticeResult(boolean isCorrect, int xpEarned, String explanation, String correctOptionText) {
            this.isCorrect = isCorrect;
            this.xpEarned = xpEarned;
            this.explanation = explanation;
            this.correctOptionText = correctOptionText;
        }

        public boolean isCorrect() { return isCorrect; }
        public int getXpEarned() { return xpEarned; }
        public String getExplanation() { return explanation; }
        public String getCorrectOptionText() { return correctOptionText; }
    }

    public PracticeResult submitPracticeQuestion(User user, int questionId, Integer selectedOptionId, String textAnswer) {
        Question q = questionDAO.getQuestionById(questionId);
        if (q == null) return new PracticeResult(false, 0, "Invalid Question", "");

        boolean isCorrect = false;
        String correctOptionText = "";

        if ("MCQ".equalsIgnoreCase(q.getQuestionType()) || (q.getOptions() != null && !q.getOptions().isEmpty())) {
            List<MCQOption> options = q.getOptions();
            if (options != null) {
                for (MCQOption opt : options) {
                    if (opt.isCorrect()) {
                        correctOptionText = opt.getOptionLabel() + ") " + opt.getOptionText();
                    }
                    if (selectedOptionId != null && opt.getId() == selectedOptionId && opt.isCorrect()) {
                        isCorrect = true;
                    }
                }
            }
        }
        
        if (!isCorrect && ("OUTPUT_PREDICTION".equalsIgnoreCase(q.getQuestionType()) || "DEBUGGING".equalsIgnoreCase(q.getQuestionType()))) {
            if (textAnswer != null && !textAnswer.trim().isEmpty()) {
                String cleanAns = textAnswer.trim().toLowerCase();
                if (q.getExplanation() != null && cleanAns.equalsIgnoreCase(q.getExplanation().trim())) {
                    isCorrect = true;
                } else if (correctOptionText != null && !correctOptionText.isEmpty() && cleanAns.contains(correctOptionText.trim().toLowerCase())) {
                    isCorrect = true;
                } else if (q.getExplanation() != null && q.getExplanation().toLowerCase().contains(cleanAns)) {
                    isCorrect = true;
                }
            }
        } else if ("PROGRAMMING".equalsIgnoreCase(q.getQuestionType())) {
            isCorrect = (textAnswer != null && !textAnswer.trim().isEmpty() && textAnswer.trim().length() >= 5);
        }

        int xpEarned = isCorrect ? 15 : 2;

        PracticeAttempt attempt = new PracticeAttempt();
        attempt.setUserId(user.getId());
        attempt.setQuestionId(questionId);
        attempt.setSelectedOptionId(selectedOptionId);
        attempt.setUserAnswer(textAnswer);
        attempt.setCorrect(isCorrect);
        attempt.setXpEarned(xpEarned);

        progressDAO.recordPracticeAttempt(attempt);
        progressDAO.recordPracticeSubmission(user.getId(), q.getTopicId(), isCorrect);

        gamificationService.addXP(user, xpEarned, "PRACTICE", "Attempted question: " + q.getQuestionType());

        return new PracticeResult(isCorrect, xpEarned, q.getExplanation(), correctOptionText);
    }
}
