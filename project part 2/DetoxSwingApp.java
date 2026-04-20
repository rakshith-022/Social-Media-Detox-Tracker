import javax.swing.*;
import java.awt.*;

public class DetoxSwingApp {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Social Media Detox Tracker");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 200);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(3, 2));
        panel.add(new JLabel("Platform:"));
        JTextField platformField = new JTextField();
        panel.add(platformField);

        panel.add(new JLabel("Daily Limit (minutes):"));
        JTextField limitField = new JTextField();
        panel.add(limitField);

        JButton setBtn = new JButton("Set Limit");
        setBtn.addActionListener(e -> {
            String platform = platformField.getText();
            int limit = Integer.parseInt(limitField.getText());
            DatabaseManager.setLimit(platform, limit);
            JOptionPane.showMessageDialog(frame, "Limit set for " + platform);
        });
        panel.add(setBtn);

        frame.add(panel);
        frame.setVisible(true);
    }
}