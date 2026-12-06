
const message = document.getElementById("message");

function showMessage(text, success) {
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

        if (!response.ok) throw new Error(result);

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

// Add Expense
document.getElementById("expenseForm").addEventListener(
    "submit", async function(event) {
        event.preventDefault();

        const success = await sendData("/api/expenses", [
            document.getElementById("expenseCycleId").value,
            document.getElementById("expenseDescription").value,
            document.getElementById("expenseAmount").value
        ]);

        if (success) this.reset();
    }
);

// Record Harvest
document.getElementById("harvestForm").addEventListener(
    "submit", async function(event) {
        event.preventDefault();

        const success = await sendData("/api/harvests", [
            document.getElementById("harvestCycleId").value,
            document.getElementById("harvestQuantity").value,
            document.getElementById("harvestPrice").value
        ]);

        if (success) this.reset();
    }
);

// Generate Financial Report
document.getElementById("reportForm").addEventListener(
    "submit", async function(event) {
        event.preventDefault();

        const cycleId = document.getElementById("reportCycleId").value;
        const resultBox = document.getElementById("reportResult");

        try {
            const response = await fetch("/api/reports", {
                method: "POST",
                headers: {
                    "Content-Type": "text/plain"
                },
                body: cycleId
            });

            if (!response.ok) {
                throw new Error(await response.text());
            }

            const report = await response.json();

            resultBox.innerHTML = `
                <h3>Financial Summary — Cycle ${report.cycleId}</h3>
                <p>Total Income: ₹${Number(report.totalIncome).toFixed(2)}</p>
                <p>Total Expenses: ₹${Number(report.totalExpenses).toFixed(2)}</p>
                <h3>Profit / Loss: ₹${Number(report.profitOrLoss).toFixed(2)}</h3>
            `;

            showMessage("Financial report generated successfully!", true);

        } catch (error) {
            showMessage(error.message, false);
        }
    }
);

// Refresh buttons
document.getElementById("refreshFarms").addEventListener(
    "click", loadFarmRecords
);

document.getElementById("refreshCrops").addEventListener(
    "click", loadCropRecords
);

// Load everything when website opens
loadDashboard();
loadFarmRecords();
loadCropRecords();
