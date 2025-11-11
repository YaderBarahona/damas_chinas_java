package logicaNegocio;

import java.io.Serializable;

public class Posicion implements Serializable {
    private static final long serialVersionUID = 1L;
    private int fila;
    private int columna;
    
    public Posicion(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }
    
    public int getFila() { return fila; }
    public int getColumna() { return columna; }
    
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Posicion)) return false;
        Posicion otra = (Posicion) obj;
        return this.fila == otra.fila && this.columna == otra.columna;
    }
    
    @Override
    public int hashCode() {
        return fila * 1000 + columna;
    }
    
    @Override
    public String toString() {
        return fila + "," + columna;
    }
}