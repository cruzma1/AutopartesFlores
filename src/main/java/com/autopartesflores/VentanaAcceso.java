package com.autopartesflores;

import java.awt.GridLayout;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class VentanaAcceso extends JFrame {
    public VentanaAcceso(BaseDatos bd) throws Exception {
        super("Autopartes Flores - Acceso");
        boolean nueva = !bd.existeAdmin();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        JTextField usuario = new JTextField("admin", 16);
        usuario.setEditable(false);
        JPasswordField clave = new JPasswordField(16);
        JPasswordField repetir = new JPasswordField(16);
        p.add(new JLabel("Usuario")); p.add(usuario);
        p.add(new JLabel(nueva ? "Clave (mín. 8 caracteres)" : "Contraseña")); p.add(clave);
        if (nueva) { p.add(new JLabel("Confirmar clave")); p.add(repetir); }
        JButton salir = new JButton("Salir");
        JButton entrar = new JButton(nueva ? "Crear e ingresar" : "Ingresar");
        p.add(salir); p.add(entrar);
        salir.addActionListener(e -> dispose());
        entrar.addActionListener(e -> {
            char[] a = clave.getPassword(), b = repetir.getPassword();
            try {
                if (nueva && !bd.existeAdmin()) {
                    if (!Arrays.equals(a, b)) throw new IllegalArgumentException("Las contraseñas no coinciden.");
                    bd.crearAdmin(a);
                }
                if (!bd.autenticar(usuario.getText(), a)) throw new IllegalArgumentException("Contraseña incorrecta.");
                new VentanaPrincipal(bd).setVisible(true);
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Acceso", JOptionPane.WARNING_MESSAGE);
            } finally {
                Arrays.fill(a, '\0'); Arrays.fill(b, '\0'); clave.setText(""); repetir.setText("");
            }
        });
        setContentPane(p);
        getRootPane().setDefaultButton(entrar);
        pack(); setResizable(false); setLocationRelativeTo(null);
    }
}
