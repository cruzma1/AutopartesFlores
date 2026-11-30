package com.autopartesflores;

import javax.swing.*;

public class AutopartesFlores {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                BaseDatos bd = new BaseDatos(BaseDatos.rutaPredeterminada());
                bd.inicializar();
                new VentanaAcceso(bd).setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "No se pudo iniciar el sistema: " + ex.getMessage(), "Autopartes Flores", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });
    }
}
