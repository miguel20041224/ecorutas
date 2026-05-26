package ecorutas.ui.swing.util;

import javax.swing.JOptionPane;
import java.awt.Component;

public final class UiMessages {

    private UiMessages() {
    }

    public static void info(Component parent, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, "EcoRutas", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, "EcoRutas", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmar(Component parent, String mensaje) {
        return JOptionPane.showConfirmDialog(parent, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
