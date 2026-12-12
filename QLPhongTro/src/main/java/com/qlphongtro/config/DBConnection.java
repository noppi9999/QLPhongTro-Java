package com.qlphongtro.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Mở kết nối tới MySQL/MariaDB (XAMPP). Thông tin đọc từ file db.properties.
 * @author TV1
 */
public class DBConnection {
    private static final Properties props = new Properties();

    static {
        try (InputStream in = DBConnection.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new IllegalStateException("Thiếu file db.properties, hãy copy từ db.properties.example");
            }
            props.load(in);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://" + props.getProperty("db.host", "localhost")
                + ":" + props.getProperty("db.port", "3306")
                + "/" + props.getProperty("db.name", "QLPhongTro")
                + "?useUnicode=true&characterEncoding=UTF-8&useSSL=false"
                + "&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh";
        return DriverManager.getConnection(url,
                props.getProperty("db.user", "root"),
                props.getProperty("db.password", ""));
    }
}
