/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author david
 */
public final class DatabaseConnection {
    
    private static final String SERVER = System.getenv().getOrDefault("DB_SERVER", "localhost");
    
    private static final String PORT = System.getenv().getOrDefault("DB_PORT", "1433");
    
    private static final String DATABASE = System.getenv().getOrDefault("DB_NAME", "PS_CRM");
    
    private static final String USER = System.getenv().getOrDefault("DB_USER", "sa");
    
    private static final String PASSWORD = System.getenv("DB_PASSWORD");
    
    private static final String URL = "jdbc:sqlserver://" + SERVER + ":" + PORT
                                      + "databaseName=" + DATABASE
                                      + ";encrypt=true"
                                      + ";trustServerCertificate=true";
    
    private DatabaseConnection() {
        
    }
    
    public static Connection getConnection() throws SQLException {
        if(PASSWORD == null || PASSWORD.isBlank()) {
            throw new IllegalStateException("La variable DB_PASSWORD no esta configurada.");
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
