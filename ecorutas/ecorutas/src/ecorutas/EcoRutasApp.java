package ecorutas;

import ecorutas.ui.swing.EcoRutasSwingApp;

/**
 * Lanzador unificado: interfaz gráfica por defecto, consola con {@code --console}.
 */
public final class EcoRutasApp {

    private EcoRutasApp() {
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--console".equalsIgnoreCase(args[0])) {
            Main.main(args);
        } else {
            EcoRutasSwingApp.main(args);
        }
    }
}
