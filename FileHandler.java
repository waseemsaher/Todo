import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {

    private final String filePath;

    public FileHandler(String filePath) {
        this.filePath = filePath;
    }

    public void saveTasks(List<Task> tasks) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("id,title,description,priority,deadline,status");
            for (Task t : tasks) {
                writer.println(t.toCsv());
            }
        } catch (IOException e) {
            System.out.println("Error saving tasks: " + e.getMessage());
        }
    }

    public List<Task> loadTasks() {
        List<Task> tasks = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return tasks;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                Task t = parseLine(line);
                if (t != null) tasks.add(t);
            }
        } catch (IOException e) {
            System.out.println("Error loading tasks: " + e.getMessage());
        }
        return tasks;
    }

    private Task parseLine(String line) {
        try {
            String[] parts = splitCsv(line);
            int      id    = Integer.parseInt(parts[0].trim());
            String   title = parts[1].trim();
            String   desc  = parts[2].trim();
            Task.Priority priority = Task.Priority.valueOf(parts[3].trim());
            LocalDate deadline    = LocalDate.parse(parts[4].trim(), Task.DATE_FMT);
            Task.Status  status   = Task.Status.valueOf(parts[5].trim());
            return new Task(id, title, desc, priority, deadline, status);
        } catch (Exception e) {
            System.out.println("Skipping malformed line: " + line);
            return null;
        }
    }

    // Simple CSV parser that handles quoted fields
    private String[] splitCsv(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    sb.append('"'); i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                fields.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        fields.add(sb.toString());
        return fields.toArray(new String[0]);
    }
}