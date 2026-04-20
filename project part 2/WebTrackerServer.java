import static spark.Spark.*;
import org.json.JSONObject;
import java.time.LocalDateTime;
import java.util.*;

public class WebTrackerServer {
    private static Map<String, LocalDateTime> sessionMap = new HashMap<>();

    public static void main(String[] args) {
        DatabaseManager.initDB();
        port(8080);

        post("/track", (req, res) -> {
            JSONObject obj = new JSONObject(req.body());
            String platform = obj.getString("platform");
            String action = obj.getString("action");
            LocalDateTime time = LocalDateTime.parse(obj.getString("timestamp"));

            if ("login".equals(action)) {
                sessionMap.put(platform, time);
            } else if ("logout".equals(action)) {
                LocalDateTime start = sessionMap.remove(platform);
                if (start != null) {
                    DatabaseManager.logSession(platform, start, time);
                    ReminderChecker.checkAndNotify(platform);
                }
            }
            return "OK";
        });

        post("/setLimit", (req, res) -> {
            JSONObject obj = new JSONObject(req.body());
            String platform = obj.getString("platform");
            int limit = obj.getInt("limit");
            DatabaseManager.setLimit(platform, limit);
            return "Limit set";
        });
    }
}