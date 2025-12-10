package com.homedecor.database;

import com.homedecor.model.DecorationProject;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class ProjectDatabase {
    private static final String DB_URL = "jdbc:sqlite:projects.db";
    
    static {
        try {
            Class.forName("org.sqlite.JDBC");
            initializeDatabase();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static void initializeDatabase() throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            
            String sql = "CREATE TABLE IF NOT EXISTS projects (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "project_id TEXT UNIQUE," +
                        "client_name TEXT," +
                        "project_type TEXT," +
                        "cost REAL," +
                        "discount REAL," +
                        "final_cost REAL," +
                        "status TEXT DEFAULT 'PENDING'," +
                        "created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        "completion_date TIMESTAMP," +
                        "image_path TEXT)";
            stmt.execute(sql);
        }
    }
    
    public static void saveProjectToDB(DecorationProject project, double finalCost, 
                                      double discount, String imagePath) throws SQLException {
        String sql = "INSERT OR REPLACE INTO projects(project_id, client_name, project_type, " +
                    "cost, discount, final_cost, image_path) VALUES(?,?,?,?,?,?,?)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, project.getProjectId());
            pstmt.setString(2, project.getClientName());
            pstmt.setString(3, project.getClass().getSimpleName());
            pstmt.setDouble(4, project.calculateCost());
            pstmt.setDouble(5, discount);
            pstmt.setDouble(6, finalCost);
            pstmt.setString(7, imagePath);
            pstmt.executeUpdate();
        }
    }
    
    public static List<String[]> getAllProjects() throws SQLException {
        List<String[]> projects = new ArrayList<>();
        String sql = "SELECT * FROM projects ORDER BY created_date DESC";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String[] project = new String[10];
                project[0] = rs.getString("project_id");
                project[1] = rs.getString("client_name");
                project[2] = rs.getString("project_type");
                project[3] = String.format("%.2f", rs.getDouble("cost"));
                project[4] = String.format("%.2f", rs.getDouble("discount"));
                project[5] = String.format("%.2f", rs.getDouble("final_cost"));
                project[6] = rs.getString("status");
                project[7] = rs.getString("created_date");
                project[8] = rs.getString("completion_date");
                project[9] = rs.getString("image_path");
                projects.add(project);
            }
        }
        return projects;
    }

    // --- NEW METHOD FOR CHART ---
    public static Map<String, Double> getAverageCostsByType() throws SQLException {
        Map<String, Double> stats = new HashMap<>();
        String sql = "SELECT project_type, AVG(final_cost) as avg_cost FROM projects GROUP BY project_type";
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                stats.put(rs.getString("project_type"), rs.getDouble("avg_cost"));
            }
        }
        return stats;
    }
}