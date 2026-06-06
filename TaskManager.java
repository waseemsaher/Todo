import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TaskManager {

    private final List<Task>   tasks;
    private final FileHandler  fileHandler;

    public TaskManager(String dataFile) {
        this.fileHandler = new FileHandler(dataFile);
        this.tasks       = fileHandler.loadTasks();
    }

    // ── CREATE ──────────────────────────────────────────────────
    public Task addTask(String title, String description,
                        Task.Priority priority, LocalDate deadline) {
        Task t = new Task(title, description, priority, deadline);
        tasks.add(t);
        save();
        return t;
    }

    // ── READ ─────────────────────────────────────────────────────
    public List<Task> getAllTasks() {
        return Collections.unmodifiableList(tasks);
    }

    public Optional<Task> findById(int id) {
        return tasks.stream().filter(t -> t.getId() == id).findFirst();
    }

    public List<Task> filterByPriority(Task.Priority priority) {
        return tasks.stream()
            .filter(t -> t.getPriority() == priority)
            .collect(Collectors.toList());
    }

    public List<Task> filterByStatus(Task.Status status) {
        return tasks.stream()
            .filter(t -> t.getStatus() == status)
            .collect(Collectors.toList());
    }

    public List<Task> getOverdueTasks() {
        return tasks.stream()
            .filter(Task::isOverdue)
            .collect(Collectors.toList());
    }

    public List<Task> search(String keyword) {
        String kw = keyword.toLowerCase();
        return tasks.stream()
            .filter(t -> t.getTitle().toLowerCase().contains(kw)
                      || t.getDescription().toLowerCase().contains(kw))
            .collect(Collectors.toList());
    }

    public List<Task> getSortedByDeadline() {
        return tasks.stream()
            .sorted(Comparator.comparing(Task::getDeadline))
            .collect(Collectors.toList());
    }

    public List<Task> getSortedByPriority() {
        return tasks.stream()
            .sorted(Comparator.comparing(Task::getPriority))
            .collect(Collectors.toList());
    }

    // ── UPDATE ───────────────────────────────────────────────────
    public boolean updateTask(int id, String title, String description,
                              Task.Priority priority, LocalDate deadline) {
        Optional<Task> opt = findById(id);
        if (opt.isEmpty()) return false;
        Task t = opt.get();
        t.setTitle(title);
        t.setDescription(description);
        t.setPriority(priority);
        t.setDeadline(deadline);
        save();
        return true;
    }

    public boolean markDone(int id) {
        Optional<Task> opt = findById(id);
        if (opt.isEmpty()) return false;
        opt.get().setStatus(Task.Status.DONE);
        save();
        return true;
    }

    public boolean markPending(int id) {
        Optional<Task> opt = findById(id);
        if (opt.isEmpty()) return false;
        opt.get().setStatus(Task.Status.PENDING);
        save();
        return true;
    }

    // ── DELETE ───────────────────────────────────────────────────
    public boolean deleteTask(int id) {
        boolean removed = tasks.removeIf(t -> t.getId() == id);
        if (removed) save();
        return removed;
    }

    public void deleteCompletedTasks() {
        tasks.removeIf(t -> t.getStatus() == Task.Status.DONE);
        save();
    }

    // ── STATS ────────────────────────────────────────────────────
    public void printStats() {
        long total   = tasks.size();
        long done    = tasks.stream().filter(t -> t.getStatus() == Task.Status.DONE).count();
        long pending = total - done;
        long overdue = tasks.stream().filter(Task::isOverdue).count();
        long high    = tasks.stream().filter(t -> t.getPriority() == Task.Priority.HIGH).count();

        System.out.println("\n  ┌─────────────── Stats ───────────────┐");
        System.out.printf ("  │  Total tasks : %-4d                  │%n", total);
        System.out.printf ("  │  Pending     : %-4d                  │%n", pending);
        System.out.printf ("  │  Completed   : %-4d                  │%n", done);
        System.out.printf ("  │  Overdue     : %-4d                  │%n", overdue);
        System.out.printf ("  │  High prio   : %-4d                  │%n", high);
        System.out.println("  └─────────────────────────────────────┘");
    }

    private void save() {
        fileHandler.saveTasks(tasks);
    }
}