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
    
    private static final String URL = "jdbc:sqlserver://localhost:1433;"
                                      + "databaseName=PS_CRM;"
                                      + "encrypt=true;"
                                      + "trustServerCertificate=true;";
    
    private static final String USER = "sa";
    private static final String PASSWORD = "UTH123asd!";
    private static Connection connection = null;
    
    private DatabaseConnection() {}
    
    public static Connection getConnection() {
        try {
            if(connection == null || connection.isClosed()) {
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("-> Conexion establecida con SQL Server.");
            }
        }
        catch(ClassNotFoundException e) {
            System.err.println("Error: no se encontro el driver JDBC de SQL Server.\n" + e.getMessage());
        }
        catch(SQLException e) {
            System.err.println("Error al conectar a la base de datos. \n" + e.getMessage());
        }
        
        return connection;
    }
    
    public static void closeConnection() {
        try {
            if(connection != null && connection.isClosed()) {
                connection.close();
                System.out.println("-> Conexion con SQL Server cerrada.");
            }
        }
        catch(SQLException e) {
            System.err.println("Error al cerrar la conexion. \n" + e.getMessage());
        }
    }
}
