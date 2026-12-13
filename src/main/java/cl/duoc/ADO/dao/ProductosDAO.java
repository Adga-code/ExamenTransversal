package cl.duoc.ADO.dao;

import cl.duoc.ADO.model.Productos;

import java.sql.SQLException;
import java.util.List;

/**
 * Interfaz que define las operaciones de acceso a datos para los productos.
 */
public interface ProductosDAO {

    /**
     * @return todos los instrumentos almacenados, cada una como objeto de su tipo
     *         (Guitarra o Teclado), con todos sus datos y su identificador.
     */
    List<Productos> obtenerTodos() throws PersistenciaException;

    /**
     * Guarda un instrumento nuevo con todos sus datos, incluidos los propios de su tipo.
     * El identificador lo genera la base de datos.
     */
    void insertar(Productos productos) throws PersistenciaException;

    /**
     * Modifica todos los datos de el instrumento que tiene el mismo identificador,
     * incluidos los propios de su tipo.
     */
    void actualizar(Productos productos) throws PersistenciaException;

    /**
     * Elimina el instrumento con el identificador indicado.
     */
    void eliminar(String identificador) throws PersistenciaException;


    void cambioEstado(Productos seleccionado) throws SQLException, PersistenciaException;
}
