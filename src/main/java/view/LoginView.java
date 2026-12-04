package view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.BorderFactory;

public class LoginView extends JFrame {

    private final JTextField txtUsuario = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JButton btnIngresar = new JButton("Ingresar");
    private final JLabel lblEstado = new JLabel(" ");

    public LoginView() {
        super("PS CRM - Inicio de sesion");
        JPanel campos = new JPanel(new GridLayout(2, 2, 8, 8));
        campos.add(new JLabel("Usuario"));
        campos.add(txtUsuario);
        campos.add(new JLabel("Contrasena"));
        campos.add(txtPassword);
        JPanel contenido = new JPanel(new BorderLayout(10, 10));
        contenido.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contenido.add(campos, BorderLayout.CENTER);
        JPanel acciones = new JPanel(new BorderLayout(8, 8));
        acciones.add(btnIngresar, BorderLayout.NORTH);
        acciones.add(lblEstado, BorderLayout.SOUTH);
        contenido.add(acciones, BorderLayout.SOUTH);
        setContentPane(contenido);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getRootPane().setDefaultButton(btnIngresar);
        pack();
        setLocationRelativeTo(null);
    }

    public String getUsername() {
        return txtUsuario.getText();
    }

    public char[] getPassword() {
        return txtPassword.getPassword();
    }

    public void limpiarPassword() {
        txtPassword.setText("");
    }

    public JButton getBtnIngresar() {
        return btnIngresar;
    }

    public void mostrarEstado(String mensaje) {
        lblEstado.setText(mensaje);
    }
}
