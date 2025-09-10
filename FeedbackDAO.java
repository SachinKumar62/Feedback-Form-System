package com.project.feedback;

import java.sql.*;

public class FeedbackDAO {
    private final String url;
    private final String user;
    private final String pass;
    public FeedbackDAO(String url, String user, String pass) { this.url = url; this.user = user; this.pass = pass; }

    public void init() throws SQLException {
        try (Connection c = getConn(); Statement s = c.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS feedback (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "name VARCHAR(100) NOT NULL," +
                    "email VARCHAR(150) NOT NULL," +
                    "rating TINYINT NOT NULL," +
                    "category VARCHAR(100)," +
                    "comments TEXT," +
                    "submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
            s.execute(sql);
        }
    }
    private Connection getConn() throws SQLException { return DriverManager.getConnection(url, user, pass); }
    public void insert(Feedback f) throws SQLException {
        String sql = "INSERT INTO feedback (name,email,category,rating,comments) VALUES (?,?,?,?,?)";
        try (Connection c = getConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, f.getName());
            ps.setString(2, f.getEmail());
            ps.setString(3, f.getCategory());
            ps.setInt(4, f.getRating());
            ps.setString(5, f.getComments());
            ps.executeUpdate();
        }
    }
}
