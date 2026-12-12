package cl.duoc.ADO.dao;

import cl.duoc.ADO.conexion.ConexionBD;
import cl.duoc.ADO.model.FiguraAnime;
import cl.duoc.ADO.model.Manga;
import cl.duoc.ADO.model.Productos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductosDAOImpl implements ProductosDAO {

    private static final String SQL_SELECT_ALL =
            "SELECT p.IDENTIFICADOR, p.NOMBRE, p.ESTADO, e.NOMBRE AS EMPRESA_NOMBRE, " +
                    "       m.IDIOMA, m.TRADUCIDO, " +
                    "       f.TAMANIO, f.EDICION_LIMITADA " +
                    "FROM PRODUCTO p " +
                    "JOIN EMPRESA e ON p.EMPRESA_ASOCIADA = e.ID " +
                    "LEFT JOIN MANGA m ON p.IDENTIFICADOR = m.IDENTIFICADOR " +
                    "LEFT JOIN FIGURA_ANIME f ON p.IDENTIFICADOR = f.IDENTIFICADOR " +
                    "ORDER BY p.IDENTIFICADOR";

    private static final String SQL_BUSCAR_EMPRESA_ID =
            "SELECT ID FROM EMPRESA WHERE UPPER(NOMBRE) = UPPER(?)";

    private static final String SQL_BUSCAR_EMPRESA_PRODCUTO =
            "SELECT E.NOMBRE FROM EMPRESA E JOIN PRODUCTO P ON E.ID = P.EMPRESA_ASOCIADA WHERE P.IDENTIFICADOR = ?";

    private static final String SQL_PORCENTAJE_EMPRESA =
            "SELECT PORCENTAJE_PRECIO FROM EMPRESA WHERE UPPER(NOMBRE) = UPPER(?)";

    private static final String SQL_CANTIDAD_EMPRESA_ID =
            "SELECT COUNT(*) FROM PRODUCTO WHERE EMPRESA_ASOCIADA = ?";

    private static final String SQL_CANTIDAD_EMPRESA_NOMBRE =
            "SELECT COUNT(*) FROM PRODUCTO P JOIN EMPRESA E ON P.EMPRESA_ASOCIADA = E.ID WHERE E.NOMBRE = ?";

    private static final String SQL_CANTIDAD_PRODUCTO =
            "SELECT COUNT(*) FROM PRODUCTO P JOIN ";

    private static final String SQL_INSERT_PRODUCTO =
            "INSERT INTO PRODUCTO (IDENTIFICADOR, NOMBRE, ESTADO, EMPRESA_ASOCIADA) VALUES (?, ?, ?, ?)";

    private static final String SQL_INSERT_MANGA =
            "INSERT INTO MANGA (IDENTIFICADOR, IDIOMA, TRADUCIDO) VALUES (?, ?, ?)";

    private static final String SQL_INSERT_FIGURA =
            "INSERT INTO FIGURA_ANIME (IDENTIFICADOR, TAMANIO, EDICION_LIMITADA) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE_PORCENTAJE_MENOS =
            "UPDATE empresa SET PORCENTAJE_PRECIO = PORCENTAJE_PRECIO - 10 WHERE NOMBRE = ?;";

    private static final String SQL_UPDATE_PORCENTAJE_MAS =
            "UPDATE empresa SET PORCENTAJE_PRECIO = PORCENTAJE_PRECIO + 10 WHERE NOMBRE = ?;";

    private static final String SQL_UPDATE_PRODUCTO =
            "UPDATE PRODUCTO SET NOMBRE = ?, ESTADO = ?, EMPRESA_ASOCIADA = ? WHERE IDENTIFICADOR = ?";

    private static final String SQL_UPDATE_MANGA =
            "UPDATE MANGA SET IDIOMA = ?, TRADUCIDO = ? WHERE IDENTIFICADOR = ?";

    private static final String SQL_UPDATE_FIGURA =
            "UPDATE FIGURA_ANIME SET TAMANIO = ?, EDICION_LIMITADA = ? WHERE IDENTIFICADOR = ?";

    private static final String SQL_DELETE_MANGA =
            "DELETE FROM MANGA WHERE IDENTIFICADOR = ?";

    private static final String SQL_DELETE_FIGURA =
            "DELETE FROM FIGURA_ANIME WHERE IDENTIFICADOR = ?";

    private static final String SQL_DELETE_PRODUCTO =
            "DELETE FROM PRODUCTO WHERE IDENTIFICADOR = ?";

    @Override
    public List<Productos> obtenerTodos() throws PersistenciaException {
        List<Productos> lista = new ArrayList<>();

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String id = rs.getString("IDENTIFICADOR").trim();
                String nombre = rs.getString("NOMBRE");
                String estado = rs.getString("ESTADO");
                String empresa = rs.getString("EMPRESA_NOMBRE");

                Productos producto = null;

                if (rs.getString("IDIOMA") != null) {
                    String idioma = rs.getString("IDIOMA");
                    boolean traducido = rs.getBoolean("TRADUCIDO");

                    producto = new Manga(id, nombre, empresa, idioma, traducido);

                    double porcentaje = obtenerPorcentajeEmpresa(con, empresa);
                    ((Manga) producto).setPorcentajePrecio(porcentaje);

                } else if (rs.getObject("TAMANIO") != null) {
                    int tamanio = rs.getInt("TAMANIO");
                    boolean edicionLimitada = rs.getBoolean("EDICION_LIMITADA");
                    producto = new FiguraAnime(id, nombre, empresa, tamanio, edicionLimitada);
                }

                if (producto != null) {
                    producto.setEstado(estado);
                    lista.add(producto);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los productos: " + e.getMessage(), e);
        }

        return lista;
    }

    @Override
    public void insertar(Productos producto) throws PersistenciaException {
        try (Connection con = ConexionBD.conectar()) {
            con.setAutoCommit(false);

            try {
                int idEmpresa = obtenerIdEmpresa(con, producto.getEmpresa());

                int cantidadPorEmpresa = 0;
                cantidadPorEmpresa = cantidadProductoEmpresa(con, idEmpresa);

                if (cantidadPorEmpresa >= 5){
                    throw new PersistenciaException("Demasiados productos de esa empresa (max 5)");
                }


                int cantidadProducto = 0;

                if (producto instanceof Manga manga){
                    cantidadProducto = cantidadProducto(con, "MANGA");
                } else if(producto instanceof FiguraAnime figuraAnime) {
                    cantidadProducto = cantidadProducto(con, "FIGURA_ANIME");
                }

                if (cantidadProducto >= 10){
                    throw new PersistenciaException("Demasiados productos de ese tipo (max 10)");
                }


                try (PreparedStatement psProd = con.prepareStatement(SQL_INSERT_PRODUCTO)) {
                    psProd.setString(1, producto.getIdentificador());
                    psProd.setString(2, producto.getNombre());
                    psProd.setString(3, producto.getEstado());
                    psProd.setInt(4, idEmpresa);
                    psProd.executeUpdate();
                }

                if (producto instanceof Manga manga) {
                    try (PreparedStatement psManga = con.prepareStatement(SQL_INSERT_MANGA)) {
                        double porcentaje = obtenerPorcentajeEmpresa(con, producto.getEmpresa());
                        manga.setPorcentajePrecio(porcentaje);

                        psManga.setString(1, manga.getIdentificador());
                        psManga.setString(2, manga.getIdioma());
                        psManga.setBoolean(3, manga.isTraducido());
                        psManga.executeUpdate();
                    }
                } else if (producto instanceof FiguraAnime figura) {
                    try (PreparedStatement psFigura = con.prepareStatement(SQL_INSERT_FIGURA)) {
                        psFigura.setString(1, figura.getIdentificador());
                        psFigura.setInt(2, figura.getTamanio());
                        psFigura.setBoolean(3, figura.isEdicionLimitada());
                        psFigura.executeUpdate();
                    }
                }

                if (cantidadPorEmpresa == 2){
                    bajarPorcentaje(con, producto.getEmpresa());
                }

                con.commit();
            } catch (SQLException | PersistenciaException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Productos producto) throws PersistenciaException {
        try (Connection con = ConexionBD.conectar()) {
            con.setAutoCommit(false);

            try {
                int idEmpresa = obtenerIdEmpresa(con, producto.getEmpresa());

                try (PreparedStatement psProd = con.prepareStatement(SQL_UPDATE_PRODUCTO)) {
                    psProd.setString(1, producto.getNombre());
                    psProd.setString(2, producto.getEstado());
                    psProd.setInt(3, idEmpresa);
                    psProd.setString(4, producto.getIdentificador());
                    int filas = psProd.executeUpdate();
                    if (filas == 0) {
                        throw new PersistenciaException("No se encontró el producto con identificador: " + producto.getIdentificador());
                    }
                }

                if (producto instanceof Manga manga) {
                    try (PreparedStatement psManga = con.prepareStatement(SQL_UPDATE_MANGA)) {
                        psManga.setString(1, manga.getIdioma());
                        psManga.setBoolean(2, manga.isTraducido());
                        psManga.setString(3, manga.getIdentificador());
                        psManga.executeUpdate();
                    }
                } else if (producto instanceof FiguraAnime figura) {
                    try (PreparedStatement psFigura = con.prepareStatement(SQL_UPDATE_FIGURA)) {
                        psFigura.setInt(1, figura.getTamanio());
                        psFigura.setBoolean(2, figura.isEdicionLimitada());
                        psFigura.setString(3, figura.getIdentificador());
                        psFigura.executeUpdate();
                    }
                }

                con.commit();
            } catch (SQLException | PersistenciaException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String identificador) throws PersistenciaException {
        try (Connection con = ConexionBD.conectar()) {
            con.setAutoCommit(false);

            boolean bajada = false;


            int cantidadPorEmpresa = 0;

            String empresa = buscarEmpresaPorProducto(con, identificador);
            cantidadPorEmpresa = cantidadProductoEmpresa(con, empresa);

            bajada = cantidadPorEmpresa == 3;

            try {
                try (PreparedStatement psManga = con.prepareStatement(SQL_DELETE_MANGA)) {
                    psManga.setString(1, identificador);
                    psManga.executeUpdate();
                }

                try (PreparedStatement psFigura = con.prepareStatement(SQL_DELETE_FIGURA)) {
                    psFigura.setString(1, identificador);
                    psFigura.executeUpdate();
                }

                try (PreparedStatement psProd = con.prepareStatement(SQL_DELETE_PRODUCTO)) {
                    psProd.setString(1, identificador);
                    int filas = psProd.executeUpdate();
                    if (filas == 0) {
                        throw new PersistenciaException("No existe un producto con identificador: " + identificador);
                    }
                }

                if (bajada){
                    bajarPorcentaje(con, empresa);
                }

                con.commit();
            } catch (SQLException | PersistenciaException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el producto: " + e.getMessage(), e);
        }
    }

    private int obtenerIdEmpresa(Connection con, String nombreEmpresa) throws SQLException, PersistenciaException {
        try (PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_EMPRESA_ID)) {
            ps.setString(1, nombreEmpresa.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("ID");
                } else {
                    throw new PersistenciaException("La empresa '" + nombreEmpresa + "' no existe en la base de datos.");
                }
            }
        }
    }

    private double obtenerPorcentajeEmpresa(Connection con, String nombreEmpresa) throws SQLException, PersistenciaException{
        try (PreparedStatement ps = con.prepareStatement(SQL_PORCENTAJE_EMPRESA)) {
            ps.setString(1, nombreEmpresa.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double porcentaje = rs.getInt("PORCENTAJE_PRECIO");
                    porcentaje /= 100;
                    return porcentaje;
                } else {
                    throw new PersistenciaException("La empresa '" + nombreEmpresa + "' no existe en la base de datos.");
                }
            }
        }
    }

    private int cantidadProductoEmpresa(Connection con, int idEmpresa) throws SQLException, PersistenciaException{
        try (PreparedStatement ps = con.prepareStatement(SQL_CANTIDAD_EMPRESA_ID)) {
            ps.setInt(1, idEmpresa);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()){
                    return rs.getInt(1);
                } else {
                    throw new PersistenciaException("La empresa '" + idEmpresa + "' no existe en la base de datos.");
                }
            }
        }
    }

    private int cantidadProductoEmpresa(Connection con, String nombreEmpresa) throws SQLException, PersistenciaException{
        try (PreparedStatement ps = con.prepareStatement(SQL_CANTIDAD_EMPRESA_NOMBRE)) {
            ps.setString(1, nombreEmpresa);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()){
                    return rs.getInt(1);
                } else {
                    throw new PersistenciaException("La empresa '" + nombreEmpresa + "' no existe en la base de datos.");
                }
            }
        }
    }

    private int cantidadProducto(Connection con, String tipo) throws SQLException, PersistenciaException{
        String query = SQL_CANTIDAD_PRODUCTO + tipo +
                " X ON P.IDENTIFICADOR = X.IDENTIFICADOR " +
                "WHERE NOT P.ESTADO = 'DEVUELTO'";

        try (PreparedStatement ps = con.prepareStatement(query)) {
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()){
                    return rs.getInt(1);
                } else {
                    throw new PersistenciaException("El tipo '" + tipo + "' de productos no existe.");
                }
            }
        }
    }

    private void bajarPorcentaje(Connection con, String nombreEmpresa) throws SQLException{
        try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_PORCENTAJE_MENOS)) {
            ps.setString(1, nombreEmpresa);
            ps.executeUpdate();
        }
    }

    private void devolverPorcentaje(Connection con, String nombreEmpresa) throws SQLException{
        try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_PORCENTAJE_MAS)) {
            ps.setString(1, nombreEmpresa);
            ps.executeUpdate();
        }
    }

    private String buscarEmpresaPorProducto (Connection con, String identificador) throws SQLException, PersistenciaException{
        try (PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_EMPRESA_PRODCUTO)) {
            ps.setString(1, identificador);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()){
                    return rs.getString(1);
                } else {
                    throw new PersistenciaException("El producto '" + identificador + "' no existe en la base de datos.");
                }
            }
        }
    }
}
