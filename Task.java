import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Task {

    public enum Priority { HIGH, MEDIUM, LOW }
    public enum Status   { PENDING, DONE }

    private static int nextId = 1;

    private final int    id;
    private String       title;
    private String       description;
    private Priority     priority;
    private LocalDate    deadline;
    private Status       status;

    static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Constructor for new tasks
    public Task(String title, String description, Priority priority, LocalDate deadline) {
        this.id          = nextId++;
        this.title       = title;
        this.description = description;
        this.priority    = priority;
        this.deadline    = deadline;
        this.status      = Status.PENDING;
    }

    // Constructor for loading from CSV (id and status already known)
    public Task(int id, String title, String description,
                Priority priority, LocalDate deadline, Status status) {
        this.id          = id;
        this.title       = title;
        this.description = description;
        this.priority    = priority;
        this.deadline    = deadline;
        this.status      = status;
        if (id >= nextId) nextId = id + 1;
    }

    // --- Getters ---
    public int       getId()          { return id; }
    public String    getTitle()       { return title; }
    public String    getDescription() { return description; }
    public Priority  getPriority()    { return priority; }
    public LocalDate getDeadline()    { return deadline; }
    public Status    getStatus()      { return status; }

    // --- Setters ---
    public void setTitle(String title)           { this.title = title; }
    public void setDescription(String desc)      { this.description = desc; }
    public void setPriority(Priority priority)   { this.priority = priority; }
    public void setDeadline(LocalDate deadline)  { this.deadline = deadline; }
    public void setStatus(Status status)         { this.status = status; }

    public boolean isOverdue() {
        return status == Status.PENDING && deadline.isBefore(LocalDate.now());
    }

    // Convert to CSV line
    public String toCsv() {
        return String.join(",",
            String.valueOf(id),
            escapeCsv(title),
            escapeCsv(description),
            priority.name(),
            deadline.format(DATE_FMT),
            status.name()
        );
    }

    // Escape commas inside field values
    private String escapeCsv(String val) {
        if (val.contains(",") || val.contains("\"")) {
            val = val.replace("\"", "\"\"");
            return "\"" + val + "\"";
        }
        return val;
    }

    @Override
    public String toString() {
        String deadlineStr = deadline.format(DATE_FMT);
        String overdueTag  = isOverdue() ? " [OVERDUE]" : "";
        String doneTag     = status == Status.DONE ? " ✓" : "";
        return String.format("[%d] %s%s%s | %s | Due: %s | %s",
            id, title, doneTag, overdueTag, priority, deadlineStr, description);
    }
}