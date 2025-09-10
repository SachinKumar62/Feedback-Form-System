package com.project.feedback;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

public class App {
    public static void main(String[] args) throws Exception {
        String jdbcUrl = "jdbc:mysql://localhost:3306/feedback_system?useSSL=false&allowPublicKeyRetrieval=true";
        String dbUser = "root";
        String dbPass = "password";
        int port = 8080;

        FeedbackDAO dao = new FeedbackDAO(jdbcUrl, dbUser, dbPass);
        dao.init();
        FeedbackService service = new FeedbackService(dao, "data.txt");
        ObjectMapper mapper = new ObjectMapper();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/submit", (HttpExchange ex) -> {
            if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
                ex.sendResponseHeaders(405, -1);
                return;
            }
            try (InputStream is = ex.getRequestBody()) {
                Feedback f = mapper.readValue(is, Feedback.class);
                service.save(f);
                String response = "{\"message\":\"Saved\"}";
                byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
                ex.getResponseHeaders().add("Content-Type", "application/json");
                ex.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
            } catch (Exception e) {
                e.printStackTrace();
                byte[] b = ("{\"error\":\"" + e.getMessage() + "\"}").getBytes(StandardCharsets.UTF_8);
                ex.getResponseHeaders().add("Content-Type", "application/json");
                ex.sendResponseHeaders(400, b.length);
                try (OutputStream os = ex.getResponseBody()) { os.write(b); }
            }
        });

        server.start();
        System.out.println("Server listening at http://localhost:" + port);
    }
}
