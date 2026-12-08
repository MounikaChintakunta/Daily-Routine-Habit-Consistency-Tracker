public class HabitEntry {
    private final String date;
    private final String habitName;
    private final String category;
    private final int durationMinutes;
    private final String status;

    public HabitEntry(String date, String habitName, String category,
                      int durationMinutes, String status) {
        this.date = date;
        this.habitName = habitName;
        this.category = category;
        this.durationMinutes = durationMinutes;
        this.status = status;
    }

    public String getDate() {
        return date;
    }

    public String getHabitName() {
        return habitName;
    }

    public String getCategory() {
        return category;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public String getStatus() {
        return status;
    }

    public String toCSV() {
        String cleanHabit = habitName.replace(",", " ")
                                     .replace("\n", " ")
                                     .replace("\r", " ")
                                     .trim();
        return date + "," + cleanHabit + "," + category + ","
                + durationMinutes + "," + status;
    }

    public static HabitEntry fromCSV(String line) {
        String[] parts = line.split(",", 5);

        if (parts.length < 5) {
            throw new IllegalArgumentException("Malformed CSV line: " + line);
        }

        return new HabitEntry(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                Integer.parseInt(parts[3].trim()),
                parts[4].trim()
        );
    }
}
