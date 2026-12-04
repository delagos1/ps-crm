package dao;

import database.DatabaseConnection;
import model.Usuario;
import util.PasswordUtil;
import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class UsuarioDAO {

    public Usuario autenticar(int idOrganizacion, String username, char[] password) throws SQLException, GeneralSecurityException {
        String sql = """
                SELECT u.*, r.nombre AS nombreRol
                FROM Usuario u
                INNER JOIN Rol r ON r.idRol = u.idRol
                INNER JOIN Organizacion o ON o.idOrganizacion = u.idOrganizacion
                WHERE u.idOrganizacion = ? AND u.username = ?
                AND u.estado = 'ACTIVO' AND o.estado = 'ACTIVO'
                """;
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idOrganizacion);
            statement.setString(2, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next() && PasswordUtil.verificar(password, resultSet.getString("passwordHash"))) {
                    Usuario usuario = new Usuario();
                    usuario.setIdUsuario(resultSet.getInt("idUsuario"));
                    usuario.setIdOrganizacion(resultSet.getInt("idOrganizacion"));
                    usuario.setIdRol(resultSet.getInt("idRol"));
                    usuario.setUsername(resultSet.getString("username"));
                    usuario.setEstado(resultSet.getString("estado"));
                    usuario.setNombreRol(resultSet.getString("nombreRol"));
                    usuario.setFechaCreacion(resultSet.getTimestamp("fechaCreacion").toLocalDateTime());
                    Timestamp ultimoAcceso = resultSet.getTimestamp("ultimoAcceso");
                    if (ultimoAcceso != null) {
                        usuario.setUltimoAcceso(ultimoAcceso.toLocalDateTime());
                    }
                    return usuario;
                }
            }
        }
        return null;
    }

    public boolean registrarAcceso(int idUsuario) throws SQLException {
        String sql = "UPDATE Usuario SET ultimoAcceso = SYSDATETIME() WHERE idUsuario = ? AND estado = 'ACTIVO'";
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idUsuario);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean actualizarPassword(int idOrganizacion, String username, String hash) throws SQLException {
        String sql = "UPDATE Usuario SET passwordHash = ? WHERE idOrganizacion = ? AND username = ?";
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, hash);
            statement.setInt(2, idOrganizacion);
            statement.setString(3, username);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean crear(int idOrganizacion, int idRol, String username, String hash) throws SQLException {
        String sql = "INSERT INTO Usuario (idOrganizacion, idRol, username, passwordHash) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idOrganizacion);
            statement.setInt(2, idRol);
            statement.setString(3, username);
            statement.setString(4, hash);
            return statement.executeUpdate() == 1;
        }
    }
}
