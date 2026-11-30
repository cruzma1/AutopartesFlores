package com.autopartesflores;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Dimension;
import java.awt.CardLayout;
import javax.swing.border.EmptyBorder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Menú principal y pantallas básicas. Solo se muestra un módulo a la vez. */
public class VentanaPrincipal extends JFrame {
    private final BaseDatos bd;
    private final JTable vehiculos = tabla("ID", "Marca", "Modelo", "Año", "Color");
    private final JTable catalogo = tabla("ID", "Autoparte", "Estado");
    private final JTable inventario = tabla("ID", "Autoparte", "Vehículo", "Descripción", "Precio", "Estado");
    private final JTable busqueda = tabla("ID", "Autoparte", "Vehículo", "Descripción", "Precio", "Estado");
    private final JTable ventas = tabla("ID", "Fecha", "Autoparte", "Vehículo", "Precio");
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final CardLayout navegacion = new CardLayout();
    private final JPanel pantallas = new JPanel(navegacion);

    public VentanaPrincipal(BaseDatos bd) throws Exception {
        super("Autopartes Flores");
        this.bd = bd;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        // Menú de botones: una pantalla por módulo.
        JPanel menu = new JPanel(new GridLayout(0, 1, 5, 5));
        menu.setBorder(new EmptyBorder(15, 35, 15, 35));
        menu.add(new JLabel("AUTOPARTES FLORES", SwingConstants.CENTER));
        menu.add(boton("Vehículos", () -> mostrar("Vehículos")));
        menu.add(boton("Catálogo", () -> mostrar("Catálogo")));
        menu.add(boton("Inventario", () -> mostrar("Inventario")));
        menu.add(boton("Buscar autopartes", () -> mostrar("Buscar autopartes")));
        menu.add(boton("Ventas", () -> mostrar("Ventas")));
        menu.add(boton("Cerrar sesión", () -> {
        	int respuesta = JOptionPane.showConfirmDialog(
        	this,
        	"Deseas cerrar sesion?",
        	"Confirmar cierre de sesion",
        	JOptionPane.YES_NO_OPTION
    	);
    	if (respuesta == JOptionPane.YES_OPTION){
        new VentanaAcceso(bd).setVisible(true);
        dispose();}
	}));
        pantallas.add(menu, "Inicio");
        agregarPantalla("Vehículos", vehiculos,
                boton("Agregar", () -> editarVehiculo(false)),
                boton("Editar", () -> editarVehiculo(true)));
        agregarPantalla("Catálogo", catalogo,
                boton("Agregar", () -> editarTipo(false)),
                boton("Editar", () -> editarTipo(true)));
        agregarPantalla("Inventario", inventario,
                boton("Agregar", this::agregarPieza),
                boton("Editar", this::editarPieza),
                boton("Vender", () -> vender(inventario)));
        agregarPantalla("Buscar autopartes", busqueda,
                boton("Buscar", this::buscar),
                boton("Ver todas", () -> cargarPiezas(busqueda, bd.piezas("", "", "", "", "", null))));
        agregarPantalla("Ventas", ventas,
                boton("Registrar venta", () -> {
                    mostrar("Inventario");
                    JOptionPane.showMessageDialog(this, "Selecciona una pieza disponible y pulsa Vender.");
                }));
        setContentPane(pantallas);
        actualizar();
        mostrar("Inicio");
    }

    private void agregarPantalla(String nombre, JTable tabla, JButton... botones) {
        JPanel pantalla = new JPanel(new BorderLayout(5, 5));
        pantalla.setBorder(new EmptyBorder(8, 8, 8, 8));
        pantalla.add(new JLabel(nombre, SwingConstants.CENTER), BorderLayout.NORTH);
        pantalla.add(panel(tabla, botones), BorderLayout.CENTER);
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.add(boton("Volver al menú", () -> mostrar("Inicio")));
        pantalla.add(pie, BorderLayout.SOUTH);
        pantallas.add(pantalla, nombre);
    }

    private void mostrar(String nombre) {
        navegacion.show(pantallas, nombre);
        boolean inicio = nombre.equals("Inicio");
        setMinimumSize(new Dimension(inicio ? 300 : 620, inicio ? 300 : 330));
        setSize(inicio ? 340 : 760, inicio ? 340 : 420);
        setLocationRelativeTo(null);
    }

    // VEHÍCULOS
    private void editarVehiculo(boolean editar) throws Exception {
        Integer id = editar ? id(vehiculos) : null;
        JTextField marca = new JTextField(18), modelo = new JTextField(18);
        JTextField anio = new JTextField(18), color = new JTextField(18);
        if (editar) {
            marca.setText(valor(vehiculos, 1)); modelo.setText(valor(vehiculos, 2));
            anio.setText(valor(vehiculos, 3)); color.setText(valor(vehiculos, 4));
        }
        JPanel f = formulario("Marca", marca, "Modelo", modelo, "Año", anio, "Color", color);
        if (confirmar(editar ? "Editar vehículo" : "Nuevo vehículo", f, () ->
                bd.guardarVehiculo(id, marca.getText(), modelo.getText(), anio(anio.getText()), color.getText()))) actualizar();
    }

    // CATÁLOGO
    private void editarTipo(boolean editar) throws Exception {
        Integer id = editar ? id(catalogo) : null;
        JTextField nombre = new JTextField(20);
        JCheckBox activo = new JCheckBox("Activo", true);
        if (editar) { nombre.setText(valor(catalogo, 1)); activo.setSelected("Activo".equals(valor(catalogo, 2))); }
        if (confirmar("Tipo de autoparte", formulario("Nombre", nombre, "Estado", activo),
                () -> bd.guardarTipo(id, nombre.getText(), activo.isSelected()))) actualizar();
    }

    // INVENTARIO
    private void agregarPieza() throws Exception {
        JComboBox<Opcion> vehiculo = opciones(bd.consultar("SELECT id,'#'||id||' - '||marca||' '||modelo||' '||anio||' ('||color||')' FROM vehiculos ORDER BY id"));
        JComboBox<Opcion> tipo = opciones(bd.consultar("SELECT id,nombre FROM catalogo WHERE activo=1 ORDER BY nombre"));
        if (vehiculo.getItemCount() == 0 || tipo.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "Primero registra un vehículo y verifica el catálogo activo."); return;
        }
        JTextField descripcion = new JTextField(20), precio = new JTextField(20);
        JPanel f = formulario("Vehículo", vehiculo, "Autoparte", tipo, "Descripción / estado físico", descripcion, "Precio (MXN)", precio);
        if (confirmar("Agregar pieza", f, () -> bd.agregarPieza(
                ((Opcion) vehiculo.getSelectedItem()).id(), ((Opcion) tipo.getSelectedItem()).id(),
                descripcion.getText(), centavos(precio.getText())))) actualizar();
    }

    private void editarPieza() throws Exception {
        int id = id(inventario);
        disponible(inventario);
        JTextField descripcion = new JTextField(valor(inventario, 3), 20);
        JTextField precio = new JTextField(valor(inventario, 4), 20);
        if (confirmar("Editar pieza", formulario("Descripción", descripcion, "Precio (MXN)", precio),
                () -> bd.editarPieza(id, descripcion.getText(), centavos(precio.getText())))) actualizar();
    }

    // BÚSQUEDA
    private void buscar() throws Exception {
        JTextField tipo = new JTextField(18), marca = new JTextField(18), modelo = new JTextField(18), anio = new JTextField(18);
        JComboBox<String> estado = new JComboBox<>(new String[]{"Todos", "Disponible", "Vendida"});
        JPanel f = formulario("Autoparte", tipo, "Marca", marca, "Modelo", modelo, "Año", anio, "Estado", estado);
        confirmar("Buscar autopartes", f, () -> {
            if (!anio.getText().isBlank()) anio(anio.getText());
            cargarPiezas(busqueda, bd.piezas(tipo.getText(), marca.getText(), modelo.getText(), anio.getText(),
                    estado.getSelectedIndex() == 0 ? "" : estado.getSelectedItem().toString(), null));
        });
    }

    // VENTAS
    private void vender(JTable tabla) throws Exception {
        int id = id(tabla);
        disponible(tabla);
        JTextField precio = new JTextField(valor(tabla, 4), 16);
        JSpinner fecha = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor editor = new JSpinner.DateEditor(fecha, "dd/MM/yyyy");
        editor.getFormat().setLenient(false);
        fecha.setEditor(editor);
        JPanel f = formulario("Autoparte", new JLabel(valor(tabla, 1)), "Vehículo", new JLabel(valor(tabla, 2)),
                "Fecha", fecha, "Precio (MXN)", precio);
        if (confirmar("Registrar venta", f, () -> {
            fecha.commitEdit();
            LocalDate dia = ((Date) fecha.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            bd.vender(id, dia, centavos(precio.getText()));
        })) {
            actualizar(); mostrar("Ventas");
            JOptionPane.showMessageDialog(this, "Venta registrada. La pieza ahora está vendida.");
        }
    }

    private void disponible(JTable t) {
        if (!"Disponible".equals(valor(t, 5))) throw new IllegalArgumentException("La pieza ya está vendida.");
    }

    // CARGA DE TABLAS
    private void actualizar() throws Exception {
        llenar(vehiculos, bd.consultar("SELECT id,marca,modelo,anio,color FROM vehiculos ORDER BY id DESC"));
        llenar(catalogo, bd.consultar("SELECT id,nombre,CASE activo WHEN 1 THEN 'Activo' ELSE 'Inactivo' END FROM catalogo ORDER BY nombre"));
        cargarPiezas(inventario, bd.piezas("", "", "", "", "", null));
        cargarPiezas(busqueda, bd.piezas("", "", "", "", "", null));
        List<Object[]> filas = bd.consultar("SELECT s.id,s.fecha,c.nombre,'#'||v.id||' '||v.marca||' '||v.modelo||' '||v.anio||' ('||v.color||')',s.precio_centavos FROM ventas s JOIN piezas p ON s.pieza_id=p.id JOIN catalogo c ON p.tipo_id=c.id JOIN vehiculos v ON p.vehiculo_id=v.id ORDER BY s.id DESC");
        for (Object[] fila : filas) { fila[1] = LocalDate.parse(fila[1].toString()).format(formatoFecha); fila[4] = dinero(fila[4]); }
        llenar(ventas, filas);
    }

    private void cargarPiezas(JTable t, List<Object[]> filas) {
        DefaultTableModel m = (DefaultTableModel) t.getModel();
        m.setRowCount(0);
        for (Object[] f : filas) {
            String vehiculo = "#" + f[9] + " " + f[2] + " " + f[3] + " " + f[4] + " (" + f[5] + ")";
            m.addRow(new Object[]{f[0], f[1], vehiculo, f[6], dinero(f[7]), f[8]});
        }
    }

    private void llenar(JTable t, List<Object[]> filas) {
        DefaultTableModel m = (DefaultTableModel) t.getModel();
        m.setRowCount(0);
        for (Object[] f : filas) m.addRow(f);
    }

    // COMPONENTES SWING Y VALIDACIONES
    private JTable tabla(String... columnas) {
        JTable t = new JTable(new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
        });
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setAutoCreateRowSorter(true);
        t.setFillsViewportHeight(true);
        t.getColumnModel().getColumn(0).setMaxWidth(50);
        if (columnas.length == 6) t.getColumnModel().getColumn(2).setPreferredWidth(240);
        return t;
    }

    private JPanel panel(JTable tabla, JButton... botones) {
        JPanel p = new JPanel(new BorderLayout());
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JButton b : botones) acciones.add(b);
        p.add(acciones, BorderLayout.NORTH);
        p.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return p;
    }

    private JPanel formulario(Object... campos) {
        JPanel p = new JPanel(new GridLayout(0, 2, 5, 5));
        for (int i = 0; i < campos.length; i += 2) {
            p.add(new JLabel(campos[i].toString()));
            p.add((java.awt.Component) campos[i + 1]);
        }
        return p;
    }

    @FunctionalInterface private interface Accion { void ejecutar() throws Exception; }
    private JButton boton(String texto, Accion a) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> { try { a.ejecutar(); } catch (Exception ex) { error(ex); } });
        return b;
    }

    // Mantiene los datos capturados si el usuario comete un error.
    private boolean confirmar(String titulo, JPanel f, Accion a) {
        while (JOptionPane.showConfirmDialog(this, f, titulo, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try { a.ejecutar(); return true; } catch (Exception ex) { error(ex); }
        }
        return false;
    }

    private void error(Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE); }
    private Object celda(JTable t, int columna) {
        int fila = t.getSelectedRow();
        if (fila < 0) throw new IllegalArgumentException("Selecciona una fila de la tabla.");
        return t.getModel().getValueAt(t.convertRowIndexToModel(fila), columna);
    }
    private int id(JTable t) { return ((Number) celda(t, 0)).intValue(); }
    private String valor(JTable t, int c) { return celda(t, c).toString(); }
    private int anio(String s) {
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException ex) { throw new IllegalArgumentException("Escribe un año válido."); }
    }
    private long centavos(String s) {
        try {
            long n = new BigDecimal(s.trim()).movePointRight(2).longValueExact();
            if (n < 0) throw new ArithmeticException();
            return n;
        } catch (Exception ex) { throw new IllegalArgumentException("Escribe un precio válido, por ejemplo 450.00."); }
    }
    private String dinero(Object n) { return BigDecimal.valueOf(((Number)n).longValue(), 2).toPlainString(); }
    private record Opcion(int id, String texto) { @Override public String toString() { return texto; } }
    private JComboBox<Opcion> opciones(List<Object[]> filas) {
        JComboBox<Opcion> combo = new JComboBox<>();
        for (Object[] f : filas) combo.addItem(new Opcion(((Number) f[0]).intValue(), f[1].toString()));
        return combo;
    }
}
