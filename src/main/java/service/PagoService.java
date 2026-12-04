package service;

import dao.PagoDAO;
import dao.ReciboDAO;
import database.DatabaseConnection;
import model.Pago;
import model.Recibo;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;

public class PagoService {

    private final PagoDAO pagoDAO = new PagoDAO();
    private final ReciboDAO reciboDAO = new ReciboDAO();

    public boolean registrarPago(int idCita, int idUsuario) {
        if (idCita <= 0 || idUsuario <= 0) {
            return false;
        }
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                BigDecimal monto = pagoDAO.obtenerMonto(connection, idCita, idUsuario);
                if (monto == null || pagoDAO.existePago(connection, idCita)) {
                    connection.rollback();
                    return false;
                }
                Pago pago = new Pago(idCita, monto, idUsuario);
                int idPago = pagoDAO.crear(connection, pago);
                Recibo recibo = new Recibo(idPago, String.format(Locale.ROOT, "REC-%06d", idPago));
                if (!reciboDAO.crear(connection, recibo)) {
                    connection.rollback();
                    return false;
                }
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                System.err.println("Error al registrar pago y recibo: " + e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.err.println("Error de conexion al registrar pago: " + e.getMessage());
            return false;
        }
    }

    public Pago consultarPago(int idCita) throws SQLException {
        return pagoDAO.buscarPorCita(idCita);
    }

    public Recibo consultarRecibo(int idPago) throws SQLException {
        return reciboDAO.buscarPorPago(idPago);
    }

}
