package ecorutas.ui.swing;

import ecorutas.application.AgenciaApplicationService;
import ecorutas.security.AuthService;
import ecorutas.security.Sesion;
import ecorutas.security.Usuario;
import ecorutas.ui.swing.theme.AppTheme;
import ecorutas.ui.swing.util.UiMessages;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();
    private final AgenciaApplicationService agenciaService = new AgenciaApplicationService();

    private JTextField usuarioField;
    private JPasswordField passwordField;

    public LoginFrame() {
        super("EcoRutas — Inicio de sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(480, 420));
        setLocationRelativeTo(null);
        setContentPane(construirContenido());
    }

    private JPanel construirContenido() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppTheme.FONDO);
        root.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel titulo = new JLabel("ECORUTAS");
        titulo.setFont(AppTheme.TITULO);
        titulo.setForeground(AppTheme.PRIMARIO);
        JLabel subt = new JLabel("Agencia de ecoturismo");
        subt.setFont(AppTheme.NORMAL);
        subt.setForeground(AppTheme.TEXTO);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titulo, BorderLayout.NORTH);
        header.add(subt, BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Ingresar", panelLogin());
        tabs.addTab("Registro cliente", panelRegistro());
        tabs.addTab("Recuperar", panelRecuperar());
        root.add(tabs, BorderLayout.CENTER);
        return root;
    }

    private JPanel panelLogin() {
        JPanel p = formularioBase();
        usuarioField = new JTextField(16);
        passwordField = new JPasswordField(16);
        agregarFila(p, 0, "Usuario", usuarioField);
        agregarFila(p, 1, "Contraseña", passwordField);

        JButton ingresar = botonPrimario("Iniciar sesión");
        ingresar.addActionListener(e -> intentarLogin());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 4, 4, 4);
        p.add(ingresar, gbc);

        JLabel ayuda = new JLabel("<html><small>Demo: admin/admin123 · empleado/empleado123 · cliente/cliente123</small></html>");
        gbc.gridy = 3;
        gbc.insets = new Insets(8, 4, 4, 4);
        p.add(ayuda, gbc);
        return p;
    }

    private JPanel panelRegistro() {
        JPanel p = formularioBase();
        JTextField user = new JTextField(16);
        JPasswordField pass = new JPasswordField(16);
        JTextField nombre = new JTextField(16);
        JTextField doc = new JTextField(16);
        agregarFila(p, 0, "Usuario", user);
        agregarFila(p, 1, "Contraseña", pass);
        agregarFila(p, 2, "Nombre", nombre);
        agregarFila(p, 3, "Documento", doc);

        JButton reg = botonPrimario("Registrar");
        reg.addActionListener(e -> {
            String msg = authService.registrarClienteUsuario(
                    user.getText(), new String(pass.getPassword()), nombre.getText(), doc.getText());
            UiMessages.info(this, msg);
        });
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 4, 4, 4);
        p.add(reg, gbc);
        return p;
    }

    private JPanel panelRecuperar() {
        JPanel p = formularioBase();
        JTextField user = new JTextField(16);
        JTextField correo = new JTextField(16);
        agregarFila(p, 0, "Usuario", user);
        agregarFila(p, 1, "Correo (opcional)", correo);
        JButton btn = botonPrimario("Obtener ayuda");
        btn.addActionListener(e -> UiMessages.info(this,
                authService.recuperarMensaje(user.getText(), correo.getText())));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 4, 4, 4);
        p.add(btn, gbc);
        return p;
    }

    private void intentarLogin() {
        Usuario u = authService.autenticar(usuarioField.getText(), new String(passwordField.getPassword()));
        if (u == null) {
            UiMessages.error(this, "Usuario o contraseña incorrectos.");
            return;
        }
        Sesion.get().iniciar(u, agenciaService);
        dispose();
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }

    private static JPanel formularioBase() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(16, 8, 8, 8));
        return p;
    }

    private static void agregarFila(JPanel p, int row, String label, java.awt.Component field) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 4, 6, 8);
        p.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        p.add(field, gbc);
    }

    private static JButton botonPrimario(String texto) {
        JButton b = new JButton(texto);
        b.setBackground(AppTheme.PRIMARIO);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        return b;
    }
}
