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
        System.out.println("=== Iniciando PS CRM ===");
        
        String sql = "SELECT idOrganizacion, nombre, tipo FROM Organizacion";
        
        try {
            Connection connection = DatabaseConnection.getConnection();
            
            PreparedStatement statement = connection.prepareStatement(sql);
            
            ResultSet resultSet = statement.executeQuery();
            
            System.out.println("=== Conexion con SQL Server exitosa ===");
            
            while(resultSet.next()) {
                int id = resultSet.getInt("idOrganizacion");
                String nombre = resultSet.getString("nombre");
                String tipo = resultSet.getString("tipo");
                
                System.out.println(id + " | " + nombre + " | " + tipo);
            }
        }
        catch(SQLException e) {
            System.err.println(e.getMessage());
            e.printStackTrace();
        }
        catch(IllegalStateException e) {
            System.err.println(e.getMessage());
        }
    }
}
