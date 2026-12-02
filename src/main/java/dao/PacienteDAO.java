/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.DatabaseConnection;
import model.Paciente;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author david
 */
public class PacienteDAO {
    
    public boolean crear(Paciente paciente) {
        String sql = "INSERT INTO Paciente(idOrganizacion, nombres, apellidos, fechaNacimiento, telefono, email, direccion, contactoEmergencia, telefonoEmergencia)"
                + "   VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            
            statement.setInt(1, paciente.getIdOrganizacion());
            
            statement.setString(2, paciente.getNombres());
            
            statement.setString(3, paciente.getApellidos());
            
            if(paciente.getFechaNacimiento() != null) {
                statement.setDate(4, Date.valueOf(paciente.getFechaNacimiento()));
            }
            else {
                statement.setNull(4, java.sql.Types.DATE);
            }
            
            statement.setString(5, paciente.getTelefono());
            
            statement.setString(6, paciente.getEmail());
            
            statement.setString(7, paciente.getDireccion());
            
            statement.setString(8, paciente.getContactoEmergencia());
            
            statement.setString(9, paciente.getTelefonoEmergencia());
            
            int filas = statement.executeUpdate();
            statement.close();
            
            return filas > 0;
        }
        catch(SQLException e) {
            System.err.println("Error al crear paciente. \n" + e.getMessage());
            
            return false;
        }
    }
    
    public Paciente buscarPorId(int idPaciente) {
        String sql = "SELECT * FROM Paciente WHERE idPaciente = ?";
        
        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            
            statement.setInt(1, idPaciente);
            
            ResultSet resultSet = statement.executeQuery();
            
            if(resultSet.next()) {
                Paciente paciente = convertirPaciente(resultSet);
                
                resultSet.close();
                statement.close();
                
                return paciente;
            }
            resultSet.close();
            statement.close();
        }
        catch(SQLException e) {
            System.err.println("Error al buscar paciente. \n" + e.getMessage());
        }
        
        return null;
    }
    
    public List<Paciente> listar() {
        List<Paciente> pacientes = new ArrayList<>();
        
        String sql = "SELECT * FROM Paciente ORDER BY apellidos, nombres";
        
        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();
            
            while(resultSet.next()) {
                pacientes.add(convertirPaciente(resultSet));
            }
            resultSet.close();
            statement.close();
        }
        catch(SQLException e) {
            System.err.println("Error al listar pacientes. \n" + e.getMessage());
        }
        return pacientes;
    }
    
    public boolean actualizar(Paciente paciente) {
        String sql = "UPDATE Paciente SET nombres = ?, apellidos = ?, fechaNacimiento = ?, telefono = ?, email = ?, direccion = ?, contactoEmergencia = ?, telefonoEmergencia = ? WHERE idPaciente = ?";
        
        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            
            statement.setString(1, paciente.getNombres());
            statement.setString(2, paciente.getApellidos());
            
            if(paciente.getFechaNacimiento() != null) {
                statement.setDate(3, Date.valueOf(paciente.getFechaNacimiento()));
            }
            else {
                statement.setNull(3, java.sql.Types.DATE);
            }
            
            statement.setString(4, paciente.getTelefono());
            statement.setString(5, paciente.getEmail());
            statement.setString(6, paciente.getDireccion());
            statement.setString(7, paciente.getContactoEmergencia());
            statement.setString(8, paciente.getTelefonoEmergencia());
            statement.setInt(9, paciente.getIdPaciente());
            
            int filas = statement.executeUpdate();
            statement.close();
            
            return filas > 0;
        }
        catch(SQLException e) {
            System.err.println("Error al actualizar paciente. \n" + e.getMessage());        
        }
        
        return false;
    }
    
    public boolean desactivar(int idPaciente) {
        String sql = "UPDATE Paciente SET estado = 'INACTIVO' WHERE idPaciente = ?";
        
        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            
            statement.setInt(1, idPaciente);
            
            int filas = statement.executeUpdate();
            statement.close();
            
            return filas > 0;
        }
        catch(SQLException e) {
            System.err.println("Error al desactivar paciente. \n" + e.getMessage());
        }
        
        return false;
    }
    
    private Paciente convertirPaciente(ResultSet resultSet) throws SQLException {
        Paciente paciente = new Paciente();
        
        paciente.setIdPaciente(resultSet.getInt("idPaciente"));
        paciente.setIdOrganizacion(resultSet.getInt("idOrganizacion"));
        paciente.setNombres(resultSet.getString("nombres"));
        paciente.setApellidos(resultSet.getString("apellidos"));
        
        Date fechaNacimiento = resultSet.getDate("fechaNacimiento");
        if(fechaNacimiento != null) {
            paciente.setFechaNacimiento(fechaNacimiento.toLocalDate());
        }
        
        paciente.setTelefono(resultSet.getString("telefono"));
        paciente.setEmail(resultSet.getString("email"));
        paciente.setDireccion(resultSet.getString("direccion"));
        paciente.setContactoEmergencia(resultSet.getString("contactoEmergencia"));
        paciente.setTelefonoEmergencia(resultSet.getString("telefonoEmergencia"));
        paciente.setEstado(resultSet.getString("estado"));
        
        if(resultSet.getTimestamp("fechaRegistro") != null) {
            paciente.setFechaRegistro(resultSet.getTimestamp("fechaRegistro").toLocalDateTime());
        }
        
        return paciente;
    }
}
