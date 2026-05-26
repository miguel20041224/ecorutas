package ecorutas.ui.swing.panels;

import ecorutas.Paquete;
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

public class PaquetesPanel extends JPanel implements MainFrame.ActualizableVista {

    private final DefaultTableModel modelo = Tablas.modelo(
            new String[]{"Código", "Destino", "Días", "Tipo", "Precio/pers", "Plazas disp.", "Salida fija"});
    private final JTable tabla = new JTable(modelo);

    private final JTextField codigo = new JTextField();
    private final JTextField destino = new JTextField();
    private final JTextField dias = new JTextField();
    private final JComboBox<Paquete.TipoPaquete> tipo = new JComboBox<>(Paquete.TipoPaquete.values());
    private final JTextField precio = new JTextField();
    private final JTextField plazas = new JTextField();
    private final JTextField fechaFija = new JTextField();

    public PaquetesPanel() {
        setBackground(AppTheme.FONDO);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel("Paquetes turísticos");
        titulo.setFont(AppTheme.TITULO);
        titulo.setForeground(AppTheme.PRIMARIO);
        add(titulo, BorderLayout.NORTH);

        Tablas.configurar(tabla);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8));
        form.setOpaque(false);
        form.add(campo("Código", codigo));
        form.add(campo("Destino", destino));
        form.add(campo("Duración días", dias));
        form.add(campo("Tipo", tipo));
        form.add(campo("Precio/persona", precio));
        form.add(campo("Plazas", plazas));
        form.add(campo("Fecha fija (opc.)", fechaFija));

        JButton guardar = new JButton("Registrar paquete");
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
            String msg = Sesion.get().getAgenciaService().crearPaquete(
                    codigo.getText().trim(), destino.getText().trim(),
                    Integer.parseInt(dias.getText().trim()),
                    (Paquete.TipoPaquete) tipo.getSelectedItem(),
                    Double.parseDouble(precio.getText().trim()),
                    Integer.parseInt(plazas.getText().trim()),
                    fechaFija.getText().trim());
            UiMessages.info(this, msg);
            actualizar();
        } catch (NumberFormatException ex) {
            UiMessages.error(this, "Revise los campos numéricos.");
        }
    }

    @Override
    public void actualizar() {
        modelo.setRowCount(0);
        for (Paquete p : Sesion.get().getAgenciaService().listarPaquetes()) {
            modelo.addRow(new Object[]{
                    p.getCodigo(), p.getDestino(), p.getDuracionDias(), p.getTipo(),
                    p.getPrecioPorPersona(), p.getPlazasDisponibles(),
                    p.getFechaSalidaFija() != null ? p.getFechaSalidaFija() : ""
            });
        }
    }
}
