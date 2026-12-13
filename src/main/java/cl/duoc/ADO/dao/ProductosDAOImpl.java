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


/** Implementación de la interfaz ProductosDAO
 * Se utiliza para acceder a la base de datos y realizar operaciones CRUD sobre los productos.
 */
public class ProductosDAOImpl implements ProductosDAO {

    /* LISTA DE CONSULTAS UTILIZADAS EN EL DAO */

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
            "UPDATE PRODUCTO SET NOMBRE = ?, EMPRESA_ASOCIADA = ? WHERE IDENTIFICADOR = ?";

    private static final String SQL_UPDATE_ESTADO =
            "UPDATE PRODUCTO SET ESTADO = ? WHERE IDENTIFICADOR = ?";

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


    /** Obtiene todos los productos almacenados en la base de datos.
     * @return Lista de productos.
     * @throws PersistenciaException Si ocurre un error al acceder a la base de datos.
     */
    @Override
    public List<Productos> obtenerTodos() throws PersistenciaException {
        List<Productos> lista = new ArrayList<>();

        //Conexion a la base de datos
        try (Connection con = ConexionBD.conectar();

             //Se usa el query preparado antes en un PreparedStatement
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            //Bucle que recorre el ResultSet de la consulta Select
            while (rs.next()) {
                //Se obtienen los datos de cada producto
                String id = rs.getString("IDENTIFICADOR").trim();
                String nombre = rs.getString("NOMBRE");
                String estado = rs.getString("ESTADO");
                String empresa = rs.getString("EMPRESA_NOMBRE");

                Productos producto = null;

                //Se verifica si el producto es un Manga o una FiguraAnime por sus variables específicas (IDIOMA para Manga y TAMANIO para FiguraAnime)
                if (rs.getString("IDIOMA") != null) {
                    String idioma = rs.getString("IDIOMA");
                    boolean traducido = rs.getBoolean("TRADUCIDO");

                    //Se crea el manga
                    producto = new Manga(id, nombre, empresa, idioma, traducido);

                    //Se obtiene el porcentaje de la empresa y se establece en el manga
                    double porcentaje = obtenerPorcentajeEmpresa(con, empresa);
                    ((Manga) producto).setPorcentajePrecio(porcentaje);

                } else if (rs.getObject("TAMANIO") != null) {
                    int tamanio = rs.getInt("TAMANIO");
                    boolean edicionLimitada = rs.getBoolean("EDICION_LIMITADA");

                    //Se crea la figura anime
                    producto = new FiguraAnime(id, nombre, empresa, tamanio, edicionLimitada);
                }

                if (producto != null) {
                    //Si el producto se creo correctamente, se establece su estado y se agrega a la lista
                    producto.setEstado(estado);
                    lista.add(producto);
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los productos: " + e.getMessage(), e);
        }

        return lista;
    }


    /** Inserta un nuevo producto en la base de datos
     * @param producto Producto a insertar
     * @throws PersistenciaException Si ocurre un error al acceder a la base de datos o
     */
    @Override
    public void insertar(Productos producto) throws PersistenciaException {

        // Conexión a la base de datos y manejo de transacciones
        try (Connection con = ConexionBD.conectar()) {
            con.setAutoCommit(false);

            try {
                // Obtener el ID de la empresa asociada al producto
                int idEmpresa = obtenerIdEmpresa(con, producto.getEmpresa());

                // Validar la cantidad de productos de la empresa
                int cantidadPorEmpresa = 0;
                cantidadPorEmpresa = cantidadProductoEmpresa(con, idEmpresa);

                // Si hay más de 5 productos de la misma empresa, lanzar excepción
                if (cantidadPorEmpresa >= 5){
                    throw new PersistenciaException("Demasiados productos de esa empresa (max 5)");
                }

                // Mismo proceso para validar la cantidad de productos del mismo tipo (Manga o FiguraAnime)
                int cantidadProducto = 0;

                // Se determina el tipo de producto y se obtiene la cantidad correspondiente
                if (producto instanceof Manga manga){
                    cantidadProducto = cantidadProducto(con, "MANGA");
                } else if(producto instanceof FiguraAnime figuraAnime) {
                    cantidadProducto = cantidadProducto(con, "FIGURA_ANIME");
                }

                // Si hay más de 10 productos del mismo tipo, lanzar excepción
                if (cantidadProducto >= 10){
                    throw new PersistenciaException("Demasiados productos de ese tipo (max 10)");
                }


                // Insertar el producto en la tabla PRODUCTO
                try (PreparedStatement psProd = con.prepareStatement(SQL_INSERT_PRODUCTO)) {
                    psProd.setString(1, producto.getIdentificador());
                    psProd.setString(2, producto.getNombre());
                    psProd.setString(3, producto.getEstado());
                    psProd.setInt(4, idEmpresa);
                    psProd.executeUpdate();
                }

                // Insertar el producto en la tabla correspondiente según su tipo
                if (producto instanceof Manga manga) {
                    try (PreparedStatement psManga = con.prepareStatement(SQL_INSERT_MANGA)) {

                        // Se obtiene el porcentaje de la empresa y se establece en el manga
                        double porcentaje = obtenerPorcentajeEmpresa(con, producto.getEmpresa());
                        manga.setPorcentajePrecio(porcentaje);

                        // Se insertan los datos específicos del manga
                        psManga.setString(1, manga.getIdentificador());
                        psManga.setString(2, manga.getIdioma());
                        psManga.setBoolean(3, manga.isTraducido());
                        psManga.executeUpdate();
                    }
                } else if (producto instanceof FiguraAnime figura) {
                    try (PreparedStatement psFigura = con.prepareStatement(SQL_INSERT_FIGURA)) {

                        // Se insertan los datos específicos de la figura anime
                        psFigura.setString(1, figura.getIdentificador());
                        psFigura.setInt(2, figura.getTamanio());
                        psFigura.setBoolean(3, figura.isEdicionLimitada());
                        psFigura.executeUpdate();
                    }
                }

                // Si la cantidad de productos de la empresa es 2, se baja el porcentaje de precio segun requerimiento
                if (cantidadPorEmpresa == 2){
                    bajarPorcentaje(con, producto.getEmpresa());
                }

                // Commit de la transacción si todo fue exitoso
                con.commit();

            } catch (SQLException | PersistenciaException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el producto: " + e.getMessage(), e);
        }
    }


    /** Actualizar un producto existente 
     * @param producto Producto a actualizar
     * @throws PersistenciaException Si ocurre un error en el proceso
    */
    @Override
    public void actualizar(Productos producto) throws PersistenciaException {
        try (Connection con = ConexionBD.conectar()) {
            con.setAutoCommit(false);

            try {
                // Obtener el ID de la empresa asociada al producto
                int idEmpresa = obtenerIdEmpresa(con, producto.getEmpresa());


                // Validar la cantidad de productos de la empresa
                int cantidadPorEmpresa = 0;
                cantidadPorEmpresa = cantidadProductoEmpresa(con, idEmpresa);

                // Si hay más de 5 productos de la misma empresa, lanzar excepción
                if (cantidadPorEmpresa >= 5){
                    throw new PersistenciaException("Demasiados productos de esa empresa (max 5)");
                }

                // Mismo proceso para validar la cantidad de productos del mismo tipo (Manga o FiguraAnime)
                int cantidadProducto = 0;

                // Se determina el tipo de producto y se obtiene la cantidad correspondiente
                if (producto instanceof Manga manga){
                    cantidadProducto = cantidadProducto(con, "MANGA");
                } else if(producto instanceof FiguraAnime figuraAnime) {
                    cantidadProducto = cantidadProducto(con, "FIGURA_ANIME");
                }

                // Si hay más de 10 productos del mismo tipo, lanzar excepción
                if (cantidadProducto >= 10){
                    throw new PersistenciaException("Demasiados productos de ese tipo (max 10)");
                }


                try (PreparedStatement psProd = con.prepareStatement(SQL_UPDATE_PRODUCTO)) {
                    // Actualizar los datos generales del producto
                    psProd.setString(1, producto.getNombre());
                    psProd.setInt(2, idEmpresa);

                    psProd.setString(3, producto.getIdentificador());

                    int filas = psProd.executeUpdate();
                    
                    if (filas == 0) {
                        throw new PersistenciaException("No se encontró el producto con identificador: " + producto.getIdentificador());
                    }
                }

                if (producto instanceof Manga manga) {
                    // Actualizar los datos específicos del manga
                    try (PreparedStatement psManga = con.prepareStatement(SQL_UPDATE_MANGA)) {
                        psManga.setString(1, manga.getIdioma());
                        psManga.setBoolean(2, manga.isTraducido());
                        psManga.setString(3, manga.getIdentificador());
                        psManga.executeUpdate();
                    }
                } else if (producto instanceof FiguraAnime figura) {
                    // Actualizar los datos específicos de la figura anime
                    try (PreparedStatement psFigura = con.prepareStatement(SQL_UPDATE_FIGURA)) {
                        psFigura.setInt(1, figura.getTamanio());
                        psFigura.setBoolean(2, figura.isEdicionLimitada());
                        psFigura.setString(3, figura.getIdentificador());
                        psFigura.executeUpdate();
                    }
                }


                // Si la cantidad de productos de la empresa es 2, se baja el porcentaje de precio segun requerimiento
                if (cantidadPorEmpresa == 2){
                    bajarPorcentaje(con, producto.getEmpresa());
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


    /** Elimina un producto por su identificador 
     * @param identificador Identificador del producto a eliminar
     * @throws PersistenciaException Si ocurre un error en el proceso
    */
    @Override
    public void eliminar(String identificador) throws PersistenciaException {
        
        // Conexión a la base de datos y manejo de transacciones
        try (Connection con = ConexionBD.conectar()) {
            con.setAutoCommit(false);

            boolean bajada = false;


            int cantidadPorEmpresa = 0;

            // Se obtiene la empresa asociada al producto y la cantidad de productos de esa empresa
            String empresa = buscarEmpresaPorProducto(con, identificador);
            cantidadPorEmpresa = cantidadProductoEmpresa(con, empresa);

            // Si la cantidad de productos de la empresa es 3, se indica que se debe bajar el porcentaje de precio al final del proceso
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
                    // Si no hubieron problemas, se baja el porcentaje de precio de la empresa asociada al producto eliminado
                    devolverPorcentaje(con, empresa);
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


    /** Obtiene el ID de una empresa por su nombre 
     * @param con Conexión a la base de datos
     * @param nombreEmpresa Nombre de la empresa
     * @return ID de la empresa
     * @throws SQLException Si ocurre un error al ejecutar la consulta
     * @throws PersistenciaException Si ocurre un error en el proceso
    */
    private int obtenerIdEmpresa(Connection con, String nombreEmpresa) throws SQLException, PersistenciaException {

        // Se prepara la consulta para obtener el ID de la empresa por su nombre
        try (PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_EMPRESA_ID)) {
            ps.setString(1, nombreEmpresa.trim());

            // Se ejecuta la consulta y se obtiene el resultado
            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("ID");
                } else {
                    throw new PersistenciaException("La empresa '" + nombreEmpresa + "' no existe en la base de datos.");
                }
            }
        }
    }


    /** Obtiene el porcentaje de precio de una empresa por su nombre
     * @param con Conexión a la base de datos
     * @param nombreEmpresa Nombre de la empresa
     * @return Porcentaje de precio de la empresa
     * @throws SQLException Si ocurre un error al ejecutar la consulta
     * @throws PersistenciaException Si ocurre un error en el proceso
     */
    private double obtenerPorcentajeEmpresa(Connection con, String nombreEmpresa) throws SQLException, PersistenciaException{

        // Se prepara la consulta para obtener el porcentaje de precio de la empresa por su nombre
        try (PreparedStatement ps = con.prepareStatement(SQL_PORCENTAJE_EMPRESA)) {
            ps.setString(1, nombreEmpresa.trim());

            // Se ejecuta la consulta y se obtiene el resultado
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


    /** Obtiene la cantidad de productos de una empresa por su ID
     * @param con Conexión a la base de datos
     * @param idEmpresa ID de la empresa
     * @return Cantidad de productos de la empresa
     * @throws SQLException Si ocurre un error al ejecutar la consulta
     * @throws PersistenciaException Si ocurre un error en el proceso
     */
    private int cantidadProductoEmpresa(Connection con, int idEmpresa) throws SQLException, PersistenciaException{
        
        // Se prepara la consulta para obtener la cantidad de productos de la empresa por su ID
        try (PreparedStatement ps = con.prepareStatement(SQL_CANTIDAD_EMPRESA_ID)) {
            ps.setInt(1, idEmpresa);

            // Se ejecuta la consulta y se obtiene el resultado
            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()){
                    return rs.getInt(1);
                } else {
                    throw new PersistenciaException("La empresa '" + idEmpresa + "' no existe en la base de datos.");
                }
            }
        }
    }


    /** Obtiene la cantidad de productos de una empresa por su nombre
     * @param con Conexión a la base de datos
     * @param nombreEmpresa Nombre de la empresa
     * @return Cantidad de productos de la empresa
     * @throws SQLException Si ocurre un error al ejecutar la consulta
     * @throws PersistenciaException Si ocurre un error en el proceso
     */
    private int cantidadProductoEmpresa(Connection con, String nombreEmpresa) throws SQLException, PersistenciaException{

        // Se prepara la consulta para obtener la cantidad de productos de la empresa por su nombre
        try (PreparedStatement ps = con.prepareStatement(SQL_CANTIDAD_EMPRESA_NOMBRE)) {

            ps.setString(1, nombreEmpresa);
            
            // Se ejecuta la consulta y se obtiene el resultado
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()){
                    return rs.getInt(1);
                } else {
                    throw new PersistenciaException("La empresa '" + nombreEmpresa + "' no existe en la base de datos.");
                }
            }
        }
    }


    /** Obtiene la cantidad de productos de un tipo específico (Manga o FiguraAnime)
     * @param con
     * @param tipo
     * @return
     * @throws SQLException
     * @throws PersistenciaException
     */
    private int cantidadProducto(Connection con, String tipo) throws SQLException, PersistenciaException{
        // El query complejo se crea aqui, haciendo un JOIN con la tabla correspondiente (MANGA o FIGURA_ANIME) y filtrando por el tipo de producto
        // Tampoco se cuentan los productos en su ultimo estado
        String query = SQL_CANTIDAD_PRODUCTO + tipo +
                " X ON P.IDENTIFICADOR = X.IDENTIFICADOR " +
                "WHERE NOT P.ESTADO = 'DEVUELTO'";

        // Se prepara la consulta para obtener la cantidad de productos del tipo especificado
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


    /** Baja el porcentaje de descuento de una empresa en 10%
     * @param con Conexión a la base de datos
     * @param nombreEmpresa Nombre de la empresa
     * @throws SQLException Si ocurre un error al ejecutar la consulta
     */
    private void bajarPorcentaje(Connection con, String nombreEmpresa) throws SQLException{
        try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_PORCENTAJE_MENOS)) {
            ps.setString(1, nombreEmpresa);
            ps.executeUpdate();
        }
    }


    /** Devuelve el descuento (aumentando en 10%) el porcentaje de aumento de la empresa 
     * @param con Conexión a la base de datos
     * @param nombreEmpresa Nombre de la empresa
     * @throws SQLException Si ocurre un error al ejecutar la consulta
    */
    private void devolverPorcentaje(Connection con, String nombreEmpresa) throws SQLException{
        try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_PORCENTAJE_MAS)) {
            ps.setString(1, nombreEmpresa);
            ps.executeUpdate();
        }
    }


    /** Busca la empresa asociada a un producto por su identificador
     * @param con
     * @param identificador
     * @return
     * @throws SQLException
     * @throws PersistenciaException
     */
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


    /** Cambia el estado de un producto 
     * @param producto Producto cuyo estado se desea cambiar
     * @throws SQLException Si ocurre un error al ejecutar la consulta
     * @throws PersistenciaException Si ocurre un error de persistencia
    */
    @Override
    public void cambioEstado(Productos producto) throws SQLException, PersistenciaException{

        // Se establece la conexión a la base de datos y se prepara la consulta para actualizar el estado del producto
        try (Connection con = ConexionBD.conectar()) {

            try (PreparedStatement psProd = con.prepareStatement(SQL_UPDATE_ESTADO)) {

                // Se agregan los parámetros a la consulta preparada y se ejecuta la actualización
                psProd.setString(1, producto.getEstado());

                psProd.setString(2, producto.getIdentificador());

                int filas = psProd.executeUpdate();

                if (filas == 0) {
                    throw new PersistenciaException("No se encontró el producto con identificador: " + producto.getIdentificador());
                }
            }
        }
    }

}
