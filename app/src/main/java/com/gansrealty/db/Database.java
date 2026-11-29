package com.gansrealty.db;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class Database {
    private static final Properties props = new Properties();

    static {
        try (InputStream in = Database.class.getResourceAsStream("/db.properties")) {
            props.load(in);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            props.getProperty("db.url"),
            props.getProperty("db.user"),
            props.getProperty("db.password"));
    }
}