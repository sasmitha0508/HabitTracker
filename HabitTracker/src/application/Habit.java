package application;

public class Habit {
    private int id;
    private String name;
    private int currentStreak;
    private int longestStreak;

    public Habit(int id, String name, int currentStreak, int longestStreak) {
        this.id = id;
        this.name = name;
        this.currentStreak = currentStreak;
        this.longestStreak = longestStreak;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public int getLongestStreak() {
        return longestStreak;
    }

    public void setName(String name) {
        this.name = name;
    }
}
