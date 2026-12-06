
const message = document.getElementById("message");

function showMessage(text, success) {
    if (!message) return;

    message.textContent = text;
    message.style.color = success ? "green" : "red";
}

// Send data to Java
async function sendData(url, values) {
    try {
        const response = await fetch(url, {
            method: "POST",
            headers: {
                "Content-Type": "text/plain"
            },
            body: values.join("|")
        });

        const result = await response.text();

        if (!response.ok) {
            throw new Error(result);
        }

        showMessage(result, true);

        await loadDashboard();
        await loadFarmRecords();
        await loadCropRecords();

        return true;

    } catch (error) {
        showMessage(error.message || "Request failed", false);
        return false;
    }
}

// Load dashboard
async function loadDashboard() {
    try {
        const response = await fetch("/api/dashboard");

        if (!response.ok) {
            throw new Error("Unable to load dashboard");
        }

        const data = await response.json();

        document.getElementById("farmCount").textContent = data.farms;
        document.getElementById("fieldCount").textContent = data.fields;
        document.getElementById("cropCount").textContent = data.crops;

    } catch (error) {
        showMessage(error.message, false);
    }
}

// Load farm records
async function loadFarmRecords() {
    const tableBody = document.getElementById("farmTableBody");

    try {
        const response = await fetch("/api/farms/list");

        if (!response.ok) {
            throw new Error("Unable to load farm records");
        }

        const farms = await response.json();

        tableBody.innerHTML = "";

        if (farms.length === 0) {
            tableBody.innerHTML =
                '<tr><td colspan="4">No farm records found.</td></tr>';
            return;
        }

        farms.forEach(farm => {
            const row = document.createElement("tr");

            [farm.farmId, farm.farmerName, farm.farmName]
                .forEach(value => {
                    const cell = document.createElement("td");
                    cell.textContent = value;
                    row.appendChild(cell);
                });

            const actionCell = document.createElement("td");
            const deleteButton = document.createElement("button");

            deleteButton.textContent = "Delete";
            deleteButton.className = "delete-btn";
            deleteButton.type = "button";

            deleteButton.addEventListener("click", function() {
                deleteFarm(farm.farmId, farm.farmName);
            });

            actionCell.appendChild(deleteButton);
            row.appendChild(actionCell);

            tableBody.appendChild(row);
        });

    } catch (error) {
        tableBody.innerHTML =
            '<tr><td colspan="4">Unable to load farm records.</td></tr>';
        showMessage(error.message, false);
    }
}

// Delete farm and related records
async function deleteFarm(farmId, farmName) {
    const confirmed = confirm(
        "Are you sure you want to delete " + farmName +
        "?\n\nAll fields and crop records belonging to this farm " +
        "will also be permanently deleted."
    );

    if (!confirmed) return;

    try {
        const response = await fetch("/api/farms/delete", {
            method: "POST",
            headers: {
                "Content-Type": "text/plain"
            },
            body: String(farmId)
        });

        const result = await response.text();

        if (!response.ok) {
            throw new Error(result);
        }

        showMessage(result, true);

        await loadDashboard();
        await loadFarmRecords();
        await loadCropRecords();

    } catch (error) {
        showMessage(error.message, false);
    }
}

// Load crop records
async function loadCropRecords() {
    const tableBody = document.getElementById("cropTableBody");

    try {
        const response = await fetch("/api/crops/list");

        if (!response.ok) {
            throw new Error("Unable to load crop records");
        }

        const crops = await response.json();

        tableBody.innerHTML = "";

        if (crops.length === 0) {
            tableBody.innerHTML =
                '<tr><td colspan="5">No crop records found.</td></tr>';
            return;
        }

        crops.forEach(crop => {
            const row = document.createElement("tr");

            [
                crop.cycleId,
                crop.fieldId,
                crop.cropName,
                crop.cropType,
                crop.sowingDate
            ].forEach(value => {
                const cell = document.createElement("td");
                cell.textContent = value;
                row.appendChild(cell);
            });

            tableBody.appendChild(row);
        });

    } catch (error) {
        tableBody.innerHTML =
            '<tr><td colspan="5">Unable to load crop records.</td></tr>';
        showMessage(error.message, false);
    }
}

// Add Farm
document.getElementById("farmForm").addEventListener(
    "submit", async function(event) {
        event.preventDefault();

        const success = await sendData("/api/farms", [
            document.getElementById("farmerName").value,
            document.getElementById("farmName").value
        ]);

        if (success) this.reset();
    }
);

// Add Field
document.getElementById("fieldForm").addEventListener(
    "submit", async function(event) {
        event.preventDefault();

        const success = await sendData("/api/fields", [
            document.getElementById("farmId").value,
            document.getElementById("fieldName").value,
            document.getElementById("area").value
        ]);

        if (success) this.reset();
    }
);

// Add Crop
document.getElementById("cropForm").addEventListener(
    "submit", async function(event) {
        event.preventDefault();

        const success = await sendData("/api/crops", [
            document.getElementById("fieldId").value,
            document.getElementById("cropType").value,
            document.getElementById("cropName").value,
            document.getElementById("sowingDate").value
        ]);

        if (success) this.reset();
    }
);

// Refresh Farm and Crop records
document.getElementById("refreshFarms").addEventListener(
    "click", loadFarmRecords
);

document.getElementById("refreshCrops").addEventListener(
    "click", loadCropRecords
);


// ======================================
// TASK MANAGEMENT
// ======================================

// Add Task
document.getElementById("taskForm").addEventListener(
    "submit", async function(event) {
        event.preventDefault();

        const cycleId = document.getElementById("taskCycleId").value;
        const taskName = document.getElementById("taskName").value;
        const dueDate = document.getElementById("taskDueDate").value;
        const reminderTime =
            document.getElementById("taskReminderTime").value;

        try {
            const response = await fetch("/api/tasks", {
                method: "POST",
                headers: {
                    "Content-Type": "text/plain"
                },
                body: [
                    cycleId,
                    taskName,
                    dueDate,
                    reminderTime
                ].join("|")
            });

            const result = await response.text();

            if (!response.ok) {
                throw new Error(result);
            }

            showMessage(result, true);
            this.reset();

            document.getElementById("taskReminderTime").value = "09:00";

            await loadTasks();

        } catch (error) {
            showMessage(error.message, false);
        }
    }
);

// Update Task Status
async function updateTaskStatus(taskId, status) {
    try {
        const response = await fetch("/api/tasks/update", {
            method: "POST",
            headers: {
                "Content-Type": "text/plain"
            },
            body: [taskId, status].join("|")
        });

        const result = await response.text();

        if (!response.ok) {
            throw new Error(result);
        }

        showMessage(result, true);

        if (status === "Completed" &&
            activeAlarmTask &&
            Number(activeAlarmTask.taskId) === Number(taskId)) {
            stopAlarm();
        }

        await loadTasks();

    } catch (error) {
        showMessage(error.message, false);
    }
}

// Delete Task
async function deleteTask(taskId, taskName) {
    const confirmed = confirm(
        "Are you sure you want to delete the task '" +
        taskName + "'?"
    );

    if (!confirmed) return;

    try {
        const response = await fetch("/api/tasks/delete", {
            method: "POST",
            headers: {
                "Content-Type": "text/plain"
            },
            body: String(taskId)
        });

        const result = await response.text();

        if (!response.ok) {
            throw new Error(result);
        }

        // Stop the alarm if this task is currently ringing
        if (activeAlarmTask &&
            Number(activeAlarmTask.taskId) === Number(taskId)) {
            stopAlarm();
        }

        // Remove this task's reminder tracking for today
        alertedTasks.delete(String(taskId) + "-" + getLocalDate());

        showMessage(result, true);

        await loadTasks();

    } catch (error) {
        showMessage(error.message || "Unable to delete task.", false);
    }
}

// Load all tasks
async function loadTasks() {
    const tableBody = document.getElementById("taskTableBody");

    try {
        const response = await fetch("/api/tasks");

        if (!response.ok) {
            throw new Error("Unable to load tasks");
        }

        const tasks = await response.json();

        tableBody.innerHTML = "";

        if (tasks.length === 0) {
            tableBody.innerHTML =
                '<tr><td colspan="7">No tasks found.</td></tr>';
        }

        tasks.forEach(task => {
            const row = document.createElement("tr");

            [
                task.taskId,
                task.cycleId,
                task.taskName,
                task.dueDate,
                task.reminderTime,
                task.status
            ].forEach(value => {
                const cell = document.createElement("td");
                cell.textContent = value;
                row.appendChild(cell);
            });

            const actionCell = document.createElement("td");

            // Status button
            const statusButton = document.createElement("button");

            statusButton.type = "button";

            if (task.status === "Completed") {
                statusButton.textContent = "Mark Pending";
                statusButton.addEventListener("click", () => {
                    updateTaskStatus(task.taskId, "Pending");
                });
            } else {
                statusButton.textContent = "Mark Completed";
                statusButton.addEventListener("click", () => {
                    updateTaskStatus(task.taskId, "Completed");
                });
            }

            // Delete button
            const deleteButton = document.createElement("button");

            deleteButton.type = "button";
            deleteButton.textContent = "Delete";
            deleteButton.className = "delete-btn";
            deleteButton.style.marginLeft = "6px";

            deleteButton.addEventListener("click", () => {
                deleteTask(task.taskId, task.taskName);
            });

            actionCell.appendChild(statusButton);
            actionCell.appendChild(deleteButton);

            row.appendChild(actionCell);
            tableBody.appendChild(row);
        });

        renderTaskReminders(tasks);
        checkDueTaskAlarms(tasks);

    } catch (error) {
        tableBody.innerHTML =
            '<tr><td colspan="7">Unable to load tasks.</td></tr>';

        showMessage(error.message, false);
    }
}

// Create reminder display area if missing
function getTaskReminderBox() {
    let reminderBox = document.getElementById("taskReminders");

    if (!reminderBox) {
        reminderBox = document.createElement("div");
        reminderBox.id = "taskReminders";
        reminderBox.className = "card inner-card";

        const taskSection = document.getElementById("taskManagement");
        taskSection.appendChild(reminderBox);
    }

    return reminderBox;
}

// Display today's and overdue tasks
function renderTaskReminders(tasks) {
    const reminderBox = getTaskReminderBox();
    const today = getLocalDate();

    const pendingTasks = tasks.filter(task =>
        task.status !== "Completed" &&
        task.dueDate <= today
    );

    reminderBox.innerHTML = "";

    const heading = document.createElement("h3");
    heading.textContent = "Task Reminders";
    reminderBox.appendChild(heading);

    if (pendingTasks.length === 0) {
        const paragraph = document.createElement("p");
        paragraph.textContent = "No pending or overdue reminders.";
        reminderBox.appendChild(paragraph);
        return;
    }

    pendingTasks.forEach(task => {
        const paragraph = document.createElement("p");

        paragraph.textContent =
            task.taskName + " - Due: " + task.dueDate +
            " at " + task.reminderTime +
            " (" + task.status + ")";

        reminderBox.appendChild(paragraph);
    });
}

// Get local date in YYYY-MM-DD format
function getLocalDate() {
    const now = new Date();

    return [
        now.getFullYear(),
        String(now.getMonth() + 1).padStart(2, "0"),
        String(now.getDate()).padStart(2, "0")
    ].join("-");
}


// ======================================
// ALARM AND NOTIFICATION SYSTEM
// ======================================

let audioContext = null;
let alarmInterval = null;
let activeAlarmTask = null;

const alertedTasks = new Set();

// Prepare audio when user enables alarms
async function unlockAlarmAudio() {
    try {
        if (!audioContext) {
            const AudioContextClass =
                window.AudioContext || window.webkitAudioContext;

            if (!AudioContextClass) {
                throw new Error("Audio is not supported by this browser.");
            }

            audioContext = new AudioContextClass();
        }

        if (audioContext.state === "suspended") {
            await audioContext.resume();
        }

        return audioContext.state === "running";

    } catch (error) {
        console.log("Audio setup error:", error);
        return false;
    }
}

// Play one beep
function playAlarmSound() {
    if (!audioContext || audioContext.state !== "running") {
        console.log("Alarm audio is not running.");
        return;
    }

    try {
        const oscillator = audioContext.createOscillator();
        const gain = audioContext.createGain();

        oscillator.type = "sine";
        oscillator.frequency.value = 880;

        gain.gain.setValueAtTime(0.001, audioContext.currentTime);
        gain.gain.linearRampToValueAtTime(
            0.18,
            audioContext.currentTime + 0.04
        );
        gain.gain.setValueAtTime(
            0.18,
            audioContext.currentTime + 0.45
        );
        gain.gain.linearRampToValueAtTime(
            0.001,
            audioContext.currentTime + 0.65
        );

        oscillator.connect(gain);
        gain.connect(audioContext.destination);

        oscillator.start();
        oscillator.stop(audioContext.currentTime + 0.7);

        oscillator.onended = () => {
            oscillator.disconnect();
            gain.disconnect();
        };

    } catch (error) {
        console.log("Alarm sound error:", error);
    }
}

// Start repeating alarm
function startAlarm(task) {
    if (alarmInterval) return;

    activeAlarmTask = task;

    const stopButton = document.getElementById("stopAlarmButton");

    if (stopButton) {
        stopButton.style.display = "inline-block";
    }

    playAlarmSound();

    alarmInterval = setInterval(() => {
        playAlarmSound();
    }, 1800);

    showMessage(
        "Alarm ringing for: " + task.taskName,
        false
    );
}

// Stop repeating alarm
function stopAlarm() {
    if (alarmInterval) {
        clearInterval(alarmInterval);
        alarmInterval = null;
    }

    activeAlarmTask = null;

    const stopButton = document.getElementById("stopAlarmButton");

    if (stopButton) {
        stopButton.style.display = "none";
    }

    showMessage("Task alarm stopped.", true);
}

// Show browser notification
function showTaskNotification(task) {
    if ("Notification" in window &&
        Notification.permission === "granted") {

        try {
            new Notification("KisanMitra Task Reminder", {
                body: "It's time for: " + task.taskName
            });
        } catch (error) {
            console.log("Notification error:", error);
        }
    }
}

// Enable alarm and notifications
async function enableTaskAlarms() {
    if (!("Notification" in window)) {
        alert("This browser does not support notifications.");
        return;
    }

    // Unlock audio directly from the button click
    const audioReady = await unlockAlarmAudio();

    if (Notification.permission === "default") {
        try {
            await Notification.requestPermission();
        } catch (error) {
            console.log("Notification permission error:", error);
        }
    }

    if (Notification.permission === "granted") {
        if (audioReady) {
            playAlarmSound();

            showMessage(
                "Alarms and notifications enabled successfully!",
                true
            );
        } else {
            showMessage(
                "Notifications enabled, but audio could not start. Try enabling again.",
                false
            );
        }
    } else {
        showMessage(
            "Allow notifications in your browser site settings.",
            false
        );
    }
}

// Create Enable and Stop buttons
function createAlarmButton() {
    if (document.getElementById("enableAlarmButton")) return;

    const reminderBox = getTaskReminderBox();

    const enableButton = document.createElement("button");

    enableButton.id = "enableAlarmButton";
    enableButton.type = "button";
    enableButton.textContent = "Enable Alarm & Notifications";
    enableButton.addEventListener("click", enableTaskAlarms);

    const stopButton = document.createElement("button");

    stopButton.id = "stopAlarmButton";
    stopButton.type = "button";
    stopButton.textContent = "Stop Alarm";
    stopButton.style.display = "none";
    stopButton.style.marginLeft = "10px";
    stopButton.addEventListener("click", stopAlarm);

    reminderBox.parentNode.insertBefore(enableButton, reminderBox);
    enableButton.insertAdjacentElement("afterend", stopButton);
}

// Check whether any task has reached its reminder time
function checkDueTaskAlarms(tasks) {
    const today = getLocalDate();
    const now = new Date();

    const currentMinutes =
        now.getHours() * 60 + now.getMinutes();

    tasks.forEach(task => {
        if (task.status === "Completed" ||
            task.dueDate !== today) {
            return;
        }

        const reminderTime = task.reminderTime || "09:00";
        const parts = reminderTime.split(":");

        const reminderMinutes =
            Number(parts[0]) * 60 + Number(parts[1]);

        const alarmKey = task.taskId + "-" + task.dueDate;

        if (currentMinutes >= reminderMinutes &&
            !alertedTasks.has(alarmKey)) {

            alertedTasks.add(alarmKey);

            showTaskNotification(task);

            if (!alarmInterval) {
                startAlarm(task);
            }
        }
    });
}


// ======================================
// REFRESH AND INITIALIZE
// ======================================

// Refresh Tasks button
document.getElementById("refreshTasks").addEventListener(
    "click", loadTasks
);

// Load everything when website opens
async function initializeWebsite() {
    createAlarmButton();

    await loadDashboard();
    await loadFarmRecords();
    await loadCropRecords();
    await loadTasks();
}

// Start website
initializeWebsite();

// Check reminders every 15 seconds
setInterval(loadTasks, 15000);
