package test;

import controller.LoginController;
import view.LoginView;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class PruebaLoginSwing {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginView vista = new LoginView();
            new LoginController(vista, 1, usuario -> {
                JOptionPane.showMessageDialog(vista, "Acceso correcto: " + usuario.getNombreRol());
            });
            vista.setVisible(true);
        });
    }
}
