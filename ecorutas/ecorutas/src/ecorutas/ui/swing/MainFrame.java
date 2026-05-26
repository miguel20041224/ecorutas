package ecorutas.ui.swing;

import ecorutas.security.RolUsuario;
import ecorutas.security.Sesion;
import ecorutas.security.Usuario;
import ecorutas.ui.swing.panels.ClientesPanel;
import ecorutas.ui.swing.panels.DashboardPanel;
import ecorutas.ui.swing.panels.PaquetesPanel;
import ecorutas.ui.swing.panels.ReportesPanel;
import ecorutas.ui.swing.panels.ReservasPanel;
import ecorutas.ui.swing.panels.ServiciosPanel;
import ecorutas.ui.swing.theme.AppTheme;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel centro = new JPanel(cards);
    private final Map<String, Runnable> refrescos = new LinkedHashMap<>();

    public MainFrame() {
        super("EcoRutas — Panel administrativo");
        if (!Sesion.get().activa()) {
            throw new IllegalStateException("No hay sesión activa");
        }
        Usuario u = Sesion.get().getUsuario();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);

        JLabel usuarioLbl = new JLabel(u.getNombreCompleto() + "  ·  " + u.getRol());
        usuarioLbl.setFont(AppTheme.SUBTITULO);
        usuarioLbl.setForeground(Color.WHITE);
        usuarioLbl.setBorder(new EmptyBorder(8, 16, 8, 16));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(AppTheme.PRIMARIO);
        top.add(usuarioLbl, BorderLayout.WEST);
        JButton salir = new JButton("Cerrar sesión");
        salir.addActionListener(e -> cerrarSesion());
        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topRight.setOpaque(false);
        topRight.add(salir);
        top.add(topRight, BorderLayout.EAST);

        JPanel nav = new JPanel();
        nav.setLayout(new java.awt.GridLayout(0, 1, 0, 4));
        nav.setBackground(AppTheme.PRIMARIO_CLARO);
        nav.setBorder(new EmptyBorder(12, 8, 12, 8));
        nav.setPreferredSize(new Dimension(200, 0));

        registrarPanel(nav, "dashboard", "Inicio", new DashboardPanel());
        if (u.getRol().puedeGestionarCatalogos()) {
            registrarPanel(nav, "clientes", "Clientes", new ClientesPanel());
            registrarPanel(nav, "paquetes", "Paquetes", new PaquetesPanel());
            registrarPanel(nav, "servicios", "Servicios", new ServiciosPanel());
        }
        if (u.getRol().puedeGestionarReservas()) {
            registrarPanel(nav, "reservas", "Reservas", new ReservasPanel(u));
        }
        if (u.getRol().puedeVerReportes()) {
            registrarPanel(nav, "reportes", "Reportes", new ReportesPanel());
        }

        JPanel root = new JPanel(new BorderLayout());
        root.add(top, BorderLayout.NORTH);
        root.add(nav, BorderLayout.WEST);
        root.add(centro, BorderLayout.CENTER);
        setContentPane(root);
        mostrar("dashboard");
    }

    private void registrarPanel(JPanel nav, String id, String titulo, JPanel panel) {
        JButton btn = new JButton(titulo);
        btn.setFocusPainted(false);
        btn.addActionListener(e -> mostrar(id));
        nav.add(btn);
        centro.add(panel, id);
        if (panel instanceof ActualizableVista vista) {
            refrescos.put(id, vista::actualizar);
        }
    }

    private void mostrar(String id) {
        cards.show(centro, id);
        Runnable r = refrescos.get(id);
        if (r != null) {
            r.run();
        }
    }

    private void cerrarSesion() {
        Sesion.get().cerrar();
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    public interface ActualizableVista {
        void actualizar();
    }
}
