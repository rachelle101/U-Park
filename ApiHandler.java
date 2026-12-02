package upark.server;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import upark.model.HistoryRecord;
import upark.model.ParkingArea;
import upark.model.ParkingLot;
import upark.model.Report;
import upark.model.Vehicle;
import upark.model.VehicleFactory;
import upark.service.AuthService;
import upark.service.ReportService;
import upark.storage.DataStore;
import upark.storage.Json;

/**
 * ApiHandler
 * The "door" between the website (JavaScript) and the Java program.
 * The browser sends a request such as  POST /api/checkin  and this class
 * calls the right Java method, then answers with JSON.
 *
 *   Visitors (no login)                    Admin only (needs login)
 *   GET  /api/meta                         POST   /api/checkin
 *   GET  /api/lot   (plates hidden)        POST   /api/checkout
 *   POST /api/login                        PUT    /api/history/{id}
 *   POST /api/reports                      GET    /api/reports
 *                                          POST   /api/reports/{id}/resolve
 *   GET  /api/lot   (with admin login      DELETE /api/reports/{id}
 *                    = plates + history)   POST   /api/logout, GET /api/session
 */
public class ApiHandler implements HttpHandler {
    private final DataStore store;
    private final ParkingLot lot;
    private final ReportService reports;
    private final AuthService auth;

    public ApiHandler(DataStore store, AuthService auth) {
        this.store = store;
        this.lot = store.getLot();
        this.reports = store.getReports();
        this.auth = auth;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            synchronized (this) { // one request at a time, so the data never gets mixed up
                route(exchange);
            }
        } catch (SecurityException e) {
            send(exchange, 401, error(e.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            send(exchange, 400, error(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            send(exchange, 500, error("Something went wrong on the server."));
        }
    }

    private void route(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String[] parts = exchange.getRequestURI().getPath().substring("/api".length()).split("/");
        // "/lot" -> ["", "lot"],  "/reports/3/resolve" -> ["", "reports", "3", "resolve"]
        String first = parts.length > 1 ? parts[1] : "";
        String token = readToken(exchange);

        if (method.equals("GET") && first.equals("meta")) {
            send(exchange, 200, meta());

        } else if (method.equals("GET") && first.equals("lot")) {
            send(exchange, 200, lotData(auth.isLoggedIn(token)));

        } else if (method.equals("POST") && first.equals("login")) {
            Map<String, Object> body = readBody(exchange);
            String newToken = auth.login((String) body.get("email"), (String) body.get("password"));
            Map<String, Object> answer = new LinkedHashMap<>();
            answer.put("token", newToken);
            answer.put("name", auth.getName(newToken));
            send(exchange, 200, answer);

        } else if (method.equals("POST") && first.equals("logout")) {
            auth.logout(token);
            send(exchange, 200, ok());

        } else if (method.equals("GET") && first.equals("session")) {
            requireAdmin(token);
            Map<String, Object> answer = new LinkedHashMap<>();
            answer.put("name", auth.getName(token));
            answer.put("email", auth.getEmail(token));
            send(exchange, 200, answer);

        } else if (method.equals("POST") && first.equals("checkin")) {
            requireAdmin(token);
            Map<String, Object> body = readBody(exchange);
            Vehicle vehicle = lot.checkIn(number(body, "areaId"), number(body, "spotId"),
                    (String) body.get("type"), (String) body.get("plate"));
            store.save();
            send(exchange, 200, vehicleAnswer(vehicle));

        } else if (method.equals("POST") && first.equals("checkout")) {
            requireAdmin(token);
            Map<String, Object> body = readBody(exchange);
            Vehicle vehicle = lot.checkOut(number(body, "areaId"), number(body, "spotId"));
            store.save();
            send(exchange, 200, vehicleAnswer(vehicle));

        } else if (method.equals("PUT") && first.equals("history") && parts.length == 3) {
            requireAdmin(token);
            Map<String, Object> body = readBody(exchange);
            HistoryRecord record = lot.updateRecord(Long.parseLong(parts[2]),
                    (String) body.get("plate"), (String) body.get("type"));
            store.save();
            send(exchange, 200, record.toMap());

        } else if (first.equals("reports")) {
            routeReports(exchange, method, parts, token);

        } else {
            send(exchange, 404, error("Unknown request: " + method + " " + exchange.getRequestURI().getPath()));
        }
    }

    private void routeReports(HttpExchange exchange, String method, String[] parts, String token) throws IOException {
        if (method.equals("POST") && parts.length == 2) { // anyone can send a report
            Map<String, Object> body = readBody(exchange);
            Report report = reports.add((String) body.get("type"), (String) body.get("description"));
            store.save();
            send(exchange, 200, report.toMap());

        } else if (method.equals("GET") && parts.length == 2) {
            requireAdmin(token);
            List<Object> list = new ArrayList<>();
            for (Report report : reports.list()) {
                list.add(report.toMap());
            }
            Map<String, Object> answer = new LinkedHashMap<>();
            answer.put("reports", list);
            send(exchange, 200, answer);

        } else if (method.equals("POST") && parts.length == 4 && parts[3].equals("resolve")) {
            requireAdmin(token);
            reports.resolve(Long.parseLong(parts[2]));
            store.save();
            send(exchange, 200, ok());

        } else if (method.equals("DELETE") && parts.length == 3) {
            requireAdmin(token);
            reports.remove(Long.parseLong(parts[2]));
            store.save();
            send(exchange, 200, ok());

        } else {
            send(exchange, 404, error("Unknown reports request."));
        }
    }

    /* ---------------------- answers (Java -> JSON data) ---------------------- */

    private Map<String, Object> meta() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("vehicleTypes", VehicleFactory.TYPES);
        map.put("platePattern", VehicleFactory.PLATE_PATTERN);
        map.put("plateMessage", VehicleFactory.PLATE_MESSAGE);
        map.put("reportTypes", Report.TYPES);
        return map;
    }

    /** Guests get the map without plate numbers. The admin also gets the history. */
    private Map<String, Object> lotData(boolean isAdmin) {
        List<Object> areaList = new ArrayList<>();
        for (ParkingArea area : lot.getAreas()) {
            areaList.add(area.toMap(isAdmin));
        }
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("areas", areaList);
        if (isAdmin) {
            List<Object> historyList = new ArrayList<>();
            for (HistoryRecord record : lot.getHistory()) {
                historyList.add(record.toMap());
            }
            map.put("history", historyList);
        }
        return map;
    }

    private Map<String, Object> vehicleAnswer(Vehicle vehicle) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("vehicle", vehicle.toMap(true));
        return map;
    }

    private Map<String, Object> ok() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("ok", true);
        return map;
    }

    private Map<String, Object> error(String message) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("error", message);
        return map;
    }

    /* ---------------------------- small helpers ---------------------------- */

    private void requireAdmin(String token) {
        if (!auth.isLoggedIn(token)) {
            throw new SecurityException("Please log in as admin first.");
        }
    }

    private String readToken(HttpExchange exchange) {
        String header = exchange.getRequestHeaders().getFirst("Authorization");
        return header != null && header.startsWith("Bearer ") ? header.substring(7) : null;
    }

    private Map<String, Object> readBody(HttpExchange exchange) throws IOException {
        String text = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return Json.parseObject(text);
    }

    private int number(Map<String, Object> body, String key) {
        Object value = body.get(key);
        if (!(value instanceof Number)) {
            throw new IllegalArgumentException("Missing value: " + key);
        }
        return ((Number) value).intValue();
    }

    private void send(HttpExchange exchange, int status, Object data) throws IOException {
        byte[] bytes = Json.stringify(data).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
