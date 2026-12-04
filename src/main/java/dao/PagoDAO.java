package dao;

import database.DatabaseConnection;
import model.Pago;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class PagoDAO {

    public int crear(Connection connection, Pago pago) throws SQLException {
        String sql = """
                INSERT INTO Pago (idCita, monto, metodo, estado, idUsuarioRegistro)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, pago.getIdCita());
            statement.setBigDecimal(2, pago.getMonto());
            statement.setString(3, pago.getMetodo());
            statement.setString(4, pago.getEstado());
            statement.setInt(5, pago.getIdUsuarioRegistro());
            if (statement.executeUpdate() != 1) {
                throw new SQLException("No se pudo registrar el pago.");
            }
            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }
        throw new SQLException("No se obtuvo el ID del pago.");
    }

    public Pago buscarPorCita(int idCita) throws SQLException {
        String sql = "SELECT * FROM Pago WHERE idCita = ?";
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idCita);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Pago pago = new Pago();
                    pago.setIdPago(resultSet.getInt("idPago"));
                    pago.setIdCita(resultSet.getInt("idCita"));
                    pago.setMonto(resultSet.getBigDecimal("monto"));
                    pago.setMetodo(resultSet.getString("metodo"));
                    pago.setEstado(resultSet.getString("estado"));
                    pago.setIdUsuarioRegistro(resultSet.getInt("idUsuarioRegistro"));
                    pago.setFechaPago(resultSet.getTimestamp("fechaPago").toLocalDateTime());
                    return pago;
                }
            }
        }
        return null;
    }

    public BigDecimal obtenerMonto(Connection connection, int idCita, int idUsuario) throws SQLException {
        String sql = """
                SELECT c.precioPactado
                FROM Cita c WITH (UPDLOCK, HOLDLOCK)
                INNER JOIN Usuario u ON u.idOrganizacion = c.idOrganizacion
                INNER JOIN Rol r ON r.idRol = u.idRol
                WHERE c.idCita = ? AND u.idUsuario = ?
                AND u.estado = 'ACTIVO' AND r.nombre = 'RECEPCIONISTA'
                AND c.estado = 'FINALIZADA'
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idCita);
            statement.setInt(2, idUsuario);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBigDecimal("precioPactado");
                }
            }
        }
        return null;
    }

    public boolean existePago(Connection connection, int idCita) throws SQLException {
        String sql = "SELECT idPago FROM Pago WITH (UPDLOCK, HOLDLOCK) WHERE idCita = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idCita);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }
}
