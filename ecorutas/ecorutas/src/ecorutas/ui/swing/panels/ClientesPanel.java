package ecorutas.ui.swing.panels;

import ecorutas.Cliente;
import ecorutas.security.Sesion;
import ecorutas.ui.swing.MainFrame;
import ecorutas.ui.swing.theme.AppTheme;
import ecorutas.ui.swing.util.Tablas;
import ecorutas.ui.swing.util.UiMessages;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class ClientesPanel extends JPanel implements MainFrame.ActualizableVista {

    private final DefaultTableModel modelo = Tablas.modelo(
            new String[]{"Documento", "Nombre", "Edad", "Género", "Teléfono", "Correo", "Tipo"});
    private final JTable tabla = new JTable(modelo);

    private final JTextField doc = new JTextField();
    private final JTextField nombre = new JTextField();
    private final JTextField edad = new JTextField();
    private final JTextField genero = new JTextField();
    private final JTextField tel = new JTextField();
    private final JTextField correo = new JTextField();
    private final JComboBox<Cliente.TipoCliente> tipo = new JComboBox<>(Cliente.TipoCliente.values());

    public ClientesPanel() {
        setBackground(AppTheme.FONDO);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel("Clientes");
        titulo.setFont(AppTheme.TITULO);
        titulo.setForeground(AppTheme.PRIMARIO);
        add(titulo, BorderLayout.NORTH);

        Tablas.configurar(tabla);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setOpaque(false);
        form.add(campo("Documento", doc));
        form.add(campo("Nombre", nombre));
        form.add(campo("Edad", edad));
        form.add(campo("Género", genero));
        form.add(campo("Teléfono", tel));
        form.add(campo("Correo", correo));
        form.add(campo("Tipo", tipo));

        JButton guardar = new JButton("Registrar cliente");
        guardar.addActionListener(e -> registrar());
        JPanel sur = new JPanel(new BorderLayout());
        sur.setOpaque(false);
        sur.add(form, BorderLayout.CENTER);
        sur.add(guardar, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);
        actualizar();
    }

    private static JPanel campo(String label, java.awt.Component c) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(new JLabel(label), BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private void registrar() {
        try {
            int e = Integer.parseInt(edad.getText().trim());
            String msg = Sesion.get().getAgenciaService().crearCliente(
                    doc.getText().trim(), nombre.getText().trim(), e,
                    genero.getText().trim(), tel.getText().trim(), correo.getText().trim(),
                    (Cliente.TipoCliente) tipo.getSelectedItem());
            UiMessages.info(this, msg);
            actualizar();
        } catch (NumberFormatException ex) {
            UiMessages.error(this, "La edad debe ser un número.");
        }
    }

    @Override
    public void actualizar() {
        modelo.setRowCount(0);
        for (Cliente c : Sesion.get().getAgenciaService().listarClientes()) {
            modelo.addRow(new Object[]{
                    c.getDocumento(), c.getNombre(), c.getEdad(), c.getGenero(),
                    c.getTelefono(), c.getCorreo(), c.getTipoCliente()
            });
        }
    }
}
