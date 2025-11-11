package datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Patrón Singleton para manejar la conexión a la base de datos Oracle
 * Singleton asegura una única instancia de conexión,
 * evitando múltiples conexiones innecesarias y gestionando recursos eficientemente
 */
public class ConexionDB {
    
    private static ConexionDB instancia;
    private Connection conexion;
    
    // Configuración de la base de datos
    private static final String URL = "jdbc:oracle:thin:@//localhost:1521/xepdb1";
    private static final String USUARIO = "DAMAS_APP";
    private static final String PASSWORD = "AppPass2025";
    
    // Constructor privado (característica del Singleton)
    private ConexionDB() {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            this.conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            System.out.println("Conexión a Oracle establecida exitosamente");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver de Oracle no encontrado: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Error al conectar con Oracle: " + e.getMessage());
        }
    }
    
    /**
     * Método para obtener la única instancia de ConexionDB
     * Thread-safe usando sincronización
     */
    public static synchronized ConexionDB getInstancia() {
        if (instancia == null || !isConexionValida()) {
            instancia = new ConexionDB();
        }
        return instancia;
    }
    
    /**
     * Obtiene la conexión activa
     */
    public Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener conexión: " + e.getMessage());
        }
        return conexion;
    }
    
    /**
     * Verifica si la conexión es válida
     */
    private static boolean isConexionValida() {
        try {
            return instancia != null && 
                   instancia.conexion != null && 
                   !instancia.conexion.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Cierra la conexión
     */
    public void cerrarConexion() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                System.out.println("Conexión cerrada correctamente");
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar conexión: " + e.getMessage());
        }
    }
}