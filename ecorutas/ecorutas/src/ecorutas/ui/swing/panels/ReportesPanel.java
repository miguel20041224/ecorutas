package ecorutas.ui.swing.panels;

import ecorutas.security.Sesion;
import ecorutas.ui.swing.MainFrame;
import ecorutas.ui.swing.theme.AppTheme;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Font;
import java.time.LocalDate;

public class ReportesPanel extends JPanel implements MainFrame.ActualizableVista {

    private final JTextArea area = new JTextArea();
    private final JTextField fecha = new JTextField();

    public ReportesPanel() {
        setBackground(AppTheme.FONDO);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel("Reportes administrativos");
        titulo.setFont(AppTheme.TITULO);
        titulo.setForeground(AppTheme.PRIMARIO);
        add(titulo, BorderLayout.NORTH);

        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(new JScrollPane(area), BorderLayout.CENTER);

        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setOpaque(false);
        bar.add(new JLabel("Fecha simulada (AAAA-MM-DD):"), BorderLayout.WEST);
        fecha.setText(String.valueOf(Sesion.get().getAgenciaService().getFechaHoySimulada()));
        bar.add(fecha, BorderLayout.CENTER);
        JButton actualizar = new JButton("Generar reportes");
        actualizar.addActionListener(e -> generar());
        bar.add(actualizar, BorderLayout.EAST);
        add(bar, BorderLayout.SOUTH);
    }

    private void generar() {
        try {
            Sesion.get().getAgenciaService().setFechaHoySimulada(LocalDate.parse(fecha.getText().trim()));
        } catch (Exception ignored) {
            // mantener fecha previa
        }
        area.setText(Sesion.get().getAgenciaService().generarReportesTexto());
        area.setCaretPosition(0);
    }

    @Override
    public void actualizar() {
        fecha.setText(String.valueOf(Sesion.get().getAgenciaService().getFechaHoySimulada()));
        generar();
    }
}
