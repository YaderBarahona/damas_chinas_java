package logicaNegocio;

import java.io.Serializable;
import java.util.Date;

public class Jugador implements Serializable {
    private static final long serialVersionUID = 1L;
    private int idJugador;
    private String nombre;
    private String color;
    private Date fechaRegistro;
    
    public Jugador() {}
    
    public Jugador(int idJugador, String nombre) {
        this.idJugador = idJugador;
        this.nombre = nombre;
    }
    
    // Getters y Setters
    public int getIdJugador() { return idJugador; }
    public void setIdJugador(int idJugador) { this.idJugador = idJugador; }
    
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    
    public Date getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(Date fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    
    @Override
    public String toString() {
        return nombre + " (" + color + ")";
    }
}