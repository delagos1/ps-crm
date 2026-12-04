package com.github.delagos1.pscrm.ps.crm;

import controller.LoginController;
import controller.MenuController;
import view.LoginView;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class PSCRM {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
            abrirLogin();
        });
    }

    public static void abrirLogin() {
        LoginView vista = new LoginView();
        new LoginController(vista, 1, usuario -> new MenuController(usuario, PSCRM::abrirLogin).mostrar());
        vista.setVisible(true);
    }
}
