package cl.duoc.ADO.dao;

import cl.duoc.ADO.model.Productos;

import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana.
 * <p>
 * Si una operación no puede completarse, debe lanzar PersistenciaException con un
 * mensaje que indique qué operación falló; la ventana muestra ese mensaje en el
 * área de mensajes.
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
}
