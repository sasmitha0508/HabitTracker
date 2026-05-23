package application;

import java.sql.*;
import java.time.LocalDate;

public class Database {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/habit_tracker";
    private static final String USER = "root";
    private static final String PASS = "sasmitha0508";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }

    // Initializes the database and creates the habits table if it doesn't exist
    public static void init() {
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            String createTable = "CREATE TABLE IF NOT EXISTS habits (" +
                    "id INTEGER PRIMARY KEY AUTO_INCREMENT," +
                    "name TEXT NOT NULL," +
                    "description TEXT," + // added description column as an example
                    "last_completed DATE," +
                    "current_streak INTEGER DEFAULT 0," +
                    "longest_streak INTEGER DEFAULT 0," +
                    "total_days INTEGER DEFAULT 0," +
                    "completed_days INTEGER DEFAULT 0)";
            stmt.execute(createTable);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Method to alter the table if needed (e.g., adding a new column)
    public static void alterTable() {
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            String alterTable = "ALTER TABLE habits ADD COLUMN IF NOT EXISTS description TEXT";
            stmt.execute(alterTable);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Adds a new habit to the database
    public static void addHabit(String name) {
        try (Connection conn = connect()) {
            PreparedStatement ps = conn.prepareStatement("INSERT INTO habits (name) VALUES (?)");
            ps.setString(1, name);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    // Retrieves all habits from the database
    public static ResultSet getAllHabits() {
        try {
            Connection conn = connect();
            Statement stmt = conn.createStatement();
            return stmt.executeQuery("SELECT * FROM habits");
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Marks a habit as completed (updating its streak and completion data)
    public static void markComplete(int id) {
        try (Connection conn = connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT last_completed, current_streak, longest_streak, total_days, completed_days FROM habits WHERE id = ?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                LocalDate last = rs.getString("last_completed") == null ? null : LocalDate.parse(rs.getString("last_completed"));
                LocalDate today = LocalDate.now();
                int currentStreak = rs.getInt("current_streak");
                int longestStreak = rs.getInt("longest_streak");
                int totalDays = rs.getInt("total_days") + 1;
                int completedDays = rs.getInt("completed_days") + 1;

                if (last != null && last.plusDays(1).equals(today)) {
                    currentStreak++;
                } else {
                    currentStreak = 1;
                }

                if (currentStreak > longestStreak)
                    longestStreak = currentStreak;

                PreparedStatement update = conn.prepareStatement(
                        "UPDATE habits SET last_completed=?, current_streak=?, longest_streak=?, total_days=?, completed_days=? WHERE id=?");
                update.setString(1, today.toString());
                update.setInt(2, currentStreak);
                update.setInt(3, longestStreak);
                update.setInt(4, totalDays);
                update.setInt(5, completedDays);
                update.setInt(6, id);
                update.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Deletes a habit by its ID
    public static void deleteHabit(int id) {
        try (Connection conn = connect()) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM habits WHERE id = ?");
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Updates the details of a habit (name and description)
    public static void updateHabitName(int id, String newName) {
        try (Connection conn = connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE habits SET name = ? WHERE id = ?");
            ps.setString(1, newName);
            ps.setInt(2, id); // Set the second parameter
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
