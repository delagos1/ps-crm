package controller;

import model.Usuario;
import service.AuthService;
import view.LoginView;
import java.util.Arrays;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

public class LoginController {

    private final LoginView vista;
    private final AuthService authService = new AuthService();
    private final int idOrganizacion;
    private final Consumer<Usuario> alAutenticar;

    public LoginController(LoginView vista, int idOrganizacion, Consumer<Usuario> alAutenticar) {
        this.vista = vista;
        this.idOrganizacion = idOrganizacion;
        this.alAutenticar = alAutenticar;
        vista.getBtnIngresar().addActionListener(e -> ingresar());
    }

    private void ingresar() {
        String username = vista.getUsername();
        char[] password = vista.getPassword();
        vista.limpiarPassword();
        vista.getBtnIngresar().setEnabled(false);
        vista.mostrarEstado("Verificando...");

        new SwingWorker<Usuario, Void>() {
            @Override
            protected Usuario doInBackground() throws Exception {
                try {
                    return authService.iniciarSesion(idOrganizacion, username, password);
                } finally {
                    Arrays.fill(password, '\0');
                }
            }

            @Override
            protected void done() {
                try {
                    Usuario usuario = get();
                    if (usuario == null) {
                        vista.mostrarEstado("Credenciales no validas.");
                        return;
                    }
                    alAutenticar.accept(usuario);
                    vista.dispose();
                } catch (Exception e) {
                    vista.mostrarEstado("No se pudo iniciar sesion.");
                } finally {
                    vista.getBtnIngresar().setEnabled(true);
                }
            }
        }.execute();
    }
}
