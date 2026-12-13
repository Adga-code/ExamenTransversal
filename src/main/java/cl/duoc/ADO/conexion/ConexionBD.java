package cl.duoc.ADO.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza las tres modalidades de conexión JDBC.
 * Solo cambia MODO y los datos de la opción que utilizarás.
 * Las contraseñas escritas aquí se permiten exclusivamente en este laboratorio.
 */
public class ConexionBD {

    // Usuario de la base de datos. 
    private static final String USUARIO = "root";
    // Contraseña del usuario de la base de datos.
    private static final String CLAVE = "root";

    // Datos de conexión a la base de datos MySQL
    private static final String SERVIDOR = "localhost";
    private static final String PUERTO = "3306";
    private static final String SERVICIO = "animedondeomar";

    /* Funcion guardada por si se quiere cambiar a Oracle
    public static Connection conectar() throws SQLException{
        String url = "jdbc:oracle:thin:@//" + SERVIDOR + ":" + PUERTO + "/" + SERVICIO;
        return DriverManager.getConnection(url, USUARIO, CLAVE);
    }
*/


    public static Connection conectar() throws SQLException {
        String url = "jdbc:mysql://" + SERVIDOR + ":" + PUERTO + "/" + SERVICIO;

        return DriverManager.getConnection(url, USUARIO, "pivor30");
    }
}

