/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.DatabaseConnection;
import model.BloqueoAgenda;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

/**
 *
 * @author david
 */
public class BloqueoAgendaDAO {

    public boolean crear(BloqueoAgenda bloqueo) {
        String sql = "INSERT INTO BloqueoAgenda (idProfesional, fechaInicio, fechaFin, horaInicio, horaFin, tipo, motivo) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, bloqueo.getIdProfesional());
            statement.setDate(2, Date.valueOf(bloqueo.getFechaInicio()));
            statement.setDate(3, Date.valueOf(bloqueo.getFechaFin()));

            if (bloqueo.getHoraInicio() != null) {
                statement.setTime(4, Time.valueOf(bloqueo.getHoraInicio()));
            } else {
                statement.setNull(4, Types.TIME);
            }

            if (bloqueo.getHoraFin() != null) {
                statement.setTime(5, Time.valueOf(bloqueo.getHoraFin()));
            } else {
                statement.setNull(5, Types.TIME);
            }

            statement.setString(6, bloqueo.getTipo());
            statement.setString(7, bloqueo.getMotivo());

            int filas = statement.executeUpdate();

            return filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al crear bloqueo de agenda.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    public BloqueoAgenda buscarPorId(int idBloqueo) {
        String sql = "SELECT * FROM BloqueAgenda WHERE idBloque = ?";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idBloqueo);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return convertirBloqueo(resultSet);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar bloqueo de agenda.");
            System.err.println(e.getMessage());
        }

        return null;
    }

    public List<BloqueoAgenda> listarPorProfesional(int idProfesional) {
        List<BloqueoAgenda> bloqueos = new ArrayList<>();

        String sql = "SELECT * FROM BloqueoAgenda WHERE idProfesional = ? ORDER BY fechaInicio, horarioInicio";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idProfesional);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    bloqueos.add(convertirBloqueo(resultSet));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar bloqueos del profesional.");
            System.err.println(e.getMessage());
        }

        return bloqueos;
    }

    public List<BloqueoAgenda> listarPorProfesionalYFecha(int idProfesional, LocalDate fecha) {
        List<BloqueoAgenda> bloqueos = new ArrayList<>();

        String sql = "SELECT * FROM BloqueAgenda WHERE idProfesional = ? AND ? BETWEEN fechaInicio AND fechaFin ORDER BY horarioInicio";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idProfesional);
            statement.setDate(2, Date.valueOf(fecha));

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    bloqueos.add(convertirBloqueo(resultSet));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar bloqueos por fecha.");
            System.err.println(e.getMessage());
        }

        return bloqueos;
    }

    public boolean actualizar(BloqueoAgenda bloqueo) {
        String sql = "UPDATE BloqueoAgenda SET fechaInicio = ?, fechaFin = ?, horaInicio = ?, horaFin = ?, tipo = ?, motivo = ? WHERE idBloqueo = ?";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDate(1, Date.valueOf(bloqueo.getFechaInicio()));
            statement.setDate(2, Date.valueOf(bloqueo.getFechaFin()));

            if (bloqueo.getHoraInicio() != null) {
                statement.setTime(3, Time.valueOf(bloqueo.getHoraInicio()));
            } else {
                statement.setNull(3, Types.TIME);
            }

            if (bloqueo.getHoraFin() != null) {
                statement.setTime(4, Time.valueOf(bloqueo.getHoraFin()));
            } else {
                statement.setNull(4, Types.TIME);
            }

            statement.setString(5, bloqueo.getTipo());
            statement.setString(6, bloqueo.getMotivo());
            statement.setInt(7, bloqueo.getIdBloqueo());

            int filas = statement.executeUpdate();

            return filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar bloqueo de agenda.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    public boolean eliminar(int idBloqueo) {
        String sql = "DELETE FROM BloqueoAgenda WHERE idBloqueo = ?";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idBloqueo);

            int filas = statement.executeUpdate();

            return filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar bloqueo de agenda.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    private BloqueoAgenda convertirBloqueo(ResultSet resultSet) throws SQLException {
        BloqueoAgenda bloqueo = new BloqueoAgenda();

        bloqueo.setIdBloqueo(resultSet.getInt("idBloqueo"));
        bloqueo.setIdProfesional(resultSet.getInt("idProfesional"));
        bloqueo.setFechaInicio(resultSet.getDate("fechaInicio").toLocalDate());
        bloqueo.setFechaFin(resultSet.getDate("fechaFin").toLocalDate());

        Time horaInicio = resultSet.getTime("horaInicio");
        Time horaFin = resultSet.getTime("horaFin");

        if (horaInicio != null) {
            bloqueo.setHoraInicio(horaInicio.toLocalTime());
        }

        if (horaFin != null) {
            bloqueo.setHoraFin(horaFin.toLocalTime());
        }

        bloqueo.setTipo(resultSet.getString("tipo"));
        bloqueo.setMotivo(resultSet.getString("motivo"));

        if (resultSet.getTimestamp("fechaCreacion") != null) {
            bloqueo.setFechaCreacion(
                    resultSet.getTimestamp("fechaCreacion").toLocalDateTime()
            );
        }

        return bloqueo;
    }
}
