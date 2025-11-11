package control;

import accesodatos.PartidaDAO;
import java.util.List;
import java.util.Map;

/**
 * Gestor para consultar el historial de partidas
 */
public class GestorPartidas {
    
    private PartidaDAO partidaDAO;
    
    public GestorPartidas() {
        this.partidaDAO = new PartidaDAO();
    }
    
    /**
     * Obtiene el historial completo de partidas
     */
    public List<Map<String, Object>> obtenerHistorial() {
        return partidaDAO.obtenerHistorial();
    }
    
    /**
     * Obtiene los jugadores que participaron en una partida
     */
    public List<Map<String, Object>> obtenerJugadoresPartida(int idPartida) {
        return partidaDAO.obtenerJugadoresPartida(idPartida);
    }
    
    /**
     * Obtiene estadísticas generales
     */
    public List<Map<String, Object>> obtenerEstadisticas() {
        return partidaDAO.obtenerEstadisticas();
    }
    
    /**
     * Obtiene el jugador con más victorias
     */
    public Map<String, Object> obtenerRecordHolder() {
        return partidaDAO.obtenerRecordHolder();
    }
    
    /**
     * Genera un reporte de una partida específica
     */
    public String generarReportePartida(int idPartida) {
        List<Map<String, Object>> historial = obtenerHistorial();
        Map<String, Object> partida = null;
        
        for (Map<String, Object> p : historial) {
            if ((int) p.get("id_partida") == idPartida) {
                partida = p;
                break;
            }
        }
        
        if (partida == null) {
            return "Partida no encontrada";
        }
        
        StringBuilder reporte = new StringBuilder();
        reporte.append("===== REPORTE DE PARTIDA #").append(idPartida).append(" =====\n");
        reporte.append("Fecha inicio: ").append(partida.get("fecha_inicio")).append("\n");
        reporte.append("Fecha fin: ").append(partida.get("fecha_fin")).append("\n");
        reporte.append("Número de jugadores: ").append(partida.get("num_jugadores")).append("\n");
        reporte.append("Ganador: ").append(partida.get("ganador")).append("\n");
        
        reporte.append("\nJugadores participantes:\n");
        List<Map<String, Object>> jugadores = obtenerJugadoresPartida(idPartida);
        for (Map<String, Object> jugador : jugadores) {
            reporte.append("  - ").append(jugador.get("nombre"))
                   .append(" (").append(jugador.get("color")).append(")\n");
        }
        
        return reporte.toString();
    }
}