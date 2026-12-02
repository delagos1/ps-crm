/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.DatabaseConnection;
import model.Profesional;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author david
 */
public class ProfesionalDAO {

    public boolean crear(Profesional profesional) {
        String sql = "INSERT INTO Profesional (idOrganizacion, idUsuario, nombres, apellidos, numeroColegiacion, especialidad, telefono, email) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, profesional.getIdOrganizacion());

            if (profesional.getIdUsuario() != null) {
                statement.setInt(2, profesional.getIdUsuario());
            } else {
                statement.setNull(2, Types.INTEGER);
            }

            statement.setString(3, profesional.getNombres());
            statement.setString(4, profesional.getApellidos());
            statement.setString(5, profesional.getNumeroColegiacion());
            statement.setString(6, profesional.getEspecialidad());
            statement.setString(7, profesional.getTelefono());
            statement.setString(8, profesional.getCorreo());

            int filas = statement.executeUpdate();

            statement.close();

            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error al crear profesional.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    public Profesional buscarPorId(int idProfesional) {
        String sql = "SELECT * FROM Profesional WHERE idProfesional = ?";

        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, idProfesional);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                Profesional profesional = convertirProfesional(resultSet);

                resultSet.close();
                statement.close();

                return profesional;
            }

            resultSet.close();
            statement.close();

        } catch (SQLException e) {
            System.err.println("Error al buscar profesional.");
            System.err.println(e.getMessage());
        }

        return null;
    }

    public List<Profesional> listar() {
        List<Profesional> profesionales = new ArrayList<>();

        String sql = "SELECT * FROM Profesional ORDER BY apellidos, nombres";

        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                profesionales.add(convertirProfesional(resultSet));
            }

            resultSet.close();
            statement.close();

        } catch (SQLException e) {
            System.err.println("Error al listar profesionales.");
            System.err.println(e.getMessage());
        }

        return profesionales;
    }

    public List<Profesional> listarActivos() {
        List<Profesional> profesionales = new ArrayList<>();

        String sql = "SELECT * FROM Profesional WHERE estado = 'Activo' ORDER BY apellidos, nombres";

        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                profesionales.add(convertirProfesional(resultSet));
            }

            resultSet.close();
            statement.close();

        } catch (SQLException e) {
            System.err.println("Error al listar profesionales activos.");
            System.err.println(e.getMessage());
        }

        return profesionales;
    }

    public boolean actualizar(Profesional profesional) {
        String sql = "UPDATE Profesional SET idUsuario = ?, nombres = ?, apellidos = ?, numeroColegiacion = ?, especialidad = ?, telefono = ?, email = ? WHERE idProfesional = ?";

        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            if (profesional.getIdUsuario() != null) {
                statement.setInt(1, profesional.getIdUsuario());
            } else {
                statement.setNull(1, Types.INTEGER);
            }

            statement.setString(2, profesional.getNombres());
            statement.setString(3, profesional.getApellidos());
            statement.setString(4, profesional.getNumeroColegiacion());
            statement.setString(5, profesional.getEspecialidad());
            statement.setString(6, profesional.getTelefono());
            statement.setString(7, profesional.getCorreo());
            statement.setInt(8, profesional.getIdProfesional());

            int filas = statement.executeUpdate();

            statement.close();

            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error al actualizar profesional.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    public boolean desactivar(int idProfesional) {
        String sql = "UPDATE Profesional SET estado = 'INACTIVO' WHERE idProfesional = ?";

        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, idProfesional);

            int filas = statement.executeUpdate();

            statement.close();

            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error al desactivar profesional.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    private Profesional convertirProfesional(ResultSet resultSet) throws SQLException {
        Profesional profesional = new Profesional();

        profesional.setIdProfesional(resultSet.getInt("idProfesional"));
        profesional.setIdOrganizacion(resultSet.getInt("idOrganizacion"));

        int idUsuario = resultSet.getInt("idUsuario");

        if (resultSet.wasNull()) {
            profesional.setIdUsuario(null);
        } else {
            profesional.setIdUsuario(idUsuario);
        }

        profesional.setNombres(resultSet.getString("nombres"));
        profesional.setApellidos(resultSet.getString("apellidos"));
        profesional.setNumeroColegiacion(resultSet.getString("numeroColegiacion"));
        profesional.setEspecialidad(resultSet.getString("especialidad"));
        profesional.setTelefono(resultSet.getString("telefono"));
        profesional.setCorreo(resultSet.getString("correo"));
        profesional.setEstado(resultSet.getString("estado"));

        if (resultSet.getTimestamp("fechaCreacion") != null) {
            profesional.setFechaCreacion(
                    resultSet.getTimestamp("fechaCreacion").toLocalDateTime()
            );
        }

        return profesional;
    }
}
