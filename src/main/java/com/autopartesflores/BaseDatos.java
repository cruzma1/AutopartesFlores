package com.autopartesflores;

import java.nio.file.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Consultas y reglas de persistencia del sistema local. */
public class BaseDatos {
    private final Path archivo;
    public BaseDatos(Path archivo) { this.archivo = archivo.toAbsolutePath(); }
    public static Path rutaPredeterminada() { return Path.of(System.getProperty("user.home"), "AutopartesFloresDatos", "autopartes.db"); }
    public Path ruta() { return archivo; }

    private Connection conectar() throws SQLException {
        Connection c = DriverManager.getConnection("jdbc:sqlite:" + archivo);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys=ON");
            s.execute("PRAGMA busy_timeout=5000");
        } catch (SQLException ex) { c.close(); throw ex; }
        return c;
    }

    public void inicializar() throws Exception {
        Files.createDirectories(archivo.getParent());
        Class.forName("org.sqlite.JDBC");
        try (Connection c = conectar(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS administrador (id INTEGER PRIMARY KEY CHECK(id=1), hash TEXT NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS vehiculos (id INTEGER PRIMARY KEY AUTOINCREMENT, marca TEXT NOT NULL, modelo TEXT NOT NULL, anio INTEGER NOT NULL CHECK(anio>=1886), color TEXT NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS catalogo (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT NOT NULL COLLATE NOCASE UNIQUE, activo INTEGER NOT NULL DEFAULT 1 CHECK(activo IN (0,1)))");
            s.execute("CREATE TABLE IF NOT EXISTS piezas (id INTEGER PRIMARY KEY AUTOINCREMENT, vehiculo_id INTEGER NOT NULL REFERENCES vehiculos(id), tipo_id INTEGER NOT NULL REFERENCES catalogo(id), descripcion TEXT NOT NULL, precio_centavos INTEGER NOT NULL CHECK(precio_centavos>=0), estado TEXT NOT NULL DEFAULT 'Disponible' CHECK(estado IN ('Disponible','Vendida')))");
            s.execute("CREATE TABLE IF NOT EXISTS ventas (id INTEGER PRIMARY KEY AUTOINCREMENT, pieza_id INTEGER NOT NULL UNIQUE REFERENCES piezas(id), fecha TEXT NOT NULL, precio_centavos INTEGER NOT NULL CHECK(precio_centavos>=0))");
            s.execute("CREATE TABLE IF NOT EXISTS configuracion (clave TEXT PRIMARY KEY)");
            c.setAutoCommit(false);
            try {
                try (ResultSet r = s.executeQuery("SELECT 1 FROM configuracion WHERE clave='catalogo_inicial'")) {
                    if (r.next()) { c.commit(); return; }
                }
                try (PreparedStatement p = c.prepareStatement("INSERT OR IGNORE INTO catalogo(nombre) VALUES(?)")) {
                    for (String tipo : new String[]{"Estéreo", "Retrovisor izquierdo", "Retrovisor derecho", "Asiento delantero izquierdo", "Asiento delantero derecho", "Asiento trasero", "Bocina", "Faro izquierdo", "Faro derecho", "Calavera izquierda", "Calavera derecha", "Cristal delantero", "Cristal trasero", "Cristal lateral", "Puerta", "Cofre", "Defensa", "Motor", "Transmisión", "Rin", "Alternador", "Radiador"}) { p.setString(1,tipo); p.addBatch(); }
                    p.executeBatch();
                }
                s.executeUpdate("INSERT INTO configuracion(clave) VALUES('catalogo_inicial')");
                c.commit();
            } catch (SQLException ex) { c.rollback(); throw ex; }
        }
    }
    private void ejecutar(String sql, Object... args) throws SQLException {
        try (Connection c = conectar(); PreparedStatement p = c.prepareStatement(sql)) { preparar(p,args); p.executeUpdate(); }
    }
    private static void preparar(PreparedStatement p, Object[] args) throws SQLException { for (int i=0;i<args.length;i++) p.setObject(i+1,args[i]); }
    public List<Object[]> consultar(String sql, Object... args) throws SQLException {
        List<Object[]> filas = new ArrayList<>();
        try (Connection c = conectar(); PreparedStatement p = c.prepareStatement(sql)) {
            preparar(p,args);
            try (ResultSet r = p.executeQuery()) {
                int n = r.getMetaData().getColumnCount();
                while(r.next()) { Object[] fila = new Object[n]; for(int i=0;i<n;i++) fila[i]=r.getObject(i+1); filas.add(fila); }
            }
        }
        return filas;
    }
    public boolean existeAdmin() throws SQLException { return !consultar("SELECT id FROM administrador").isEmpty(); }
    public void crearAdmin(char[] clave) throws SQLException { ejecutar("INSERT INTO administrador(id,hash) VALUES(1,?)", Seguridad.crearHash(clave)); }
    public boolean autenticar(String usuario, char[] clave) throws SQLException {
        List<Object[]> filas=consultar("SELECT hash FROM administrador WHERE id=1");
        return "admin".equals(usuario) && !filas.isEmpty() && Seguridad.verificar(clave, filas.get(0)[0].toString());
    }
    private static String obligatorio(String texto) { if(texto==null || texto.isBlank()) throw new IllegalArgumentException("Completa los campos obligatorios."); return texto.trim(); }
    public void guardarVehiculo(Integer id, String marca, String modelo, int anio, String color) throws SQLException {
        marca=obligatorio(marca); modelo=obligatorio(modelo); color=obligatorio(color);
        if(anio<1886 || anio>LocalDate.now().getYear()+1) throw new IllegalArgumentException("Año de vehículo inválido.");
        if(id==null) ejecutar("INSERT INTO vehiculos(marca,modelo,anio,color) VALUES(?,?,?,?)",marca,modelo,anio,color);
        else ejecutar("UPDATE vehiculos SET marca=?,modelo=?,anio=?,color=? WHERE id=?",marca,modelo,anio,color,id);
    }
    public void guardarTipo(Integer id, String nombre, boolean activo) throws SQLException {
        nombre=obligatorio(nombre);
        if(id==null) ejecutar("INSERT INTO catalogo(nombre,activo) VALUES(?,?)",nombre,activo?1:0);
        else ejecutar("UPDATE catalogo SET nombre=?,activo=? WHERE id=?",nombre,activo?1:0,id);
    }
    public void agregarPieza(int vehiculo, int tipo, String descripcion, long precio) throws SQLException {
        if(precio<0) throw new IllegalArgumentException("El precio no puede ser negativo.");
        try(Connection c=conectar(); PreparedStatement p=c.prepareStatement("INSERT INTO piezas(vehiculo_id,tipo_id,descripcion,precio_centavos) SELECT ?,id,?,? FROM catalogo WHERE id=? AND activo=1")) {
            preparar(p,new Object[]{vehiculo,descripcion.trim(),precio,tipo});
            if(p.executeUpdate()!=1) throw new IllegalArgumentException("Selecciona un tipo activo del catálogo.");
        }
    }
    public void editarPieza(int id, String descripcion, long precio) throws SQLException {
        if(precio<0) throw new IllegalArgumentException("Precio inválido.");
        try(Connection c=conectar(); PreparedStatement p=c.prepareStatement("UPDATE piezas SET descripcion=?,precio_centavos=? WHERE id=? AND estado='Disponible'")) {
            preparar(p,new Object[]{descripcion.trim(),precio,id});
            if(p.executeUpdate()!=1) throw new IllegalArgumentException("Solo se pueden editar piezas disponibles.");
        }
    }
    /** Una venta y su cambio de estado se confirman juntos, o se deshacen juntos. */
    public void vender(int pieza, LocalDate fecha, long precio) throws SQLException {
        if(fecha==null || fecha.isAfter(LocalDate.now()) || precio<0) throw new IllegalArgumentException("Fecha o precio inválido.");
        try(Connection c=conectar()) {
            c.setAutoCommit(false);
            try(PreparedStatement estado=c.prepareStatement("UPDATE piezas SET estado='Vendida' WHERE id=? AND estado='Disponible'"); PreparedStatement venta=c.prepareStatement("INSERT INTO ventas(pieza_id,fecha,precio_centavos) VALUES(?,?,?)")) {
                estado.setInt(1,pieza);
                if(estado.executeUpdate()!=1) throw new IllegalArgumentException("La pieza ya no está disponible.");
                preparar(venta,new Object[]{pieza,fecha.toString(),precio}); venta.executeUpdate(); c.commit();
            } catch(SQLException | RuntimeException ex) { c.rollback(); throw ex; }
        }
    }
    public List<Object[]> piezas(String tipo,String marca,String modelo,String anio,String estado,Integer vehiculo) throws SQLException {
        return consultar("""
            SELECT p.id,c.nombre,v.marca,v.modelo,v.anio,v.color,p.descripcion,p.precio_centavos,p.estado,v.id
            FROM piezas p JOIN catalogo c ON c.id=p.tipo_id JOIN vehiculos v ON v.id=p.vehiculo_id
            WHERE instr(lower(c.nombre),lower(?))>0 AND instr(lower(v.marca),lower(?))>0
              AND instr(lower(v.modelo),lower(?))>0 AND (?='' OR CAST(v.anio AS TEXT)=?)
              AND (?='' OR p.estado=?) AND (? IS NULL OR v.id=?) ORDER BY p.id DESC
            """,tipo.trim(),marca.trim(),modelo.trim(),anio.trim(),anio.trim(),estado,estado,vehiculo,vehiculo);
    }
}
