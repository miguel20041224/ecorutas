package ecorutas.ui.swing.theme;

import java.awt.Color;
import java.awt.Font;

public final class AppTheme {

    public static final Color PRIMARIO = new Color(0x1B, 0x5E, 0x20);
    public static final Color PRIMARIO_CLARO = new Color(0x2E, 0x7D, 0x32);
    public static final Color FONDO = new Color(0xF1, 0xF8, 0xE9);
    public static final Color TEXTO = new Color(0x1B, 0x1B, 0x1B);
    public static final Color BORDE = new Color(0xC8, 0xE6, 0xC9);

    public static final Font TITULO = new Font("SansSerif", Font.BOLD, 22);
    public static final Font SUBTITULO = new Font("SansSerif", Font.BOLD, 14);
    public static final Font NORMAL = new Font("SansSerif", Font.PLAIN, 13);

    private AppTheme() {
    }

    public static void aplicarFlatLaf() {
        try {
            com.formdev.flatlaf.FlatLightLaf.setup();
            javax.swing.UIManager.put("Button.arc", 12);
            javax.swing.UIManager.put("Component.arc", 8);
            javax.swing.UIManager.put("TextComponent.arc", 8);
        } catch (Exception ex) {
            try {
                javax.swing.UIManager.setLookAndFeel(
                        javax.swing.UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // usar L&F por defecto
            }
        }
    }
}
