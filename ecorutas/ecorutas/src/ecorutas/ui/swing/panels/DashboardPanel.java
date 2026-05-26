package ecorutas.ui.swing.panels;

import ecorutas.EstadoReserva;
import ecorutas.Reserva;
import ecorutas.security.Sesion;
import ecorutas.ui.swing.MainFrame;
import ecorutas.ui.swing.theme.AppTheme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.GridLayout;

public class DashboardPanel extends JPanel implements MainFrame.ActualizableVista {

    private final JLabel clientesLbl = tarjeta("Clientes");
    private final JLabel paquetesLbl = tarjeta("Paquetes");
    private final JLabel serviciosLbl = tarjeta("Servicios");
    private final JLabel reservasLbl = tarjeta("Reservas");
    private final JLabel confirmadasLbl = tarjeta("Confirmadas");
    private final JLabel fechaLbl = new JLabel();

    public DashboardPanel() {
        setBackground(AppTheme.FONDO);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        setLayout(new java.awt.BorderLayout(0, 16));

        JLabel titulo = new JLabel("Dashboard");
        titulo.setFont(AppTheme.TITULO);
        titulo.setForeground(AppTheme.PRIMARIO);
        add(titulo, java.awt.BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 16, 16));
        grid.setOpaque(false);
        grid.add(clientesLbl);
        grid.add(paquetesLbl);
        grid.add(serviciosLbl);
        grid.add(reservasLbl);
        grid.add(confirmadasLbl);
        grid.add(fechaLbl);
        add(grid, java.awt.BorderLayout.CENTER);
        actualizar();
    }

    private static JLabel tarjeta(String titulo) {
        JLabel l = new JLabel("<html><b>" + titulo + "</b><br/>0</html>");
        l.setFont(AppTheme.NORMAL);
        l.setOpaque(true);
        l.setBackground(java.awt.Color.WHITE);
        l.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(AppTheme.BORDE),
                new EmptyBorder(16, 16, 16, 16)));
        return l;
    }

    private void setValor(JLabel lbl, String titulo, int valor) {
        lbl.setText("<html><b>" + titulo + "</b><br/><span style='font-size:18px'>" + valor + "</span></html>");
    }

    @Override
    public void actualizar() {
        var svc = Sesion.get().getAgenciaService();
        int conf = 0;
        for (Reserva r : svc.listarReservas()) {
            if (r.getEstado() == EstadoReserva.CONFIRMADA) {
                conf++;
            }
        }
        setValor(clientesLbl, "Clientes", svc.listarClientes().length);
        setValor(paquetesLbl, "Paquetes", svc.listarPaquetes().length);
        setValor(serviciosLbl, "Servicios", svc.listarServicios().length);
        setValor(reservasLbl, "Reservas", svc.listarReservas().length);
        setValor(confirmadasLbl, "Confirmadas", conf);
        fechaLbl.setText("<html><b>Fecha simulada</b><br/>" + svc.getFechaHoySimulada() + "</html>");
        fechaLbl.setFont(AppTheme.NORMAL);
        fechaLbl.setOpaque(true);
        fechaLbl.setBackground(java.awt.Color.WHITE);
        fechaLbl.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(AppTheme.BORDE),
                new EmptyBorder(16, 16, 16, 16)));
    }
}
