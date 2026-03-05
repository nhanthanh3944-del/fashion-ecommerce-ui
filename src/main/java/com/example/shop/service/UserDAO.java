package com.example.shop.service;

import com.example.shop.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

public class UserDAO {

    public boolean emailExists(String email) {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            throw new RuntimeException("Lỗi kiểm tra email tồn tại: " + e.getMessage(), e);
        }
    }

    public User findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }

        } catch (Exception e) {
            throw new RuntimeException("Lỗi tìm user theo email: " + e.getMessage(), e);
        }
    }

    public User create(String name, String email, String rawPassword) {
        String hash = BCrypt.hashpw(rawPassword, BCrypt.gensalt(10));
        String sql = "INSERT INTO users(name, email, password_hash) VALUES (?, ?, ?)";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, hash);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    User u = new User();
                    u.setId(rs.getLong(1));
                    u.setName(name);
                    u.setEmail(email);
                    u.setPasswordHash(hash);
                    return u;
                }
            }
            return null;

        } catch (Exception e) {
            throw new RuntimeException("Lỗi tạo user: " + e.getMessage(), e);
        }
    }

    public User validateLogin(String email, String rawPassword) {
        User u = findByEmail(email);
        if (u == null) return null;
        return BCrypt.checkpw(rawPassword, u.getPasswordHash()) ? u : null;
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        return u;
    }
}
