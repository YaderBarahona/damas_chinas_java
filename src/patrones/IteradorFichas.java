package patrones;

import logicaNegocio.Jugador;
import logicaNegocio.Tablero;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import logicaNegocio.Ficha;

/**
 * Patrón Iterator para recorrer las fichas del tablero
 * Iterator proporciona una forma uniforme de recorrer
 * las fichas del tablero sin exponer su representación interna (matriz),
 * permitiendo diferentes tipos de iteración (por jugador, por zona, etc.)
 */
public class IteradorFichas implements Iterator<Ficha> {
    
    private List<Ficha> fichas;
    private int posicionActual;
    
    public IteradorFichas(Tablero tablero) {
        this.fichas = extraerFichasDelTablero(tablero);
        this.posicionActual = 0;
    }
    
    /**
     * Constructor que permite iterar solo las fichas de un jugador específico
     */
    public IteradorFichas(Tablero tablero, Jugador jugador) {
        this.fichas = extraerFichasPorJugador(tablero, jugador);
        this.posicionActual = 0;
    }
    
    /**
     * Extrae todas las fichas del tablero
     */
    private List<Ficha> extraerFichasDelTablero(Tablero tablero) {
        List<Ficha> listaFichas = new ArrayList<>();
        
        // Recorrer todo el tablero
        for (int i = 0; i < 17; i++) {
            for (int j = 0; j < 17; j++) {
                Ficha ficha = tablero.getFicha(i, j);
                if (ficha != null && ficha.getPropietario() != null) {
                    listaFichas.add(ficha);
                }
            }
        }
        
        return listaFichas;
    }
    
    /**
     * Extrae solo las fichas de un jugador específico
     */
    private List<Ficha> extraerFichasPorJugador(Tablero tablero, Jugador jugador) {
        List<Ficha> listaFichas = new ArrayList<>();
        
        for (int i = 0; i < 17; i++) {
            for (int j = 0; j < 17; j++) {
                Ficha ficha = tablero.getFicha(i, j);
                if (ficha != null && 
                    ficha.getPropietario() != null && 
                    ficha.getPropietario().equals(jugador)) {
                    listaFichas.add(ficha);
                }
            }
        }
        
        return listaFichas;
    }
    
    @Override
    public boolean hasNext() {
        return posicionActual < fichas.size();
    }
    
    @Override
    public Ficha next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No hay más fichas para iterar");
        }
        return fichas.get(posicionActual++);
    }
    
    @Override
    public void remove() {
        throw new UnsupportedOperationException(
            "No se permite eliminar fichas durante la iteración"
        );
    }
    
    /**
     * Reinicia el iterador al principio
     */
    public void reset() {
        posicionActual = 0;
    }
    
    /**
     * Retorna el número total de fichas
     */
    public int getTotalFichas() {
        return fichas.size();
    }
}

