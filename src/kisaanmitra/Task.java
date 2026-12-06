
package kisanmitra;

import java.time.LocalDate;

public class Task {

    private int taskId;
    private int cycleId;
    private String taskName;
    private LocalDate dueDate;
    private String status;

    public Task(int cycleId, String taskName,
                LocalDate dueDate, String status) {
        this.cycleId = cycleId;
        this.taskName = taskName;
        this.dueDate = dueDate;
        this.status = status;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getCycleId() {
        return cycleId;
    }

    public String getTaskName() {
        return taskName;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
