package cl.duoc.armonia.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza las tres modalidades de conexión JDBC.
 * Solo cambia MODO y los datos de la opción que utilizarás.
 * Las contraseñas escritas aquí se permiten exclusivamente en este laboratorio.
 */
public class ConexionBD {

    private static final String USUARIO = "ADMIN";
    private static final String CLAVE = "12Enero2007+";
    private static final String SERVICIO = "egcrf0hag5wv8ob9_low";
    private static final String WALLET ="C:\\Users\\Gamers\\Desktop\\APP_PROGRMAR\\POO\\EV3_Armonia_Proyecto_Base\\Armonia_EP3_Base\\Wallet_EGCRF0HAG5WV8OB9";

    public static Connection conectar() throws SQLException{
        System.setProperty("oracle.net.tns_admin", WALLET);
        String url = "jdbc:oracle:thin:@" + SERVICIO;
        return DriverManager.getConnection(url, USUARIO, CLAVE);
    }
}
