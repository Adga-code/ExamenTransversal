package cl.duoc.ADO.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza las tres modalidades de conexión JDBC.
 * Solo cambia MODO y los datos de la opción que utilizarás.
 * Las contraseñas escritas aquí se permiten exclusivamente en este laboratorio.
 */
public class ConexionBD {

    private static final String USUARIO = "ANIMEDONDEOMAR";
    private static final String CLAVE = "adminadmin";

    private static final String SERVIDOR = "localhost";
    private static final String PUERTO = "1521";
    private static final String SERVICIO = "xepdb1";

    public static Connection conectar() throws SQLException{
        String url = "jdbc:oracle:thin:@//" + SERVIDOR + ":" + PUERTO + "/" + SERVICIO;
        return DriverManager.getConnection(url, USUARIO, CLAVE);
    }   
}
