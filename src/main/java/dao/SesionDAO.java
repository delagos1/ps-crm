package dao;

import database.DatabaseConnection;
import model.Sesion;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class SesionDAO {

    public boolean crear(Connection connection, Sesion sesion) throws SQLException {
        String sql = """
                INSERT INTO Sesion (
                    idCita,
                    numeroSesion,
                    observaciones,
                    recomendaciones,
                    fechaProximaSugerida
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, sesion.getIdCita());
            statement.setInt(2, sesion.getNumeroSesion());
            statement.setString(3, sesion.getObservaciones());
            statement.setString(4, sesion.getRecomendaciones());

            if (sesion.getFechaProximaSugerida() != null) {
                statement.setDate(5, Date.valueOf(sesion.getFechaProximaSugerida()));
            } else {
                statement.setNull(5, Types.DATE);
            }

            return statement.executeUpdate() > 0;
        }
    }

    public Sesion buscarPorCita(int idCita) throws SQLException {
        String sql = """
                SELECT *
                FROM Sesion
                WHERE idCita = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idCita);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return convertirSesion(resultSet);
                }
            }
        }

        return null;
    }

    public List<Sesion> listarPorPaciente(int idPaciente) throws SQLException {
        List<Sesion> sesiones = new ArrayList<>();

        String sql = """
                SELECT s.*
                FROM Sesion s
                INNER JOIN Cita c ON s.idCita = c.idCita
                WHERE c.idPaciente = ?
                ORDER BY c.fecha DESC, c.horaInicio DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idPaciente);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    sesiones.add(convertirSesion(resultSet));
                }
            }
        }

        return sesiones;
    }

    public int contarSesionesPacienteServicio(Connection connection, int idPaciente, int idServicio) throws SQLException {
        String sql = """
                SELECT COUNT(*) AS cantidad
                FROM Sesion s
                INNER JOIN Cita c ON s.idCita = c.idCita
                WHERE c.idPaciente = ?
                AND c.idServicio = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idPaciente);
            statement.setInt(2, idServicio);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("cantidad");
                }
            }
        }

        throw new SQLException("No se pudo determinar el numero de sesiones.");
    }

    private Sesion convertirSesion(ResultSet resultSet) throws SQLException {
        Sesion sesion = new Sesion();

        sesion.setIdSesion(resultSet.getInt("idSesion"));
        sesion.setIdCita(resultSet.getInt("idCita"));
        sesion.setNumeroSesion(resultSet.getInt("numeroSesion"));
        sesion.setObservaciones(resultSet.getString("observaciones"));
        sesion.setRecomendaciones(resultSet.getString("recomendaciones"));

        Date fechaProximaSugerida = resultSet.getDate("fechaProximaSugerida");

        if (fechaProximaSugerida != null) {
            sesion.setFechaProximaSugerida(fechaProximaSugerida.toLocalDate());
        }

        sesion.setFechaRegistro(resultSet.getTimestamp("fechaRegistro").toLocalDateTime());

        return sesion;
    }
}
