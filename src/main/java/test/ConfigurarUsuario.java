package test;

import dao.UsuarioDAO;
import util.PasswordUtil;
import java.util.Arrays;
import javax.swing.JPasswordField;
import javax.swing.JOptionPane;

public class ConfigurarUsuario {

    public static void main(String[] args) throws Exception {
        String username = JOptionPane.showInputDialog("Usuario existente de la organizacion 1:");
        if (username == null || username.isBlank()) {
            return;
        }
        JPasswordField campo = new JPasswordField();
        if (JOptionPane.showConfirmDialog(null, campo, "Nueva contrasena", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        char[] password = campo.getPassword();
        try {
            if (password.length < 12) {
                System.out.println("Utilice al menos 12 caracteres.");
                return;
            }
            boolean actualizado = new UsuarioDAO().actualizarPassword(1, username.trim(), PasswordUtil.generarHash(password));
            System.out.println("Contrasena actualizada: " + actualizado);
        } finally {
            Arrays.fill(password, '\0');
            campo.setText("");
        }
    }
}
