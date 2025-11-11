package accesodatos;

import datos.ConexionDB;
import logicaNegocio.Jugador;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la gestión de Jugadores en la base de datos
 */
public class JugadorDAO {
    
    private Connection conexion;
    
    public JugadorDAO() {
        this.conexion = ConexionDB.getInstancia().getConexion();
    }
    
    /**
     * Inserta un nuevo jugador en la base de datos
     */
    public int insertarJugador(Jugador jugador) {
        String sql = "INSERT INTO Jugadores (id_jugador, nombre, fecha_registro) " +
                     "VALUES (seq_jugador.NEXTVAL, ?, SYSDATE)";
        
        try (PreparedStatement stmt = conexion.prepareStatement(sql, 
                new String[]{"id_jugador"})) {
            
            stmt.setString(1, jugador.getNombre());
            stmt.executeUpdate();
            
            // Obtener el ID generado
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    jugador.setIdJugador(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar jugador: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }
    
    /**
     * Busca un jugador por su nombre
     */
    public Jugador buscarPorNombre(String nombre) {
        String sql = "SELECT * FROM Jugadores WHERE nombre = ?";
        
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setString(1, nombre);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Jugador jugador = new Jugador();
                    jugador.setIdJugador(rs.getInt("id_jugador"));
                    jugador.setNombre(rs.getString("nombre"));
                    jugador.setFechaRegistro(rs.getDate("fecha_registro"));
                    return jugador;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar jugador: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Obtiene o crea un jugador
     */
    public Jugador obtenerOCrearJugador(String nombre) {
        Jugador jugador = buscarPorNombre(nombre);
        
        if (jugador == null) {
            jugador = new Jugador();
            jugador.setNombre(nombre);
            insertarJugador(jugador);
        }
        
        return jugador;
    }
    
    /**
     * Lista todos los jugadores
     */
    public List<Jugador> listarTodos() {
        List<Jugador> jugadores = new ArrayList<>();
        String sql = "SELECT * FROM Jugadores ORDER BY nombre";
        
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Jugador jugador = new Jugador();
                jugador.setIdJugador(rs.getInt("id_jugador"));
                jugador.setNombre(rs.getString("nombre"));
                jugador.setFechaRegistro(rs.getDate("fecha_registro"));
                jugadores.add(jugador);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar jugadores: " + e.getMessage());
        }
        
        return jugadores;
    }
}