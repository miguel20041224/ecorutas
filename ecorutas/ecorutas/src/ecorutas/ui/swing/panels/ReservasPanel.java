package ecorutas.ui.swing.panels;

import ecorutas.EstadoReserva;
import ecorutas.ListaEnlazada;
import ecorutas.LineaServicioReserva;
import ecorutas.MedioPago;
import ecorutas.Reserva;
import ecorutas.security.RolUsuario;
import ecorutas.security.Sesion;
import ecorutas.security.Usuario;
import ecorutas.ui.swing.MainFrame;
import ecorutas.ui.swing.theme.AppTheme;
import ecorutas.ui.swing.util.Tablas;
import ecorutas.ui.swing.util.UiMessages;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;

public class ReservasPanel extends JPanel implements MainFrame.ActualizableVista {

    private final Usuario usuario;
    private final DefaultTableModel modelo = Tablas.modelo(
            new String[]{"ID", "Cliente", "Paquete", "Pers.", "Estado", "Total", "Salida"});
    private final JTable tabla = new JTable(modelo);

    private final JTextField docCliente = new JTextField();
    private final JTextField codPaquete = new JTextField();
    private final JTextField personas = new JTextField();
    private final JTextField fechaSalida = new JTextField();
    private final JTextField promo = new JTextField("0");
    private final JTextField codigosServicios = new JTextField();
    private final JTextField idReserva = new JTextField();
    private final JTextField montoPago = new JTextField();
    private final javax.swing.JComboBox<MedioPago> medio = new javax.swing.JComboBox<>(MedioPago.values());

    public ReservasPanel(Usuario usuario) {
        this.usuario = usuario;
        setBackground(AppTheme.FONDO);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel("Reservas");
        titulo.setFont(AppTheme.TITULO);
        titulo.setForeground(AppTheme.PRIMARIO);
        add(titulo, BorderLayout.NORTH);

        Tablas.configurar(tabla);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        if (usuario.getRol() == RolUsuario.CLIENTE && usuario.getDocumentoCliente() != null) {
            docCliente.setText(usuario.getDocumentoCliente());
            docCliente.setEditable(false);
        }

        JPanel crear = new JPanel(new GridLayout(2, 4, 8, 8));
        crear.setOpaque(false);
        crear.add(campo("Doc. cliente", docCliente));
        crear.add(campo("Cód. paquete", codPaquete));
        crear.add(campo("Personas", personas));
        crear.add(campo("Fecha salida", fechaSalida));
        crear.add(campo("% promo", promo));
        crear.add(campo("Servicios (códigos ,)", codigosServicios));

        JButton btnCrear = new JButton("Crear reserva");
        btnCrear.addActionListener(e -> crearReserva());

        JPanel acciones = new JPanel(new GridLayout(1, 4, 8, 0));
        acciones.setOpaque(false);
        acciones.add(campo("ID reserva", idReserva));
        acciones.add(campo("Monto pago", montoPago));
        acciones.add(campo("Medio", medio));
        JButton confirmar = new JButton("Confirmar");
        confirmar.addActionListener(e -> accionId(true, false, false));
        JButton cancelar = new JButton("Cancelar");
        cancelar.addActionListener(e -> accionId(false, true, false));
        JButton pagar = new JButton("Registrar pago");
        pagar.addActionListener(e -> accionId(false, false, true));
        acciones.add(confirmar);
        acciones.add(cancelar);
        acciones.add(pagar);

        JPanel sur = new JPanel(new BorderLayout(0, 8));
        sur.setOpaque(false);
        sur.add(crear, BorderLayout.NORTH);
        sur.add(btnCrear, BorderLayout.CENTER);
        if (usuario.getRol() != RolUsuario.CLIENTE) {
            sur.add(acciones, BorderLayout.SOUTH);
        }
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

    private void crearReserva() {
        try {
            ListaEnlazada<LineaServicioReserva> lineas = new ListaEnlazada<>();
            String raw = codigosServicios.getText().trim();
            if (!raw.isEmpty()) {
                for (String cod : raw.split(",")) {
                    String c = cod.trim();
                    if (!c.isEmpty()) {
                        lineas.agregarFinal(new LineaServicioReserva(c.toUpperCase(), 1));
                    }
                }
            }
            String msg = Sesion.get().getAgenciaService().crearReserva(
                    docCliente.getText().trim(), codPaquete.getText().trim(),
                    Integer.parseInt(personas.getText().trim()), lineas,
                    LocalDate.parse(fechaSalida.getText().trim()),
                    Double.parseDouble(promo.getText().trim()));
            UiMessages.info(this, msg);
            actualizar();
        } catch (Exception ex) {
            UiMessages.error(this, "Datos inválidos. Use AAAA-MM-DD en la fecha.");
        }
    }

    private void accionId(boolean confirmar, boolean cancelar, boolean pago) {
        try {
            int id = Integer.parseInt(idReserva.getText().trim());
            var svc = Sesion.get().getAgenciaService();
            String msg;
            if (confirmar) {
                msg = svc.confirmarReserva(id);
            } else if (cancelar) {
                msg = svc.cancelarReserva(id);
            } else {
                msg = svc.registrarPago(id, (MedioPago) medio.getSelectedItem(),
                        Double.parseDouble(montoPago.getText().trim()));
            }
            UiMessages.info(this, msg);
            actualizar();
        } catch (NumberFormatException ex) {
            UiMessages.error(this, "ID o monto inválido.");
        }
    }

    @Override
    public void actualizar() {
        modelo.setRowCount(0);
        String filtroDoc = usuario.getRol() == RolUsuario.CLIENTE ? usuario.getDocumentoCliente() : null;
        for (Reserva r : Sesion.get().getAgenciaService().listarReservas()) {
            if (filtroDoc != null && !filtroDoc.equals(r.getDocumentoCliente())) {
                continue;
            }
            modelo.addRow(new Object[]{
                    r.getId(), r.getDocumentoCliente(), r.getCodigoPaquete(),
                    r.getCantidadPersonas(), r.getEstado(), r.getMontoTotal(), r.getFechaSalida()
            });
        }
    }
}
