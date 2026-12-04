package service;

import dao.UsuarioDAO;
import model.Usuario;
import java.security.GeneralSecurityException;
import java.sql.SQLException;

public class AuthService {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public Usuario iniciarSesion(int idOrganizacion, String username, char[] password) throws SQLException, GeneralSecurityException {
        if (idOrganizacion <= 0 || username == null || username.isBlank() || password == null || password.length == 0) {
            return null;
        }
        Usuario usuario = usuarioDAO.autenticar(idOrganizacion, username.trim(), password);
        if (usuario == null || !usuarioDAO.registrarAcceso(usuario.getIdUsuario())) {
            return null;
        }
        return usuario;
    }
}
