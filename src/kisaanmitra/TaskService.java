
package kisanmitra;

import java.time.LocalDate;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskService {

    // Add a new task
    public boolean addTask(Task task) {

        String sql = "INSERT INTO tasks "
                + "(cycle_id, task_name, due_date, status) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, task.getCycleId());
                ps.setString(2, task.getTaskName());
                ps.setDate(3, Date.valueOf(task.getDueDate()));
                ps.setString(4, task.getStatus());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error adding task: " + e.getMessage());
            return false;
        }
    }

    // Retrieve all tasks
    public List<Task> getAllTasks() {

        List<Task> tasks = new ArrayList<>();

        String sql = "SELECT * FROM tasks";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return tasks;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Task task = new Task(
                        rs.getInt("cycle_id"),
                        rs.getString("task_name"),
                        rs.getDate("due_date").toLocalDate(),
                        rs.getString("status")
                    );

                    task.setTaskId(rs.getInt("task_id"));
                    tasks.add(task);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving tasks: " + e.getMessage());
        }

        return tasks;
    }

    // Update task status
    public boolean updateTaskStatus(int taskId, String status) {

        String sql = "UPDATE tasks SET status = ? WHERE task_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, status);
                ps.setInt(2, taskId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error updating task: " + e.getMessage());
            return false;
        }
    }

    // Delete a task
    public boolean deleteTask(int taskId) {

        String sql = "DELETE FROM tasks WHERE task_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, taskId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error deleting task: " + e.getMessage());
            return false;
        }
    }

    // Check and send reminders for pending and overdue tasks
    public void checkReminders(Notifier notifier) {

        List<Task> tasks = getAllTasks();

        LocalDate today = LocalDate.now();

        for (Task task : tasks) {

            if (!"Completed".equalsIgnoreCase(task.getStatus())) {

                if (task.getDueDate().isBefore(today)) {

                    notifier.sendReminder(
                        "OVERDUE TASK: " + task.getTaskName()
                        + " | Due date: " + task.getDueDate()
                    );

                } else if (task.getDueDate().isEqual(today)) {

                    notifier.sendReminder(
                        "TASK DUE TODAY: " + task.getTaskName()
                    );
                }
            }
        }
    }
}
