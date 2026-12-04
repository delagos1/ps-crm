package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import java.util.regex.Pattern;

public class MenuPrincipal extends JFrame {

    private final JPanel menu = new JPanel(new GridLayout(0, 1, 4, 4));
    private final JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JLabel titulo = new JLabel("Inicio");
    private final JTextField buscar = new JTextField(18);
    private final JLabel estado = new JLabel(" ");
    private final DefaultTableModel modelo = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public MenuPrincipal(String usuario, String rol) {
        super("PS CRM | " + usuario + " | " + rol);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(850, 500));
        setSize(1120, 650);
        setLocationRelativeTo(null);
        JPanel lateral = new JPanel(new BorderLayout(8, 8));
        lateral.setBorder(BorderFactory.createEmptyBorder(14, 12, 14, 12));
        lateral.setBackground(new Color(32, 59, 85));
        JLabel marca = new JLabel("PS CRM");
        marca.setForeground(Color.WHITE);
        marca.setFont(marca.getFont().deriveFont(Font.BOLD, 22f));
        lateral.add(marca, BorderLayout.NORTH);
        menu.setOpaque(false);
        lateral.add(menu, BorderLayout.CENTER);
        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 23f));
        JPanel superior = new JPanel(new BorderLayout());
        JPanel cabecera = new JPanel(new BorderLayout(8, 8));
        cabecera.add(titulo, BorderLayout.CENTER);
        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filtro.add(new JLabel("Buscar:"));
        filtro.add(buscar);
        cabecera.add(filtro, BorderLayout.EAST);
        superior.add(cabecera, BorderLayout.NORTH);
        superior.add(acciones, BorderLayout.SOUTH);
        centro.add(superior, BorderLayout.NORTH);
        tabla.setRowHeight(26);
        tabla.setAutoCreateRowSorter(true);
        buscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                filtrar();
            }

            public void removeUpdate(DocumentEvent e) {
                filtrar();
            }

            public void changedUpdate(DocumentEvent e) {
                filtrar();
            }
        });
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);
        centro.add(estado, BorderLayout.SOUTH);
        add(lateral, BorderLayout.WEST);
        add(centro, BorderLayout.CENTER);
    }

    public void menu(String nombre, Runnable accion) {
        JButton boton = new JButton(nombre);
        boton.addActionListener(e -> accion.run());
        menu.add(boton);
    }

    public void pantalla(String nombre, String... columnas) {
        titulo.setText(nombre);
        buscar.setText("");
        acciones.removeAll();
        modelo.setDataVector(new Object[0][], columnas);
        estado.setText(" ");
        acciones.revalidate();
        acciones.repaint();
    }

    public void accion(String nombre, Runnable accion) {
        JButton boton = new JButton(nombre);
        boton.addActionListener(e -> accion.run());
        acciones.add(boton);
        acciones.revalidate();
        acciones.repaint();
    }

    private void filtrar() {
        @SuppressWarnings("unchecked")
        TableRowSorter<DefaultTableModel> sorter = (TableRowSorter<DefaultTableModel>) tabla.getRowSorter();
        sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(buscar.getText())));
    }

    public void fila(Object... datos) {
        modelo.addRow(datos);
        estado.setText(modelo.getRowCount() + " registros");
    }

    public int seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            throw new IllegalArgumentException("Seleccione un registro de la tabla.");
        }
        return ((Number) modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0)).intValue();
    }

    public void mensaje(String texto) {
        JOptionPane.showMessageDialog(this, texto);
    }

    public boolean confirmar(String texto) {
        return JOptionPane.showConfirmDialog(this, texto, "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public boolean formulario(String nombre, Object... campos) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        for (int i = 0; i < campos.length; i += 2) {
            panel.add(new JLabel((String) campos[i]));
            panel.add((Component) campos[i + 1]);
        }
        return JOptionPane.showConfirmDialog(this, panel, nombre, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }
}
