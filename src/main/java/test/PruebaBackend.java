package test;

import model.Usuario;
import model.Pago;
import model.Recibo;
import service.AuthService;
import service.PagoService;
import java.util.Arrays;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

public class PruebaBackend {

    public static void main(String[] args) throws Exception {
        String username = JOptionPane.showInputDialog("Usuario de recepcion (organizacion 1):");
        if (username == null) {
            return;
        }
        JPasswordField campo = new JPasswordField();
        if (JOptionPane.showConfirmDialog(null, campo, "Contrasena", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        char[] password = campo.getPassword();
        Usuario usuario;
        try {
            usuario = new AuthService().iniciarSesion(1, username, password);
        } finally {
            Arrays.fill(password, '\0');
            campo.setText("");
        }
        if (usuario == null) {
            System.out.println("Login rechazado.");
            return;
        }
        System.out.println("Login correcto: " + usuario.getNombreRol());
        String entrada = JOptionPane.showInputDialog("ID de cita FINALIZADA de prueba:");
        if (entrada == null) {
            return;
        }
        int idCita = Integer.parseInt(entrada);
        PagoService servicio = new PagoService();
        boolean primero = servicio.registrarPago(idCita, usuario.getIdUsuario());
        boolean segundo = servicio.registrarPago(idCita, usuario.getIdUsuario());
        System.out.println("Primer pago: " + primero);
        System.out.println("Pago duplicado: " + segundo);
        if (primero) {
            Pago pago = servicio.consultarPago(idCita);
            Recibo recibo = servicio.consultarRecibo(pago.getIdPago());
            System.out.println("Monto: " + pago.getMonto());
            System.out.println("Recibo: " + recibo.getNumeroRecibo());
        }
    }
}
