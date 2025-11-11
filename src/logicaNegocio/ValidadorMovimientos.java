package logicaNegocio;

import java.util.*;

/**
 * Validador completo de movimientos para Damas Chinas
 * Implementa las reglas oficiales:
 * - Movimiento a casilla adyacente libre
 * - Saltos sobre fichas (propias o ajenas) a casilla libre
 * - Saltos encadenados en un solo turno
 */
public class ValidadorMovimientos {
    
    /**
     * Valida si un movimiento es legal según las reglas
     */
    public static boolean esMovimientoValido(Tablero tablero, Posicion origen, Posicion destino) {
        // Verificar que ambas posiciones existen
        if (!tablero.existePosicion(origen.getFila(), origen.getColumna()) ||
            !tablero.existePosicion(destino.getFila(), destino.getColumna())) {
            return false;
        }
        
        // Verificar que hay ficha en origen
        Ficha fichaOrigen = tablero.getFicha(origen.getFila(), origen.getColumna());
        if (fichaOrigen == null || fichaOrigen.getPropietario() == null) {
            return false;
        }
        
        // Verificar que destino está vacío
        Ficha fichaDestino = tablero.getFicha(destino.getFila(), destino.getColumna());
        if (fichaDestino == null || fichaDestino.getPropietario() != null) {
            return false;
        }
        
        // Calcular distancia
        int distanciaFila = Math.abs(destino.getFila() - origen.getFila());
        int distanciaCol = Math.abs(destino.getColumna() - origen.getColumna());
        
        // CASO 1: Movimiento a casilla adyacente
        if (esMovimientoAdyacente(origen, destino)) {
            return true;
        }
        
        // CASO 2: Salto sobre una ficha
        return esSaltoValido(tablero, origen, destino);
    }
    
    /**
     * Verifica si el destino es una casilla adyacente en grilla hexagonal
     */
    private static boolean esMovimientoAdyacente(Posicion origen, Posicion destino) {
        int df = destino.getFila() - origen.getFila();
        int dc = destino.getColumna() - origen.getColumna();
        
        // En una grilla hexagonal, los 6 vecinos posibles son:
        // Fila par:   (-1,0), (-1,+1), (0,-1), (0,+1), (+1,0), (+1,+1)
        // Fila impar: (-1,-1), (-1,0), (0,-1), (0,+1), (+1,-1), (+1,0)
        
        if (origen.getFila() % 2 == 0) { // Fila PAR
            return (df == -1 && dc == 0) ||   // Arriba-izquierda
                   (df == -1 && dc == 1) ||   // Arriba-derecha
                   (df == 0 && dc == -1) ||   // Izquierda
                   (df == 0 && dc == 1) ||    // Derecha
                   (df == 1 && dc == 0) ||    // Abajo-izquierda
                   (df == 1 && dc == 1);      // Abajo-derecha
        } else { // Fila IMPAR
            return (df == -1 && dc == -1) ||  // Arriba-izquierda
                   (df == -1 && dc == 0) ||   // Arriba-derecha
                   (df == 0 && dc == -1) ||   // Izquierda
                   (df == 0 && dc == 1) ||    // Derecha
                   (df == 1 && dc == -1) ||   // Abajo-izquierda
                   (df == 1 && dc == 0);      // Abajo-derecha
        }
    }
    
    /**
     * Valida si un salto es legal
     */
    private static boolean esSaltoValido(Tablero tablero, Posicion origen, Posicion destino) {
        // Obtener todas las posiciones intermedias posibles
        List<Posicion> posiblesIntermedias = obtenerPosicionesAdyacentes(tablero, origen);
        
        for (Posicion intermedia : posiblesIntermedias) {
            // Verificar que hay una ficha en la posición intermedia
            Ficha fichaIntermedia = tablero.getFicha(intermedia.getFila(), intermedia.getColumna());
            if (fichaIntermedia == null || fichaIntermedia.getPropietario() == null) {
                continue;
            }
            
            // Calcular la posición de destino del salto
            Posicion destinoCalculado = calcularDestinoDeSalto(origen, intermedia);
            
            if (destinoCalculado != null && destinoCalculado.equals(destino)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Obtiene todas las posiciones adyacentes válidas a una posición dada
     */
    private static List<Posicion> obtenerPosicionesAdyacentes(Tablero tablero, Posicion pos) {
        List<Posicion> adyacentes = new ArrayList<>();
        int fila = pos.getFila();
        int col = pos.getColumna();
        
        // Direcciones según si la fila es par o impar
        int[][] direcciones;
        if (fila % 2 == 0) { // Fila PAR
            direcciones = new int[][] {
                {-1, 0}, {-1, 1},  // Arriba
                {0, -1}, {0, 1},    // Lados
                {1, 0}, {1, 1}      // Abajo
            };
        } else { // Fila IMPAR
            direcciones = new int[][] {
                {-1, -1}, {-1, 0},  // Arriba
                {0, -1}, {0, 1},     // Lados
                {1, -1}, {1, 0}      // Abajo
            };
        }
        
        for (int[] dir : direcciones) {
            int nuevaFila = fila + dir[0];
            int nuevaCol = col + dir[1];
            
            if (tablero.existePosicion(nuevaFila, nuevaCol)) {
                adyacentes.add(new Posicion(nuevaFila, nuevaCol));
            }
        }
        
        return adyacentes;
    }
    
    /**
     * Calcula la posición de destino cuando se salta sobre una posición intermedia
     */
    private static Posicion calcularDestinoDeSalto(Posicion origen, Posicion intermedia) {
        int df = intermedia.getFila() - origen.getFila();
        int dc = intermedia.getColumna() - origen.getColumna();
        
        // En grilla hexagonal, el salto mantiene la misma dirección
        int destinoFila = intermedia.getFila() + df;
        int destinoCol = intermedia.getColumna() + dc;
        
        return new Posicion(destinoFila, destinoCol);
    }
    
    /**
     * Obtiene todas las posiciones alcanzables mediante saltos desde una posición
     */
    public static Set<Posicion> obtenerPosicionesAlcanzables(Tablero tablero, Posicion origen) {
        Set<Posicion> alcanzables = new HashSet<>();
        Set<Posicion> visitadas = new HashSet<>();
        
        explorarSaltos(tablero, origen, alcanzables, visitadas);
        
        return alcanzables;
    }
    
    /**
     * Explora recursivamente todos los saltos posibles (DFS)
     */
    private static void explorarSaltos(Tablero tablero, Posicion actual, 
                                      Set<Posicion> alcanzables, Set<Posicion> visitadas) {
        visitadas.add(actual);
        
        List<Posicion> adyacentes = obtenerPosicionesAdyacentes(tablero, actual);
        
        for (Posicion intermedia : adyacentes) {
            // Debe haber una ficha en la posición intermedia
            Ficha fichaIntermedia = tablero.getFicha(intermedia.getFila(), intermedia.getColumna());
            if (fichaIntermedia == null || fichaIntermedia.getPropietario() == null) {
                continue;
            }
            
            // Calcular destino del salto
            Posicion destino = calcularDestinoDeSalto(actual, intermedia);
            
            if (destino == null || !tablero.existePosicion(destino.getFila(), destino.getColumna())) {
                continue;
            }
            
            // El destino debe estar vacío
            Ficha fichaDestino = tablero.getFicha(destino.getFila(), destino.getColumna());
            if (fichaDestino == null || fichaDestino.getPropietario() != null) {
                continue;
            }
            
            // Si no hemos visitado este destino, lo agregamos
            if (!visitadas.contains(destino)) {
                alcanzables.add(destino);
                // Continuar explorando desde esta posición
                explorarSaltos(tablero, destino, alcanzables, visitadas);
            }
        }
    }
}