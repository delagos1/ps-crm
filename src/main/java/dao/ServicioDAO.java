/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.DatabaseConnection;
import model.Servicio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author david
 */
public class ServicioDAO {

    public boolean crear(Servicio servicio) {
        String sql = "INSERT INTO Servicio (idOrganizacion, nombre, descripcion, duracionMinutos, precio) VALUES (?, ?, ?, ?, ?)";

        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, servicio.getIdOrganizacion());
            statement.setString(2, servicio.getNombre());
            statement.setString(3, servicio.getDescripcion());
            statement.setInt(4, servicio.getDuracionMinutos());
            statement.setBigDecimal(5, servicio.getPrecio());

            int filas = statement.executeUpdate();

            statement.close();

            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error al crear servicio.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    public Servicio buscarPorId(int idServicio) {
        String sql = "SELECT * FROM Servicio WHERE idServicio = ?";

        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, idServicio);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                Servicio servicio = convertirServicio(resultSet);

                resultSet.close();
                statement.close();

                return servicio;
            }

            resultSet.close();
            statement.close();

        } catch (SQLException e) {
            System.err.println("Error al buscar servicio.");
            System.err.println(e.getMessage());
        }

        return null;
    }

    public List<Servicio> listar() {
        List<Servicio> servicios = new ArrayList<>();

        String sql = "SELECT * FROM Servicio ORDER BY nombre";

        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                servicios.add(convertirServicio(resultSet));
            }

            resultSet.close();
            statement.close();

        } catch (SQLException e) {
            System.err.println("Error al listar servicios.");
            System.err.println(e.getMessage());
        }

        return servicios;
    }

    public List<Servicio> listarActivos() {
        List<Servicio> servicios = new ArrayList<>();

        String sql = "SELECT * FROM Servicio WHERE estado = 'ACTIVO' ORDER BY nombre";

        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                servicios.add(convertirServicio(resultSet));
            }

            resultSet.close();
            statement.close();

        } catch (SQLException e) {
            System.err.println("Error al listar servicios activos.");
            System.err.println(e.getMessage());
        }

        return servicios;
    }

    public boolean actualizar(Servicio servicio) {
        String sql = "UPDATE Servicio SET nombre = ?, descripcion = ?, duracionMinutos = ?, precio = ? WHERE idServicio = ?";

        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setString(1, servicio.getNombre());
            statement.setString(2, servicio.getDescripcion());
            statement.setInt(3, servicio.getDuracionMinutos());
            statement.setBigDecimal(4, servicio.getPrecio());
            statement.setInt(5, servicio.getIdServicio());

            int filas = statement.executeUpdate();

            statement.close();

            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error al actualizar servicio.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    public boolean desactivar(int idServicio) {
        String sql = "UPDATE Servicio SET estado = 'INACTIVO' WHERE idServicio = ?";

        try {
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, idServicio);

            int filas = statement.executeUpdate();

            statement.close();

            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error al desactivar servicio.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    private Servicio convertirServicio(ResultSet resultSet) throws SQLException {
        Servicio servicio = new Servicio();

        servicio.setIdServicio(resultSet.getInt("idServicio"));
        servicio.setIdOrganizacion(resultSet.getInt("idOrganizacion"));
        servicio.setNombre(resultSet.getString("nombre"));
        servicio.setDescripcion(resultSet.getString("descripcion"));
        servicio.setDuracionMinutos(resultSet.getInt("duracionMinutos"));
        servicio.setPrecio(resultSet.getBigDecimal("precio"));
        servicio.setEstado(resultSet.getString("estado"));

        if (resultSet.getTimestamp("fechaCreacion") != null) {
            servicio.setFechaCreacion(
                    resultSet.getTimestamp("fechaCreacion").toLocalDateTime()
            );
        }

        return servicio;
    }
}
