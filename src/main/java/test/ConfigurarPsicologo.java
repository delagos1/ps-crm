package test;

import database.DatabaseConnection;
import util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JPanel;
import javax.swing.JLabel;
import java.awt.GridLayout;

public class ConfigurarPsicologo {

    public static void main(String[] args) {
        JTextField profesional = new JTextField("2");
        JTextField username = new JTextField("psicologo01");
        JPasswordField password = new JPasswordField(20);
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("ID profesional (organizacion 1)"));
        panel.add(profesional);
        panel.add(new JLabel("Nuevo usuario"));
        panel.add(username);
        panel.add(new JLabel("Contrasena (minimo 12 caracteres)"));
        panel.add(password);
        if (JOptionPane.showConfirmDialog(null, panel, "Crear acceso de psicologo de prueba", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        char[] clave = password.getPassword();
        try {
            int idProfesional = Integer.parseInt(profesional.getText().trim());
            String nombre = username.getText().trim();
            if (idProfesional <= 0 || nombre.isEmpty() || nombre.length() > 60 || clave.length < 12) {
                throw new IllegalArgumentException("Datos no validos.");
            }
            String hash = PasswordUtil.generarHash(clave);
            try (Connection connection = DatabaseConnection.getConnection()) {
                connection.setAutoCommit(false);
                try {
                    int idUsuario;
                    String sql = """
                            INSERT INTO Usuario (idOrganizacion, idRol, username, passwordHash)
                            SELECT 1, idRol, ?, ? FROM Rol WHERE nombre = 'PSICOLOGO'
                            """;
                    try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                        statement.setString(1, nombre);
                        statement.setString(2, hash);
                        if (statement.executeUpdate() != 1) {
                            throw new SQLException("No existe el rol PSICOLOGO.");
                        }
                        try (ResultSet keys = statement.getGeneratedKeys()) {
                            if (!keys.next()) {
                                throw new SQLException("No se obtuvo el ID del usuario.");
                            }
                            idUsuario = keys.getInt(1);
                        }
                    }
                    String vincular = """
                            UPDATE Profesional SET idUsuario = ?
                            WHERE idProfesional = ? AND idOrganizacion = 1
                            AND estado = 'ACTIVO' AND idUsuario IS NULL
                            """;
                    try (PreparedStatement statement = connection.prepareStatement(vincular)) {
                        statement.setInt(1, idUsuario);
                        statement.setInt(2, idProfesional);
                        if (statement.executeUpdate() != 1) {
                            throw new SQLException("Profesional inexistente, inactivo o ya vinculado a un usuario.");
                        }
                    }
                    connection.commit();
                } catch (SQLException | RuntimeException e) {
                    try {
                        connection.rollback();
                    } catch (SQLException rollbackError) {
                        e.addSuppressed(rollbackError);
                    }
                    throw e;
                }
            }
            JOptionPane.showMessageDialog(null, "Usuario creado y vinculado: " + nombre);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "No se pudo crear el usuario: " + e.getMessage());
        } finally {
            Arrays.fill(clave, '\0');
            password.setText("");
        }
    }
}
