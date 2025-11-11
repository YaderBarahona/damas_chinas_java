package logicaNegocio;

import java.io.Serializable;

public class Ficha implements Serializable {
    private static final long serialVersionUID = 1L;
    private Jugador propietario;
    private Posicion posicion;
    private boolean enZonaObjetivo;
    
    public Ficha(Jugador propietario, Posicion posicion) {
        this.propietario = propietario;
        this.posicion = posicion;
        this.enZonaObjetivo = false;
    }
    
    public Jugador getPropietario() { return propietario; }
    public Posicion getPosicion() { return posicion; }
    public void setPosicion(Posicion posicion) { this.posicion = posicion; }
    
    public boolean isEnZonaObjetivo() { return enZonaObjetivo; }
    public void setEnZonaObjetivo(boolean enZonaObjetivo) { 
        this.enZonaObjetivo = enZonaObjetivo; 
    }
    
    public String getColor() {
        return propietario != null ? propietario.getColor() : "VACIO";
    }
}