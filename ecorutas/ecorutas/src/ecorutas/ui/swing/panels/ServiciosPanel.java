package ecorutas.ui.swing.panels;

import ecorutas.CategoriaServicio;
import ecorutas.EstadoServicio;
import ecorutas.ServicioAdicional;
import ecorutas.security.Sesion;
import ecorutas.ui.swing.MainFrame;
import ecorutas.ui.swing.theme.AppTheme;
import ecorutas.ui.swing.util.Tablas;
import ecorutas.ui.swing.util.UiMessages;

import javax.swing.JButton;
import javax.swing.JCheckBox;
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

public class ServiciosPanel extends JPanel implements MainFrame.ActualizableVista {

    private final DefaultTableModel modelo = Tablas.modelo(
            new String[]{"Código", "Nombre", "Categoría", "Precio", "Modo", "Estado", "Disp.", "Cupo"});
    private final JTable tabla = new JTable(modelo);

    private final JTextField codigo = new JTextField();
    private final JTextField nombre = new JTextField();
    private final JTextField precio = new JTextField();
    private final JComboBox<ServicioAdicional.ModoCalculo> modo = new JComboBox<>(ServicioAdicional.ModoCalculo.values());
    private final JTextField cupo = new JTextField("0");
    private final JComboBox<CategoriaServicio> categoria = new JComboBox<>(CategoriaServicio.values());
    private final JComboBox<EstadoServicio> estado = new JComboBox<>(EstadoServicio.values());
    private final JCheckBox disponible = new JCheckBox("Disponible", true);

    private final JTextField codPaquete = new JTextField();
    private final JTextField codServAsoc = new JTextField();
    private final JTextField cantAsoc = new JTextField("1");
    private final JCheckBox incluidoBase = new JCheckBox("Incluido en precio base");

    public ServiciosPanel() {
        setBackground(AppTheme.FONDO);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel("Servicios turísticos");
        titulo.setFont(AppTheme.TITULO);
        titulo.setForeground(AppTheme.PRIMARIO);
        add(titulo, BorderLayout.NORTH);

        Tablas.configurar(tabla);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setOpaque(false);
        form.add(campo("Código", codigo));
        form.add(campo("Nombre", nombre));
        form.add(campo("Precio", precio));
        form.add(campo("Modo cálculo", modo));
        form.add(campo("Cupo cola", cupo));
        form.add(campo("Categoría", categoria));
        form.add(campo("Estado", estado));
        JPanel dispP = new JPanel(new BorderLayout());
        dispP.setOpaque(false);
        dispP.add(new JLabel("Disponibilidad"), BorderLayout.NORTH);
        dispP.add(disponible, BorderLayout.CENTER);
        form.add(dispP);

        JButton crear = new JButton("Crear servicio");
        crear.addActionListener(e -> crearServicio());
        JButton eliminar = new JButton("Eliminar seleccionado");
        eliminar.addActionListener(e -> eliminarSeleccionado());

        JPanel asoc = new JPanel(new GridLayout(1, 5, 8, 0));
        asoc.setOpaque(false);
        asoc.add(campo("Paquete", codPaquete));
        asoc.add(campo("Servicio", codServAsoc));
        asoc.add(campo("Cant.", cantAsoc));
        JPanel inc = new JPanel(new BorderLayout());
        inc.setOpaque(false);
        inc.add(incluidoBase, BorderLayout.CENTER);
        asoc.add(inc);
        JButton asociar = new JButton("Asociar a paquete");
        asociar.addActionListener(e -> asociar());
        asoc.add(asociar);

        JPanel sur = new JPanel(new BorderLayout(0, 8));
        sur.setOpaque(false);
        sur.add(form, BorderLayout.NORTH);
        JPanel btns = new JPanel(new GridLayout(1, 2, 8, 0));
        btns.setOpaque(false);
        btns.add(crear);
        btns.add(eliminar);
        sur.add(btns, BorderLayout.CENTER);
        sur.add(asoc, BorderLayout.SOUTH);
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

    private void crearServicio() {
        try {
            String msg = Sesion.get().getAgenciaService().crearServicio(
                    codigo.getText().trim(), nombre.getText().trim(),
                    Double.parseDouble(precio.getText().trim()),
                    (ServicioAdicional.ModoCalculo) modo.getSelectedItem(),
                    Integer.parseInt(cupo.getText().trim()),
                    (CategoriaServicio) categoria.getSelectedItem(),
                    (EstadoServicio) estado.getSelectedItem(),
                    disponible.isSelected());
            UiMessages.info(this, msg);
            actualizar();
        } catch (NumberFormatException ex) {
            UiMessages.error(this, "Precio y cupo deben ser numéricos.");
        }
    }

    private void eliminarSeleccionado() {
        int row = tabla.getSelectedRow();
        if (row < 0) {
            UiMessages.error(this, "Seleccione un servicio en la tabla.");
            return;
        }
        String cod = String.valueOf(modelo.getValueAt(row, 0));
        if (UiMessages.confirmar(this, "¿Eliminar servicio " + cod + "?")) {
            UiMessages.info(this, Sesion.get().getAgenciaService().eliminarServicio(cod));
            actualizar();
        }
    }

    private void asociar() {
        try {
            String msg = Sesion.get().getAgenciaService().asociarServicioAPaquete(
                    codPaquete.getText().trim(), codServAsoc.getText().trim(),
                    Integer.parseInt(cantAsoc.getText().trim()), incluidoBase.isSelected());
            double ref = Sesion.get().getAgenciaService()
                    .calcularPrecioTotalPaquetePorPersona(codPaquete.getText().trim());
            UiMessages.info(this, msg + (ref >= 0 ? "\nPrecio ref./persona: $" + (int) ref : ""));
        } catch (NumberFormatException ex) {
            UiMessages.error(this, "Cantidad inválida.");
        }
    }

    @Override
    public void actualizar() {
        modelo.setRowCount(0);
        for (ServicioAdicional s : Sesion.get().getAgenciaService().listarServicios()) {
            modelo.addRow(new Object[]{
                    s.getCodigo(), s.getNombre(), s.getCategoria(), s.getPrecioUnitario(),
                    s.getModo(), s.getEstado(), s.isDisponible() ? "Sí" : "No", s.getCupoMaxCola()
            });
        }
    }
}
