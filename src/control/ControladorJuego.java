package control;

import logicaNegocio.*;
import accesodatos.*;
import patrones.IteradorFichas;
import java.util.List;

/**
 * Controlador principal del juego
 */
public class ControladorJuego {
    
    private Tablero tablero;
    private Partida partidaActual;
    private JugadorDAO jugadorDAO;
    private PartidaDAO partidaDAO;
    private EstadoJuego estado;
    
    public ControladorJuego() {
        this.jugadorDAO = new JugadorDAO();
        this.partidaDAO = new PartidaDAO();
        this.estado = EstadoJuego.ESPERANDO_JUGADORES;
    }
    
    /**
     * Inicia una nueva partida
     */
    public void iniciarNuevaPartida(List<Jugador> jugadores) {
        if (jugadores.size() < 2 || jugadores.size() > 6) {
            throw new IllegalArgumentException(
                "El número de jugadores debe estar entre 2 y 6"
            );
        }
        
        // Crear tablero
        tablero = new Tablero();
        tablero.inicializarJuego(jugadores);
        
        // Crear partida en BD
        partidaActual = new Partida(jugadores.size());
        int idPartida = partidaDAO.insertarPartida(partidaActual);
        partidaActual.setIdPartida(idPartida);
        
        // Registrar jugadores en la partida
        for (Jugador jugador : jugadores) {
            // Obtener o crear jugador en BD
            Jugador jugadorBD = jugadorDAO.obtenerOCrearJugador(jugador.getNombre());
            jugador.setIdJugador(jugadorBD.getIdJugador());
            
            // Registrar en la partida
            partidaDAO.registrarJugadorEnPartida(
                idPartida, 
                jugador, 
                jugador.getColor()
            );
        }
        
        estado = EstadoJuego.EN_JUEGO;
        System.out.println("Partida iniciada con " + jugadores.size() + " jugadores");
    }
    
    /**
     * Procesa un movimiento
     */
    public boolean procesarMovimiento(Posicion origen, Posicion destino) {
        if (estado != EstadoJuego.EN_JUEGO) {
            return false;
        }
        
        boolean movimientoExitoso = tablero.moverFicha(origen, destino);
        
        if (movimientoExitoso) {
            // Verificar si el jugador actual ha ganado
            Jugador jugadorActual = tablero.getJugadorActual();
            
            if (tablero.haGanado(jugadorActual)) {
                finalizarPartida(jugadorActual);
            } else {
                tablero.siguienteTurno();
            }
        }
        
        return movimientoExitoso;
    }
    
    /**
     * Finaliza la partida actual
     */
    private void finalizarPartida(Jugador ganador) {
        estado = EstadoJuego.FINALIZADO;
        partidaActual.finalizarPartida(ganador);
        
        // Guardar en base de datos
        partidaDAO.finalizarPartida(
            partidaActual.getIdPartida(), 
            ganador.getIdJugador()
        );
        
        System.out.println("¡Partida finalizada! Ganador: " + ganador.getNombre());
    }
    
    /**
     * Obtiene el jugador con el turno actual
     */
    public Jugador getJugadorTurnoActual() {
        if (tablero != null) {
            return tablero.getJugadorActual();
        }
        return null;
    }
    
    /**
     * Valida si un movimiento es legal
     */
    public boolean esMovimientoValido(Posicion origen, Posicion destino) {
        // Esta validación la hace el tablero
        return true; // Simplificado
    }
    
    /**
     * Obtiene estadísticas usando el patrón Iterator
     */
    public void mostrarEstadisticasJugador(Jugador jugador) {
        if (tablero != null) {
            IteradorFichas iterador = new IteradorFichas(tablero, jugador);
            
            int fichasTotal = 0;
            int fichasEnObjetivo = 0;
            
            while (iterador.hasNext()) {
                Ficha ficha = iterador.next();
                fichasTotal++;
                if (ficha.isEnZonaObjetivo()) {
                    fichasEnObjetivo++;
                }
            }
            
            System.out.println("Jugador: " + jugador.getNombre());
            System.out.println("Fichas totales: " + fichasTotal);
            System.out.println("Fichas en objetivo: " + fichasEnObjetivo);
            System.out.println("Progreso: " + (fichasEnObjetivo * 10) + "%");
        }
    }
    
    public Tablero getTablero() {
        return tablero;
    }
    
    public EstadoJuego getEstado() {
        return estado;
    }
    
    public Partida getPartidaActual() {
        return partidaActual;
    }
}