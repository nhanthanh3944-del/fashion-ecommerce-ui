package com.example.shop.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;
import java.io.InputStream;

public class DB {
    private static String URL;
    private static String USER;
    private static String PASS;
    private static String DRIVER;

    static {
        try (InputStream in = DB.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) throw new RuntimeException("Không tìm thấy file db.properties trong resources");
            Properties p = new Properties();
            p.load(in);
            URL    = p.getProperty("db.url");
            USER   = p.getProperty("db.user");
            PASS   = p.getProperty("db.pass");
            DRIVER = p.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            Class.forName(DRIVER);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khởi tạo DB: " + e.getMessage(), e);
        }
    }

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
