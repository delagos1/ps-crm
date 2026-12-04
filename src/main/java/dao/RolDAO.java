package dao;

import database.DatabaseConnection;
import model.Rol;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RolDAO {

    public List<Rol> listar() throws SQLException {
        List<Rol> roles = new ArrayList<>();
        String sql = "SELECT idRol, nombre, descripcion FROM Rol ORDER BY nombre";
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Rol rol = new Rol();
                rol.setIdRol(resultSet.getInt("idRol"));
                rol.setNombre(resultSet.getString("nombre"));
                rol.setDescripcion(resultSet.getString("descripcion"));
                roles.add(rol);
            }
        }
        return roles;
    }
}
