package logicaNegocio;

import java.io.Serializable;
import java.util.Date;

public class Partida implements Serializable {
    private static final long serialVersionUID = 1L;
    private int idPartida;
    private Date fechaInicio;
    private Date fechaFin;
    private int numJugadores;
    private Jugador ganador;
    
    public Partida() {
        this.fechaInicio = new Date();
    }
    
    public Partida(int numJugadores) {
        this();
        this.numJugadores = numJugadores;
    }
    
    // Getters y Setters
    public int getIdPartida() { return idPartida; }
    public void setIdPartida(int idPartida) { this.idPartida = idPartida; }
    
    public Date getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(Date fechaInicio) { this.fechaInicio = fechaInicio; }
    
    public Date getFechaFin() { return fechaFin; }
    public void setFechaFin(Date fechaFin) { this.fechaFin = fechaFin; }
    
    public int getNumJugadores() { return numJugadores; }
    public void setNumJugadores(int numJugadores) { this.numJugadores = numJugadores; }
    
    public Jugador getGanador() { return ganador; }
    public void setGanador(Jugador ganador) { 
        this.ganador = ganador;
        this.fechaFin = new Date();
    }
    
    public void finalizarPartida(Jugador ganador) {
        this.ganador = ganador;
        this.fechaFin = new Date();
    }
}