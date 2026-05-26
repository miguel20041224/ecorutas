package ecorutas.ui.swing.util;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public final class Tablas {

    private Tablas() {
    }

    public static DefaultTableModel modelo(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void configurar(JTable tabla) {
        tabla.setRowHeight(28);
        tabla.setAutoCreateRowSorter(true);
        tabla.getTableHeader().setReorderingAllowed(false);
    }
}
