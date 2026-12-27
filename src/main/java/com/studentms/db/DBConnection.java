package com.studentms.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Opens a JDBC connection using the details in config/db.properties. */
public final class DBConnection {

    private static final String CONFIG_PATH = "config/db.properties";

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(CONFIG_PATH)) {
            props.load(in);
        } catch (IOException e) {
            throw new SQLException("Cannot read " + CONFIG_PATH + ". Copy "
                    + "config/db.properties.example to config/db.properties "
                    + "and fill in your MySQL details.", e);
        }
        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password"));
    }
}
