package com.management;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DBConnectionManager {

    private static final String PROPERTY_FILE = "database.properties";

    public static Connection getConnection() throws Exception {
        Properties properties = new Properties();

        try (FileInputStream fileInputStream = new FileInputStream(PROPERTY_FILE)) {
            properties.load(fileInputStream);
        } catch (IOException e) {
            throw new IOException("database.properties file not found in project root folder.");
        }

        String driver = properties.getProperty("driver");
        String url = properties.getProperty("url");
        String username = properties.getProperty("username");
        String password = properties.getProperty("password");

        Class.forName(driver);

        return DriverManager.getConnection(url, username, password);
    }
}



