package com.eduforge.service;

import com.eduforge.dao.ActivityDAO;
import com.eduforge.dao.BadgeDAO;
import com.eduforge.dao.UserDAO;
import com.eduforge.model.Badge;
import com.eduforge.model.User;

import java.util.List;

public class GamificationService {

    private UserDAO userDAO = new UserDAO();
    private BadgeDAO badgeDAO = new BadgeDAO();
    private ActivityDAO activityDAO = new ActivityDAO();

    public void addXP(User user, int xpAmount, String activityType, String description) {
        if (user == null || xpAmount <= 0) return;

        int currentXp = user.getXp() + xpAmount;
        int currentLevel = calculateLevel(currentXp);

        user.setXp(currentXp);
        user.setLevel(currentLevel);

        userDAO.updateXPAndLevel(user.getId(), currentXp, currentLevel);
        activityDAO.logActivity(user.getId(), activityType, description, xpAmount);

        checkAndAwardBadges(user);
    }

    public int calculateLevel(int xp) {
        return (xp / 100) + 1;
    }

    public int getNextLevelXP(int currentXp) {
        return calculateLevel(currentXp) * 100;
    }

    public int getXPProgressInLevel(int currentXp) {
        return currentXp % 100;
    }

    public String getLevelTitle(int level) {
        if (level <= 1) return "Beginner";
        if (level == 2) return "Learner";
        if (level == 3) return "Practitioner";
        if (level == 4) return "Problem Solver";
        return "Master";
    }

    public void checkAndAwardBadges(User user) {
        if (user == null) return;
        List<Badge> badges = badgeDAO.getAllBadgesWithUserStatus(user.getId());
        for (Badge b : badges) {
            if (!b.isEarned()) {
                boolean unlock = false;
                if ("XP_ACCUMULATION".equalsIgnoreCase(b.getConditionType()) && user.getXp() >= b.getXpThreshold()) {
                    unlock = true;
                } else if ("REGISTRATION".equalsIgnoreCase(b.getConditionType())) {
                    unlock = true;
                } else if ("STREAK".equalsIgnoreCase(b.getConditionType()) && user.getStreakCount() >= 3) {
                    unlock = true;
                }

                if (unlock) {
                    badgeDAO.awardBadgeToStudent(user.getId(), b.getId());
                    activityDAO.logActivity(user.getId(), "PRACTICE", "Unlocked Badge: " + b.getTitle(), 50);
                }
            }
        }
    }
}
