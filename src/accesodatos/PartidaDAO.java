package accesodatos;

import datos.ConexionDB;
import logicaNegocio.Jugador;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import logicaNegocio.Partida;

/**
 * DAO para la gestión de Partidas en la base de datos
 */
public class PartidaDAO {
    
    private Connection conexion;
    
    public PartidaDAO() {
        this.conexion = ConexionDB.getInstancia().getConexion();
    }
    
    /**
     * Inserta una nueva partida
     */
    public int insertarPartida(Partida partida) {
        String sql = "INSERT INTO Partidas (id_partida, fecha_inicio, num_jugadores) " +
                     "VALUES (seq_partida.NEXTVAL, CURRENT_TIMESTAMP, ?)";
        
        try (PreparedStatement stmt = conexion.prepareStatement(sql, 
                new String[]{"id_partida"})) {
            
            stmt.setInt(1, partida.getNumJugadores());
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    partida.setIdPartida(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar partida: " + e.getMessage());
        }
        return -1;
    }
    
    /**
     * Registra un jugador en una partida
     */
    public void registrarJugadorEnPartida(int idPartida, Jugador jugador, 
                                         String color) {
        String sql = "INSERT INTO Partida_Jugador (id_partida, id_jugador, color) " +
                     "VALUES (?, ?, ?)";
        
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setInt(1, idPartida);
            stmt.setInt(2, jugador.getIdJugador());
            stmt.setString(3, color);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al registrar jugador en partida: " + e.getMessage());
        }
    }
    
    /**
     * Finaliza una partida registrando el ganador
     */
    public void finalizarPartida(int idPartida, int idGanador) {
        String sql = "UPDATE Partidas SET fecha_fin = CURRENT_TIMESTAMP, " +
                     "id_ganador = ? WHERE id_partida = ?";
        
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setInt(1, idGanador);
            stmt.setInt(2, idPartida);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al finalizar partida: " + e.getMessage());
        }
    }
    
    /**
     * Obtiene el historial de partidas
     */
    public List<Map<String, Object>> obtenerHistorial() {
        List<Map<String, Object>> historial = new ArrayList<>();
        
        String sql = "SELECT p.id_partida, p.fecha_inicio, p.fecha_fin, " +
                     "       p.num_jugadores, j.nombre as ganador " +
                     "FROM Partidas p " +
                     "LEFT JOIN Jugadores j ON p.id_ganador = j.id_jugador " +
                     "ORDER BY p.fecha_inicio DESC";
        
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Map<String, Object> registro = new HashMap<>();
                registro.put("id_partida", rs.getInt("id_partida"));
                registro.put("fecha_inicio", rs.getTimestamp("fecha_inicio"));
                registro.put("fecha_fin", rs.getTimestamp("fecha_fin"));
                registro.put("num_jugadores", rs.getInt("num_jugadores"));
                registro.put("ganador", rs.getString("ganador"));
                historial.add(registro);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener historial: " + e.getMessage());
        }
        
        return historial;
    }
    
    /**
     * Obtiene los jugadores de una partida específica
     */
    public List<Map<String, Object>> obtenerJugadoresPartida(int idPartida) {
        List<Map<String, Object>> jugadores = new ArrayList<>();
        
        String sql = "SELECT j.nombre, pj.color " +
                     "FROM Partida_Jugador pj " +
                     "JOIN Jugadores j ON pj.id_jugador = j.id_jugador " +
                     "WHERE pj.id_partida = ?";
        
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setInt(1, idPartida);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> jugador = new HashMap<>();
                    jugador.put("nombre", rs.getString("nombre"));
                    jugador.put("color", rs.getString("color"));
                    jugadores.add(jugador);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener jugadores de partida: " + e.getMessage());
        }
        
        return jugadores;
    }
    
    /**
     * Obtiene las estadísticas de los jugadores
     */
    public List<Map<String, Object>> obtenerEstadisticas() {
        List<Map<String, Object>> estadisticas = new ArrayList<>();
        
        String sql = "SELECT * FROM Vista_Estadisticas ORDER BY ranking";
        
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Map<String, Object> stat = new HashMap<>();
                stat.put("nombre", rs.getString("nombre"));
                stat.put("partidas_ganadas", rs.getInt("partidas_ganadas"));
                stat.put("ranking", rs.getInt("ranking"));
                estadisticas.add(stat);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener estadísticas: " + e.getMessage());
        }
        
        return estadisticas;
    }
    
    /**
     * Obtiene el jugador con más victorias (record)
     */
    public Map<String, Object> obtenerRecordHolder() {
        String sql = "SELECT * FROM Vista_Estadisticas WHERE ranking = 1 " +
                     "AND ROWNUM = 1";
        
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                Map<String, Object> record = new HashMap<>();
                record.put("nombre", rs.getString("nombre"));
                record.put("partidas_ganadas", rs.getInt("partidas_ganadas"));
                return record;
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener record holder: " + e.getMessage());
        }
        
        return null;
    }
}