package red;

import java.io.Serializable;

/**
 * Información de un jugador en la sala de espera
 * Se envía entre servidor y clientes para sincronización
 */
public class InfoJugadorSala implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String nombre;
    private String color;
    private boolean colorConfirmado;
    
    public InfoJugadorSala(String nombre, String color, boolean colorConfirmado) {
        this.nombre = nombre;
        this.color = color;
        this.colorConfirmado = colorConfirmado;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public String getColor() {
        return color != null ? color : "Sin confirmar";
    }
    
    public boolean isColorConfirmado() {
        return colorConfirmado;
    }
    
    @Override
    public String toString() {
        return nombre + " - " + getColor();
    }
}