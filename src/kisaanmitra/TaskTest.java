
package kisanmitra;

import java.time.LocalDate;
import java.util.List;

public class TaskTest {

    public static void main(String[] args) {

        TaskService service = new TaskService();

        // Add a sample task
        Task task = new Task(
            1,
            "Water the crops",
            LocalDate.now(),
            "Pending"
        );

        if (service.addTask(task)) {
            System.out.println("Task added successfully!");
        } else {
            System.out.println("Task could not be added.");
        }

        // Display all tasks
        List<Task> tasks = service.getAllTasks();

        System.out.println("\n===== TASK LIST =====");

        for (Task t : tasks) {
            System.out.println(
                t.getTaskId() + " | "
                + t.getTaskName() + " | "
                + t.getDueDate() + " | "
                + t.getStatus()
            );
        }

        // Check reminders
        ConsoleNotifier notifier = new ConsoleNotifier();
        service.checkReminders(notifier);
    }
}
