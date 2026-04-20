import javax.swing.*;

public class ReminderChecker {
    public static void checkAndNotify(String platform) {
        int limit = DatabaseManager.getLimit(platform);
        int spent = DatabaseManager.getTotalMinutesToday(platform);
        if (limit > 0 && spent > limit) {
            JOptionPane.showMessageDialog(null, "You've exceeded your daily limit on " + platform + "!", "Limit Exceeded", JOptionPane.WARNING_MESSAGE);
        }
    }
}
