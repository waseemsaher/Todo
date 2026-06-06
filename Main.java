import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {

    static final String DATA_FILE = "tasks.csv";
    static Scanner      scanner   = new Scanner(System.in);
    static TaskManager  manager   = new TaskManager(DATA_FILE);

    public static void main(String[] args) {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1"  -> addTask();
                case "2"  -> listTasks();
                case "3"  -> viewTask();
                case "4"  -> updateTask();
                case "5"  -> markDone();
                case "6"  -> deleteTask();
                case "7"  -> searchTasks();
                case "8"  -> filterTasks();
                case "9"  -> manager.printStats();
                case "10" -> manager.deleteCompletedTasks();
                case "0"  -> running = false;
                default   -> System.out.println("  Invalid option. Try again.");
            }
        }
        System.out.println("\n  Bye! Tasks saved to " + DATA_FILE);
    }

    // ── MENU ──────────────────────────────────────────────────────
    static void printBanner() {
        System.out.println("""
            ╔══════════════════════════════════════╗
            ║        Java Todo Manager             ║
            ║  Tasks saved to: tasks.csv           ║
            ╚══════════════════════════════════════╝
            """);
    }

    static void printMenu() {
        System.out.println("""
            \n  ── Main Menu ──────────────────────────
               1. Add task          2. List all tasks
               3. View task         4. Update task
               5. Mark done         6. Delete task
               7. Search            8. Filter tasks
               9. Stats            10. Clear completed
               0. Exit
            ────────────────────────────────────────""");
        System.out.print("  Choice: ");
    }

    // ── ADD ───────────────────────────────────────────────────────
    static void addTask() {
        System.out.println("\n  ─── Add New Task ───");
        System.out.print("  Title: ");
        String title = scanner.nextLine().trim();
        if (title.isEmpty()) { System.out.println("  Title cannot be empty."); return; }

        System.out.print("  Description: ");
        String desc = scanner.nextLine().trim();

        Task.Priority priority = promptPriority();
        LocalDate deadline     = promptDate("  Deadline (yyyy-MM-dd): ");
        if (deadline == null) return;

        Task t = manager.addTask(title, desc, priority, deadline);
        System.out.println("  ✓ Task added: " + t);
    }

    // ── LIST ──────────────────────────────────────────────────────
    static void listTasks() {
        System.out.println("\n  Sort by: 1) Default  2) Deadline  3) Priority");
        System.out.print("  Choice: ");
        String s = scanner.nextLine().trim();
        List<Task> list = switch (s) {
            case "2" -> manager.getSortedByDeadline();
            case "3" -> manager.getSortedByPriority();
            default  -> manager.getAllTasks();
        };
        printTaskList(list);
    }

    static void printTaskList(List<Task> list) {
        if (list.isEmpty()) { System.out.println("  No tasks found."); return; }
        System.out.println();
        for (Task t : list) System.out.println("  " + t);
    }

    // ── VIEW ──────────────────────────────────────────────────────
    static void viewTask() {
        int id = promptId();
        if (id < 0) return;
        manager.findById(id).ifPresentOrElse(
            t -> {
                System.out.println("\n  ─── Task #" + t.getId() + " ───");
                System.out.println("  Title       : " + t.getTitle());
                System.out.println("  Description : " + t.getDescription());
                System.out.println("  Priority    : " + t.getPriority());
                System.out.println("  Deadline    : " + t.getDeadline().format(Task.DATE_FMT));
                System.out.println("  Status      : " + t.getStatus()
                    + (t.isOverdue() ? " [OVERDUE]" : ""));
            },
            () -> System.out.println("  Task not found.")
        );
    }

    // ── UPDATE ────────────────────────────────────────────────────
    static void updateTask() {
        int id = promptId();
        if (id < 0) return;
        manager.findById(id).ifPresentOrElse(
            t -> {
                System.out.println("  Editing: " + t);
                System.out.print("  New title [" + t.getTitle() + "]: ");
                String title = scanner.nextLine().trim();
                if (title.isEmpty()) title = t.getTitle();

                System.out.print("  New description [" + t.getDescription() + "]: ");
                String desc = scanner.nextLine().trim();
                if (desc.isEmpty()) desc = t.getDescription();

                System.out.print("  New priority (leave blank to keep " + t.getPriority() + "): ");
                String ps = scanner.nextLine().trim();
                Task.Priority priority = ps.isEmpty() ? t.getPriority() : parsePriority(ps);

                System.out.print("  New deadline [" + t.getDeadline().format(Task.DATE_FMT) + "]: ");
                String ds = scanner.nextLine().trim();
                LocalDate deadline = ds.isEmpty() ? t.getDeadline() : parseDate(ds);
                if (deadline == null) return;

                manager.updateTask(id, title, desc, priority, deadline);
                System.out.println("  ✓ Task updated.");
            },
            () -> System.out.println("  Task not found.")
        );
    }

    // ── MARK DONE ─────────────────────────────────────────────────
    static void markDone() {
        int id = promptId();
        if (id < 0) return;
        System.out.print("  Mark as (1) Done or (2) Pending? ");
        String choice = scanner.nextLine().trim();
        boolean ok = choice.equals("2") ? manager.markPending(id) : manager.markDone(id);
        System.out.println(ok ? "  ✓ Status updated." : "  Task not found.");
    }

    // ── DELETE ────────────────────────────────────────────────────
    static void deleteTask() {
        int id = promptId();
        if (id < 0) return;
        System.out.print("  Delete task #" + id + "? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println(manager.deleteTask(id) ? "  ✓ Deleted." : "  Task not found.");
        }
    }

    // ── SEARCH ────────────────────────────────────────────────────
    static void searchTasks() {
        System.out.print("  Search keyword: ");
        String kw = scanner.nextLine().trim();
        printTaskList(manager.search(kw));
    }

    // ── FILTER ────────────────────────────────────────────────────
    static void filterTasks() {
        System.out.println("  Filter by: 1) Priority  2) Status  3) Overdue");
        System.out.print("  Choice: ");
        switch (scanner.nextLine().trim()) {
            case "1" -> {
                Task.Priority p = promptPriority();
                printTaskList(manager.filterByPriority(p));
            }
            case "2" -> {
                System.out.print("  Status (1) Pending  (2) Done: ");
                String s = scanner.nextLine().trim();
                Task.Status status = s.equals("2") ? Task.Status.DONE : Task.Status.PENDING;
                printTaskList(manager.filterByStatus(status));
            }
            case "3" -> printTaskList(manager.getOverdueTasks());
            default  -> System.out.println("  Invalid option.");
        }
    }

    // ── HELPERS ───────────────────────────────────────────────────
    static int promptId() {
        System.out.print("  Task ID: ");
        try { return Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("  Invalid ID."); return -1; }
    }

    static Task.Priority promptPriority() {
        while (true) {
            System.out.print("  Priority (1) HIGH  (2) MEDIUM  (3) LOW: ");
            return switch (scanner.nextLine().trim()) {
                case "1" -> Task.Priority.HIGH;
                case "3" -> Task.Priority.LOW;
                default  -> Task.Priority.MEDIUM;
            };
        }
    }

    static Task.Priority parsePriority(String s) {
        return switch (s.toUpperCase()) {
            case "HIGH", "H", "1"   -> Task.Priority.HIGH;
            case "LOW",  "L", "3"   -> Task.Priority.LOW;
            default                 -> Task.Priority.MEDIUM;
        };
    }

    static LocalDate promptDate(String label) {
        System.out.print(label);
        return parseDate(scanner.nextLine().trim());
    }

    static LocalDate parseDate(String s) {
        try { return LocalDate.parse(s, Task.DATE_FMT); }
        catch (DateTimeParseException e) {
            System.out.println("  Invalid date format. Use yyyy-MM-dd.");
            return null;
        }
    }
}