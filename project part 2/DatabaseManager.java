import java.sql.*;
import java.time.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:data/detox.db";

    public static void initDB() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS sessions (id INTEGER PRIMARY KEY AUTOINCREMENT, platform TEXT, start_time TEXT, end_time TEXT, duration_minutes INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS user_limits (platform TEXT PRIMARY KEY, daily_limit_minutes INTEGER)");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void logSession(String platform, LocalDateTime start, LocalDateTime end) {
        String sql = "INSERT INTO sessions (platform, start_time, end_time, duration_minutes) VALUES (?, ?, ?, ?)";
        long minutes = Duration.between(start, end).toMinutes();
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, platform);
            pstmt.setString(2, start.toString());
            pstmt.setString(3, end.toString());
            pstmt.setLong(4, minutes);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static int getTotalMinutesToday(String platform) {
        String sql = "SELECT SUM(duration_minutes) FROM sessions WHERE platform = ? AND DATE(start_time) = DATE('now')";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, platform);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static int getLimit(String platform) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String sql = "SELECT daily_limit_minutes FROM user_limits WHERE platform = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, platform);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() ? rs.getInt(1) : -1;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public static void setLimit(String platform, int minutes) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String sql = "INSERT OR REPLACE INTO user_limits (platform, daily_limit_minutes) VALUES (?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, platform);
            pstmt.setInt(2, minutes);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}