package patrones;

import logicaNegocio.Ficha;
import logicaNegocio.Jugador;
import logicaNegocio.Tablero;
import java.util.Iterator;

/**
 * Colección que permite iterar sobre las fichas del tablero
 */
public class ColeccionFichas implements Iterable<Ficha> {
    
    private Tablero tablero;
    private Jugador jugadorFiltro;
    
    public ColeccionFichas(Tablero tablero) {
        this.tablero = tablero;
        this.jugadorFiltro = null;
    }
    
    public ColeccionFichas(Tablero tablero, Jugador jugador) {
        this.tablero = tablero;
        this.jugadorFiltro = jugador;
    }
    
    @Override
    public Iterator<Ficha> iterator() {
        if (jugadorFiltro != null) {
            return new IteradorFichas(tablero, jugadorFiltro);
        }
        return new IteradorFichas(tablero);
    }
    
    /**
     * Ejemplo de uso del iterator
     */
    public void mostrarTodasLasFichas() {
        System.out.println("=== Fichas en el tablero ===");
        for (Ficha ficha : this) {
            System.out.println("Ficha de " + ficha.getColor() + 
                             " en posición " + ficha.getPosicion());
        }
    }
    
    /**
     * Cuenta las fichas usando el iterator
     */
    public int contarFichas() {
        int contador = 0;
        for (Ficha ficha : this) {
            contador++;
        }
        return contador;
    }
}