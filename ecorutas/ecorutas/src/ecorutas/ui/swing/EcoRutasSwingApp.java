package ecorutas.ui.swing;

import ecorutas.ui.swing.theme.AppTheme;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de la interfaz gráfica Swing.
 */
public final class EcoRutasSwingApp {

    private EcoRutasSwingApp() {
    }

    public static void main(String[] args) {
        AppTheme.aplicarFlatLaf();
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getLookAndFeel());
            } catch (Exception ignored) {
            }
            new LoginFrame().setVisible(true);
        });
    }
}
