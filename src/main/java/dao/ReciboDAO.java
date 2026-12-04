package dao;

import database.DatabaseConnection;
import model.Recibo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReciboDAO {

    public boolean crear(Connection connection, Recibo recibo) throws SQLException {
        String sql = "INSERT INTO Recibo (idPago, numeroRecibo) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, recibo.getIdPago());
            statement.setString(2, recibo.getNumeroRecibo());
            return statement.executeUpdate() == 1;
        }
    }

    public Recibo buscarPorPago(int idPago) throws SQLException {
        String sql = "SELECT * FROM Recibo WHERE idPago = ?";
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idPago);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Recibo recibo = new Recibo();
                    recibo.setIdRecibo(resultSet.getInt("idRecibo"));
                    recibo.setIdPago(resultSet.getInt("idPago"));
                    recibo.setNumeroRecibo(resultSet.getString("numeroRecibo"));
                    recibo.setFechaEmision(resultSet.getTimestamp("fechaEmision").toLocalDateTime());
                    return recibo;
                }
            }
        }
        return null;
    }
}
