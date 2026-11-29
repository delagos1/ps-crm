/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.github.delagos1.pscrm.ps.crm;

import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author david
 */
public class PSCRM {

    public static void main(String[] args) {
        System.out.println("=== Iniciando  PS CRM ===");
        
        Connection connection = DatabaseConnection.getConnection();
        
        if(connection != null) {
            System.out.println("La aplicacion se conecto correctamente.");
        }
        else {
            System.out.println("No fue posible establecer la conexion.");
        }
        
        DatabaseConnection.closeConnection();
    }
}
