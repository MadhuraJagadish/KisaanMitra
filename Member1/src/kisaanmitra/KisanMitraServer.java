
package kisanmitra;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.sql.*;
import java.time.LocalDate;
import java.util.Arrays;

public class KisanMitraServer {

    private static final String URL =
            "jdbc:mysql://127.0.0.1:3306/kisanmitra";
    private static final String USER = "root";

    private static char[] password;

    public static void main(String[] args) throws Exception {

        Console console = System.console();

        if (console == null) {
            System.out.println("Run using VS Code terminal.");
            return;
        }

        password = console.readPassword("Enter MySQL password: ");

        try (Connection con = DriverManager.getConnection(
                URL, USER, new String(password))) {

            System.out.println("Database connected successfully!");

            HttpServer server = HttpServer.create(
                    new InetSocketAddress(8080), 0);

            // Serve website files
            server.createContext("/", exchange -> {
                try {
                    String path = exchange.getRequestURI().getPath();

                    if (path.equals("/")) {
                        path = "/index.html";
                    }

                    File webFolder = new File("web");
                    File file = new File(webFolder, path.substring(1));

                    if (!file.getCanonicalPath().startsWith(
                            webFolder.getCanonicalPath() + File.separator)
                            || !file.isFile()) {
                        send(exchange, 404, "File not found");
                        return;
                    }

                    String type = "text/plain";

                    if (path.endsWith(".html")) {
                        type = "text/html";
                    } else if (path.endsWith(".css")) {
                        type = "text/css";
                    } else if (path.endsWith(".js")) {
                        type = "application/javascript";
                    }

                    exchange.getResponseHeaders().set(
                            "Content-Type", type + "; charset=UTF-8");

                    byte[] data = Files.readAllBytes(file.toPath());
                    exchange.sendResponseHeaders(200, data.length);

                    try (OutputStream out = exchange.getResponseBody()) {
                        out.write(data);
                    }

                } catch (Exception e) {
                    send(exchange, 500, e.getMessage());
                }
            });

            // Add Farm
            server.createContext("/api/farms", exchange -> {
                try {
                    String[] values = readValues(exchange);

                    synchronized (con) {
                        Farm farm = new Farm(values[0], values[1]);
                        farm.saveFarm(con);

                        send(exchange, 200,
                                "Farm saved! Farm ID: " + farm.getFarmId());
                    }

                } catch (Exception e) {
                    send(exchange, 400, e.getMessage());
                }
            });

            // View all Farms
            server.createContext("/api/farms/list", exchange -> {
                try {
                    synchronized (con) {
                        String query = "SELECT farm_id, farmer_name, farm_name "
                                + "FROM farms ORDER BY farm_id";

                        try (PreparedStatement ps =
                                con.prepareStatement(query);
                             ResultSet rs = ps.executeQuery()) {

                            StringBuilder json = new StringBuilder("[");
                            boolean first = true;

                            while (rs.next()) {
                                if (!first) {
                                    json.append(",");
                                }

                                json.append("{")
                                    .append("\"farmId\":")
                                    .append(rs.getInt("farm_id"))
                                    .append(",\"farmerName\":\"")
                                    .append(jsonEscape(
                                            rs.getString("farmer_name")))
                                    .append("\",\"farmName\":\"")
                                    .append(jsonEscape(
                                            rs.getString("farm_name")))
                                    .append("\"}");

                                first = false;
                            }

                            json.append("]");
                            sendJson(exchange, 200, json.toString());
                        }
                    }

                } catch (Exception e) {
                    send(exchange, 500, e.getMessage());
                }
            });

            // Delete Farmer and all related records
            server.createContext("/api/farms/delete", exchange -> {
                try {
                    String[] values = readValues(exchange);
                    int farmId = Integer.parseInt(values[0]);

                    synchronized (con) {
                        boolean oldAutoCommit = con.getAutoCommit();

                        try {
                            con.setAutoCommit(false);

                            // Find crop cycles belonging to this farm
                            String cycleQuery =
                                    "SELECT cycle_id FROM crop_cycles "
                                    + "WHERE field_id IN "
                                    + "(SELECT field_id FROM fields WHERE farm_id = ?)";

                            try (PreparedStatement ps =
                                    con.prepareStatement(cycleQuery)) {
                                ps.setInt(1, farmId);

                                try (ResultSet rs = ps.executeQuery()) {
                                    while (rs.next()) {
                                        int cycleId = rs.getInt("cycle_id");

                                        for (String table :
                                                new String[]{"tasks",
                                                    "expenses", "harvests"}) {
                                            String deleteRelated =
                                                    "DELETE FROM " + table
                                                    + " WHERE cycle_id = ?";

                                            try (PreparedStatement delete =
                                                    con.prepareStatement(
                                                            deleteRelated)) {
                                                delete.setInt(1, cycleId);
                                                delete.executeUpdate();
                                            }
                                        }
                                    }
                                }
                            }

                            // Delete crop cycles
                            String deleteCrops =
                                    "DELETE FROM crop_cycles WHERE field_id "
                                    + "IN (SELECT field_id FROM fields "
                                    + "WHERE farm_id = ?)";

                            try (PreparedStatement ps =
                                    con.prepareStatement(deleteCrops)) {
                                ps.setInt(1, farmId);
                                ps.executeUpdate();
                            }

                            // Delete the farm's fields
                            try (PreparedStatement ps =
                                    con.prepareStatement(
                                            "DELETE FROM fields WHERE farm_id = ?")) {
                                ps.setInt(1, farmId);
                                ps.executeUpdate();
                            }

                            // Delete the farm
                            int deleted;

                            try (PreparedStatement ps =
                                    con.prepareStatement(
                                            "DELETE FROM farms WHERE farm_id = ?")) {
                                ps.setInt(1, farmId);
                                deleted = ps.executeUpdate();
                            }

                            if (deleted == 0) {
                                throw new SQLException("Farm ID not found.");
                            }

                            con.commit();

                            send(exchange, 200,
                                    "Farm and all related records deleted successfully!");

                        } catch (Exception e) {
                            con.rollback();
                            throw e;

                        } finally {
                            con.setAutoCommit(oldAutoCommit);
                        }
                    }

                } catch (Exception e) {
                    send(exchange, 400, e.getMessage());
                }
            });

            // Add Field
            server.createContext("/api/fields", exchange -> {
                try {
                    String[] values = readValues(exchange);

                    synchronized (con) {
                        Field field = new Field(
                                Integer.parseInt(values[0]),
                                values[1],
                                Double.parseDouble(values[2]));

                        field.saveField(con);

                        send(exchange, 200,
                                "Field saved! Field ID: "
                                + field.getFieldId());
                    }

                } catch (Exception e) {
                    send(exchange, 400, e.getMessage());
                }
            });

            // Add Crop
            server.createContext("/api/crops", exchange -> {
                try {
                    String[] values = readValues(exchange);

                    synchronized (con) {
                        Crop crop = CropFactory.createCrop(
                                values[1],
                                values[2],
                                LocalDate.parse(values[3]));

                        CropCycle cycle = new CropCycle(
                                Integer.parseInt(values[0]), crop);

                        cycle.saveCropCycle(con);

                        send(exchange, 200,
                                "Crop saved! Cycle ID: " + cycle.getCycleId());
                    }

                } catch (Exception e) {
                    send(exchange, 400, e.getMessage());
                }
            });

            // View all Crop Records
            server.createContext("/api/crops/list", exchange -> {
                try {
                    synchronized (con) {
                        String query =
                                "SELECT cycle_id, field_id, crop_name, "
                                + "crop_type, sowing_date "
                                + "FROM crop_cycles ORDER BY cycle_id";

                        try (PreparedStatement ps =
                                con.prepareStatement(query);
                             ResultSet rs = ps.executeQuery()) {

                            StringBuilder json = new StringBuilder("[");
                            boolean first = true;

                            while (rs.next()) {
                                if (!first) {
                                    json.append(",");
                                }

                                json.append("{")
                                    .append("\"cycleId\":")
                                    .append(rs.getInt("cycle_id"))
                                    .append(",\"fieldId\":")
                                    .append(rs.getInt("field_id"))
                                    .append(",\"cropName\":\"")
                                    .append(jsonEscape(
                                            rs.getString("crop_name")))
                                    .append("\",\"cropType\":\"")
                                    .append(jsonEscape(
                                            rs.getString("crop_type")))
                                    .append("\",\"sowingDate\":\"")
                                    .append(rs.getDate("sowing_date"))
                                    .append("\"}");

                                first = false;
                            }

                            json.append("]");
                            sendJson(exchange, 200, json.toString());
                        }
                    }

                } catch (Exception e) {
                    send(exchange, 500, e.getMessage());
                }
            });

            // Add Expense
            // Request format: cycleId|description|amount
            server.createContext("/api/expenses", exchange -> {
                try {
                    String[] values = readValues(exchange);

                    if (values.length != 3) {
                        throw new IllegalArgumentException(
                                "Provide cycle ID, description and amount.");
                    }

                    int cycleId = Integer.parseInt(values[0]);
                    String description = values[1].trim();
                    double amount = Double.parseDouble(values[2]);

                    if (cycleId <= 0 || description.isEmpty()
                            || !Double.isFinite(amount) || amount <= 0) {
                        throw new IllegalArgumentException(
                                "Invalid expense details.");
                    }

                    synchronized (con) {
                        String query =
                                "INSERT INTO expenses "
                                + "(cycle_id, description, amount) "
                                + "VALUES (?, ?, ?)";

                        try (PreparedStatement ps =
                                con.prepareStatement(query)) {
                            ps.setInt(1, cycleId);
                            ps.setString(2, description);
                            ps.setDouble(3, amount);
                            ps.executeUpdate();
                        }
                    }

                    send(exchange, 200, "Expense saved successfully!");

                } catch (Exception e) {
                    send(exchange, 400, e.getMessage());
                }
            });

            // Add Harvest
            // Request format: cycleId|quantity|pricePerKg
            server.createContext("/api/harvests", exchange -> {
                try {
                    String[] values = readValues(exchange);

                    if (values.length != 3) {
                        throw new IllegalArgumentException(
                                "Provide cycle ID, quantity and price per kg.");
                    }

                    int cycleId = Integer.parseInt(values[0]);
                    double quantity = Double.parseDouble(values[1]);
                    double pricePerKg = Double.parseDouble(values[2]);

                    if (cycleId <= 0
                            || !Double.isFinite(quantity)
                            || !Double.isFinite(pricePerKg)
                            || quantity <= 0 || pricePerKg <= 0) {
                        throw new IllegalArgumentException(
                                "Invalid harvest details.");
                    }

                    synchronized (con) {
                        String query =
                                "INSERT INTO harvests "
                                + "(cycle_id, quantity, price_per_kg) "
                                + "VALUES (?, ?, ?)";

                        try (PreparedStatement ps =
                                con.prepareStatement(query)) {
                            ps.setInt(1, cycleId);
                            ps.setDouble(2, quantity);
                            ps.setDouble(3, pricePerKg);
                            ps.executeUpdate();
                        }
                    }

                    send(exchange, 200, "Harvest saved successfully!");

                } catch (Exception e) {
                    send(exchange, 400, e.getMessage());
                }
            });

            // Financial Report
            // Request format: cycleId
            server.createContext("/api/reports", exchange -> {
                try {
                    String[] values = readValues(exchange);

                    if (values.length != 1) {
                        throw new IllegalArgumentException(
                                "Provide a crop cycle ID.");
                    }

                    int cycleId = Integer.parseInt(values[0]);

                    if (cycleId <= 0) {
                        throw new IllegalArgumentException(
                                "Invalid crop cycle ID.");
                    }

                    synchronized (con) {
                        double income = 0;
                        double expenses = 0;

                        String incomeQuery =
                                "SELECT SUM(quantity * price_per_kg) "
                                + "FROM harvests WHERE cycle_id = ?";

                        try (PreparedStatement ps =
                                con.prepareStatement(incomeQuery)) {
                            ps.setInt(1, cycleId);

                            try (ResultSet rs = ps.executeQuery()) {
                                if (rs.next()) {
                                    income = rs.getDouble(1);
                                }
                            }
                        }

                        String expenseQuery =
                                "SELECT SUM(amount) FROM expenses "
                                + "WHERE cycle_id = ?";

                        try (PreparedStatement ps =
                                con.prepareStatement(expenseQuery)) {
                            ps.setInt(1, cycleId);

                            try (ResultSet rs = ps.executeQuery()) {
                                if (rs.next()) {
                                    expenses = rs.getDouble(1);
                                }
                            }
                        }

                        double profit = income - expenses;

                        String result = "{"
                                + "\"cycleId\":" + cycleId + ","
                                + "\"totalIncome\":" + income + ","
                                + "\"totalExpenses\":" + expenses + ","
                                + "\"profitOrLoss\":" + profit
                                + "}";

                        sendJson(exchange, 200, result);
                    }

                } catch (Exception e) {
                    send(exchange, 400, e.getMessage());
                }
            });

            // Live Dashboard
            server.createContext("/api/dashboard", exchange -> {
                try {
                    synchronized (con) {
                        String query =
                                "SELECT "
                                + "(SELECT COUNT(*) FROM farms) AS farms, "
                                + "(SELECT COUNT(*) FROM fields) AS fields, "
                                + "(SELECT COUNT(*) FROM crop_cycles) AS crops";

                        try (Statement stmt = con.createStatement();
                             ResultSet rs = stmt.executeQuery(query)) {

                            rs.next();

                            String result = "{"
                                    + "\"farms\":" + rs.getInt("farms") + ","
                                    + "\"fields\":" + rs.getInt("fields") + ","
                                    + "\"crops\":" + rs.getInt("crops")
                                    + "}";

                            sendJson(exchange, 200, result);
                        }
                    }

                } catch (Exception e) {
                    send(exchange, 500, e.getMessage());
                }
            });

            server.start();

            System.out.println("KisanMitra website is running!");
            System.out.println("Open http://localhost:8080 in Chrome");

            new java.util.concurrent.CountDownLatch(1).await();

        } catch (SQLException e) {
            System.out.println("Database operation failed!");
            e.printStackTrace();

        } finally {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
        }
    }

    private static String[] readValues(HttpExchange exchange)
            throws IOException {

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(exchange.getRequestBody()));

        String line = reader.readLine();

        if (line == null) {
            throw new IOException("Request data is missing.");
        }

        return line.split("\\|", -1);
    }

    private static String jsonEscape(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }

    private static void sendJson(
            HttpExchange exchange, int status, String message)
            throws IOException {

        byte[] data = message.getBytes("UTF-8");

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

        exchange.sendResponseHeaders(status, data.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(data);
        }
    }

    private static void send(
            HttpExchange exchange, int status, String message)
            throws IOException {

        byte[] data = message.getBytes("UTF-8");

        exchange.getResponseHeaders().set(
                "Content-Type", "text/plain; charset=UTF-8");

        exchange.sendResponseHeaders(status, data.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(data);
        }
    }
}
