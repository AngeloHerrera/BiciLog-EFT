package cl.duoc.bicilog.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/bicilog?useSSL=false&serverTimezone=America/Santiago";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void cerrar(Connection cn) {
        if (cn != null) {
            try {
                if (!cn.isClosed()) {
                    cn.close();
                }
            } catch (SQLException ignored) {
            }
        }
    }
}
