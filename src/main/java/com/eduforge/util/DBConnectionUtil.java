package com.eduforge.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class DBConnectionUtil {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/eduforge?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&useUnicode=true&connectTimeout=10000&socketTimeout=30000&autoReconnect=true";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "root123";

    private static HikariDataSource dataSource;

    private static String getEnv(String key) {
        String val = System.getenv(key);
        return (val != null && !val.trim().isEmpty()) ? val.trim() : null;
    }

    public static String getURL() {
        String url = getEnv("DB_URL");
        if (url == null) url = getEnv("MYSQL_URL");
        if (url == null) url = getEnv("DATABASE_URL");

        if (url != null) {
            if (url.startsWith("mysql://")) {
                url = "jdbc:" + url;
            }
            if (!url.contains("connectTimeout=")) {
                url += (url.contains("?") ? "&" : "?") + "useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&useUnicode=true&connectTimeout=10000&socketTimeout=30000&autoReconnect=true";
            }
            return url;
        }

        String host = getEnv("MYSQLHOST");
        String port = getEnv("MYSQLPORT");
        if (port == null) port = "3306";
        String db = getEnv("MYSQLDATABASE");
        if (db == null) db = getEnv("MYSQL_DATABASE");

        if (host != null) {
            return "jdbc:mysql://" + host + ":" + port + "/" + (db != null ? db : "railway") + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&useUnicode=true&connectTimeout=10000&socketTimeout=30000&autoReconnect=true";
        }

        return DEFAULT_URL;
    }

    public static String getUser() {
        String user = getEnv("DB_USER");
        if (user == null) user = getEnv("MYSQLUSER");
        return (user != null) ? user : DEFAULT_USER;
    }

    public static String getPassword() {
        String pass = getEnv("DB_PASSWORD");
        if (pass == null) pass = getEnv("MYSQLPASSWORD");
        if (pass == null) pass = getEnv("MYSQL_ROOT_PASSWORD");
        return (pass != null) ? pass : DEFAULT_PASSWORD;
    }

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(getURL());
            config.setUsername(getUser());
            config.setPassword(getPassword());
            config.setDriverClassName("com.mysql.cj.jdbc.Driver");
            
            // Production resilient HikariCP configuration
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(0); // On-demand allocation for cloud proxy connections
            config.setIdleTimeout(30000);
            config.setConnectionTimeout(30000); // 30s timeout
            config.setMaxLifetime(600000);
            config.setKeepaliveTime(30000);
            config.setValidationTimeout(3000);
            config.setInitializationFailTimeout(0); // Asynchronous initialization

            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            config.addDataSourceProperty("useServerPrepStmts", "true");
            config.addDataSourceProperty("connectTimeout", "10000");
            config.addDataSourceProperty("socketTimeout", "30000");

            dataSource = new HikariDataSource(config);
        } catch (Exception e) {
            System.err.println("HikariCP pool initialization error: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource != null && !dataSource.isClosed()) {
            return dataSource.getConnection();
        }
        return java.sql.DriverManager.getConnection(getURL(), getUser(), getPassword());
    }

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
