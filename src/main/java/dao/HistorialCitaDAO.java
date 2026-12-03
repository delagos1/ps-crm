package dao;

import database.DatabaseConnection;
import model.HistorialCita;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class HistorialCitaDAO {

    public boolean crear(HistorialCita historial) {
        String sql = """
                INSERT INTO HistorialCita (
                    idCita,
                    estadoAnterior,
                    estadoNuevo,
                    fechaAnterior,
                    horaAnterior,
                    fechaNueva,
                    horaNueva,
                    motivo,
                    idUsuario
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, historial.getIdCita());

            if (historial.getEstadoAnterior() != null) {
                statement.setString(2, historial.getEstadoAnterior());
            } else {
                statement.setNull(2, Types.VARCHAR);
            }

            statement.setString(3, historial.getEstadoNuevo());

            if (historial.getFechaAnterior() != null) {
                statement.setDate(4, Date.valueOf(historial.getFechaAnterior()));
            } else {
                statement.setNull(4, Types.DATE);
            }

            if (historial.getHoraAnterior() != null) {
                statement.setTime(5, Time.valueOf(historial.getHoraAnterior()));
            } else {
                statement.setNull(5, Types.TIME);
            }

            if (historial.getFechaNueva() != null) {
                statement.setDate(6, Date.valueOf(historial.getFechaNueva()));
            } else {
                statement.setNull(6, Types.DATE);
            }

            if (historial.getHoraNueva() != null) {
                statement.setTime(7, Time.valueOf(historial.getHoraNueva()));
            } else {
                statement.setNull(7, Types.TIME);
            }

            if (historial.getMotivo() != null) {
                statement.setString(8, historial.getMotivo());
            } else {
                statement.setNull(8, Types.NVARCHAR);
            }

            statement.setInt(9, historial.getIdUsuario());

            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al crear historial de cita.");
            System.err.println(e.getMessage());

            return false;
        }
    }

    public List<HistorialCita> listarPorCita(int idCita) {
        List<HistorialCita> historial = new ArrayList<>();

        String sql = """
                SELECT *
                FROM HistorialCita
                WHERE idCita = ?
                ORDER BY fechaCambio
                """;

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idCita);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    historial.add(convertirHistorial(resultSet));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar historial de cita.");
            System.err.println(e.getMessage());
        }

        return historial;
    }

    private HistorialCita convertirHistorial(ResultSet resultSet) throws SQLException {
        HistorialCita historial = new HistorialCita();

        historial.setIdHistorial(resultSet.getInt("idHistorial"));
        historial.setIdCita(resultSet.getInt("idCita"));
        historial.setEstadoAnterior(resultSet.getString("estadoAnterior"));
        historial.setEstadoNuevo(resultSet.getString("estadoNuevo"));

        Date fechaAnterior = resultSet.getDate("fechaAnterior");

        if (fechaAnterior != null) {
            historial.setFechaAnterior(fechaAnterior.toLocalDate());
        }

        Time horaAnterior = resultSet.getTime("horaAnterior");

        if (horaAnterior != null) {
            historial.setHoraAnterior(horaAnterior.toLocalTime());
        }

        Date fechaNueva = resultSet.getDate("fechaNueva");

        if (fechaNueva != null) {
            historial.setFechaNueva(fechaNueva.toLocalDate());
        }

        Time horaNueva = resultSet.getTime("horaNueva");

        if (horaNueva != null) {
            historial.setHoraNueva(horaNueva.toLocalTime());
        }

        historial.setMotivo(resultSet.getString("motivo"));
        historial.setIdUsuario(resultSet.getInt("idUsuario"));

        if (resultSet.getTimestamp("fechaCambio") != null) {
            historial.setFechaCambio(
                    resultSet.getTimestamp("fechaCambio").toLocalDateTime()
            );
        }

        return historial;
    }
}
