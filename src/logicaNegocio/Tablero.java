package logicaNegocio;

import patrones.ObservadorTablero;
import java.io.Serializable;
import java.util.*;

/**
 * Tablero de Damas Chinas - Estrella de 6 puntas Hexágono central (61 fichas) +
 * 6 triángulos externos (10 fichas c/u) = 121 total
 */
public class Tablero implements Serializable {

    private static final long serialVersionUID = 1L;

    private Map<String, Ficha> casillas;
    private List<Jugador> jugadores;
    private transient List<ObservadorTablero> observadores;
    private int turnoActual;

    private static final String[] COLORES = {
        "VERDE", "AZUL", "AMARILLO", "NARANJA", "ROJO", "MORADO"
    };

    public Tablero() {
        this.casillas = new HashMap<>();
        this.jugadores = new ArrayList<>();
        this.observadores = new ArrayList<>();
        this.turnoActual = 0;
        inicializarEstructuraEstrella();
    }

    private void inicializarEstructuraEstrella() {
        Set<Posicion> posiciones = obtenerTodasLasPosicionesValidas();

        for (Posicion pos : posiciones) {
            casillas.put(pos.toString(), new Ficha(null, pos));
        }

        System.out.println("Estrella inicializada con " + casillas.size() + " posiciones");
    }

    /**
     * Devuelve las 121 posiciones del tablero.
     */
    private Set<Posicion> obtenerTodasLasPosicionesValidas() {
        Set<Posicion> posiciones = new HashSet<>();

        // ============ HEXÁGONO CENTRAL (61 fichas) ============
        // filas 4..12
        for (int col = 10; col <= 14; col++) { // fila 4 -> 5 celdas
            posiciones.add(new Posicion(4, col));
        }
        for (int col = 9; col <= 14; col++) {  // fila 5 -> 6 celdas
            posiciones.add(new Posicion(5, col));
        }
        for (int col = 9; col <= 15; col++) {  // fila 6 -> 7 celdas
            posiciones.add(new Posicion(6, col));
        }
        for (int col = 8; col <= 15; col++) {  // fila 7 -> 8 celdas
            posiciones.add(new Posicion(7, col));
        }
        for (int col = 8; col <= 16; col++) {  // fila 8 -> 9 celdas
            posiciones.add(new Posicion(8, col));
        }
        for (int col = 8; col <= 15; col++) {  // fila 9 -> 8 celdas
            posiciones.add(new Posicion(9, col));
        }
        for (int col = 9; col <= 15; col++) {  // fila 10 -> 7 celdas
            posiciones.add(new Posicion(10, col));
        }
        for (int col = 9; col <= 14; col++) {  // fila 11 -> 6 celdas
            posiciones.add(new Posicion(11, col));
        }
        for (int col = 10; col <= 14; col++) { // fila 12 -> 5 celdas
            posiciones.add(new Posicion(12, col));
        }

        // ============ TRIÁNGULO VERDE (Arriba) 1-2-3-4 ============
        posiciones.add(new Posicion(0, 12));
        posiciones.add(new Posicion(1, 11));
        posiciones.add(new Posicion(1, 12));
        posiciones.add(new Posicion(2, 11));
        posiciones.add(new Posicion(2, 12));
        posiciones.add(new Posicion(2, 13));
        posiciones.add(new Posicion(3, 10));
        posiciones.add(new Posicion(3, 11));
        posiciones.add(new Posicion(3, 12));
        posiciones.add(new Posicion(3, 13));

        // ============ TRIÁNGULO ROJO (Abajo) 1-2-3-4 ============
        posiciones.add(new Posicion(16, 12));
        posiciones.add(new Posicion(15, 11));
        posiciones.add(new Posicion(15, 12));
        posiciones.add(new Posicion(14, 11));
        posiciones.add(new Posicion(14, 12));
        posiciones.add(new Posicion(14, 13));
        posiciones.add(new Posicion(13, 10));
        posiciones.add(new Posicion(13, 11));
        posiciones.add(new Posicion(13, 12));
        posiciones.add(new Posicion(13, 13));

        // ============ TRIÁNGULO AZUL (Izquierda arriba) 4-3-2-1 ============
        // filas 4,5,6,7 contra el borde izquierdo del hexágono
        for (int i = 0; i < 4; i++) {
            int fila = 4 + i;
            int bordeHex = getLeftHexCol(fila);   // col del borde del hexágono en esa fila
            int tam = 4 - i;                      // 4,3,2,1
            for (int c = bordeHex - tam; c < bordeHex; c++) {
                posiciones.add(new Posicion(fila, c));
            }
        }

        // ============ TRIÁNGULO MORADO (Izquierda abajo) 4-3-2-1 ============
        // espejo de la punta azul: base en fila 12, luego 11, 10, 9
        for (int i = 0; i < 4; i++) {
            int fila = 12 - i;                     // 12,11,10,9
            int bordeHex = getLeftHexCol(fila);
            int tam = 4 - i;                       // 4,3,2,1
            for (int c = bordeHex - tam; c < bordeHex; c++) {
                posiciones.add(new Posicion(fila, c));
            }
        }

        // ============ TRIÁNGULO AMARILLO (Derecha arriba) 4-3-2-1 ============
        for (int i = 0; i < 4; i++) {
            int fila = 4 + i;
            int bordeHex = getRightHexCol(fila);
            int tam = 4 - i;
            for (int c = bordeHex + 1; c <= bordeHex + tam; c++) {
                posiciones.add(new Posicion(fila, c));
            }
        }

        // ============ TRIÁNGULO NARANJA (Derecha abajo) 4-3-2-1 ============
        // espejo de la punta amarilla
        for (int i = 0; i < 4; i++) {
            int fila = 12 - i;                     // 12,11,10,9
            int bordeHex = getRightHexCol(fila);
            int tam = 4 - i;                       // 4,3,2,1
            for (int c = bordeHex + 1; c <= bordeHex + tam; c++) {
                posiciones.add(new Posicion(fila, c));
            }
        }

        return posiciones;
    }

    // borde izquierdo del hexágono para las filas 4..12
    private int getLeftHexCol(int fila) {
        switch (fila) {
            case 4:
                return 10;
            case 5:
                return 9;
            case 6:
                return 9;
            case 7:
                return 8;
            case 8:
                return 8;
            case 9:
                return 8;
            case 10:
                return 9;
            case 11:
                return 9;
            case 12:
                return 10;
        }
        throw new IllegalArgumentException("Fila fuera de rango para hexágono: " + fila);
    }

    // borde derecho del hexágono para las filas 4..12
    private int getRightHexCol(int fila) {
        switch (fila) {
            case 4:
                return 14;
            case 5:
                return 14;
            case 6:
                return 15;
            case 7:
                return 15;
            case 8:
                return 16;
            case 9:
                return 15;
            case 10:
                return 15;
            case 11:
                return 14;
            case 12:
                return 14;
        }
        throw new IllegalArgumentException("Fila fuera de rango para hexágono: " + fila);
    }

    public void inicializarJuego(List<Jugador> jugadores) {
        // guardamos la lista que viene del servidor
        this.jugadores = new ArrayList<>(jugadores);

        // no reasignamos colores aquí
        for (int i = 0; i < this.jugadores.size(); i++) {
            Jugador j = this.jugadores.get(i);
            if (j.getColor() == null || j.getColor().isEmpty()) {
                // fallback solo si no eligió
                j.setColor(COLORES[i]);
            }
        }

        // ahora colocamos según el color REAL de cada jugador
        colocarFichasInicialesPorColor();

        System.out.println("Juego inicializado con " + jugadores.size() + " jugadores");
        notificarObservadores();
    }

    private void colocarFichasInicialesPorColor() {
        for (Jugador jugador : jugadores) {
            String color = jugador.getColor();
            int triangulo = getTrianguloPorColor(color);

            if (triangulo == -1) {
                System.out.println("Color no reconocido para " + jugador.getNombre()
                        + ": " + color + " -> usando triángulo 0 por defecto");
                triangulo = 0;
            }

            List<Posicion> posiciones = getPosicionesTriangulo(triangulo);

            System.out.println("Colocando " + posiciones.size() + " fichas para "
                    + jugador.getNombre() + " - Color: " + jugador.getColor()
                    + " - Triángulo: " + triangulo);

            for (Posicion pos : posiciones) {
                String key = pos.toString();
                if (casillas.containsKey(key)) {
                    casillas.put(key, new Ficha(jugador, pos));
                }
            }
        }
    }

    /**
     * Triángulo de ORIGEN según el color del jugador VERDE(0), AZUL(1),
     * AMARILLO(2), NARANJA(3), ROJO(4), MORADO(5)
     */
    private int getTrianguloPorColor(String color) {
        if (color == null) {
            return -1;
        }
        switch (color) {
            case "VERDE":
                return 0;
            case "AZUL":
                return 1;
            case "AMARILLO":
                return 2;
            case "NARANJA":
                return 3;
            case "ROJO":
                return 4;
            case "MORADO":
                return 5;
            default:
                return -1;
        }
    }

    /**
     * Retorna las 10 posiciones iniciales de cada triángulo
     */
    private List<Posicion> getPosicionesTriangulo(int triangulo) {
        List<Posicion> posiciones = new ArrayList<>();

        switch (triangulo) {
            case 0: // VERDE - Arriba
                posiciones.add(new Posicion(0, 12));
                posiciones.add(new Posicion(1, 11));
                posiciones.add(new Posicion(1, 12));
                posiciones.add(new Posicion(2, 11));
                posiciones.add(new Posicion(2, 12));
                posiciones.add(new Posicion(2, 13));
                posiciones.add(new Posicion(3, 10));
                posiciones.add(new Posicion(3, 11));
                posiciones.add(new Posicion(3, 12));
                posiciones.add(new Posicion(3, 13));
                break;

            case 4: // ROJO - Abajo
                posiciones.add(new Posicion(16, 12));
                posiciones.add(new Posicion(15, 11));
                posiciones.add(new Posicion(15, 12));
                posiciones.add(new Posicion(14, 11));
                posiciones.add(new Posicion(14, 12));
                posiciones.add(new Posicion(14, 13));
                posiciones.add(new Posicion(13, 10));
                posiciones.add(new Posicion(13, 11));
                posiciones.add(new Posicion(13, 12));
                posiciones.add(new Posicion(13, 13));
                break;

            case 1: // AZUL - Izquierda arriba
                for (int i = 0; i < 4; i++) {
                    int fila = 4 + i;
                    int bordeHex = getLeftHexCol(fila);
                    int tam = 4 - i;
                    for (int c = bordeHex - tam; c < bordeHex; c++) {
                        posiciones.add(new Posicion(fila, c));
                    }
                }
                break;

            case 5: // MORADO - Izquierda abajo
                for (int i = 0; i < 4; i++) {
                    int fila = 12 - i;                 // 12,11,10,9
                    int bordeHex = getLeftHexCol(fila);
                    int tam = 4 - i;                   // 4,3,2,1
                    for (int c = bordeHex - tam; c < bordeHex; c++) {
                        posiciones.add(new Posicion(fila, c));
                    }
                }
                break;

            case 2: // AMARILLO - Derecha arriba
                for (int i = 0; i < 4; i++) {
                    int fila = 4 + i;
                    int bordeHex = getRightHexCol(fila);
                    int tam = 4 - i;
                    for (int c = bordeHex + 1; c <= bordeHex + tam; c++) {
                        posiciones.add(new Posicion(fila, c));
                    }
                }
                break;

            case 3: // NARANJA - Derecha abajo
                for (int i = 0; i < 4; i++) {
                    int fila = 12 - i;                 // 12,11,10,9
                    int bordeHex = getRightHexCol(fila);
                    int tam = 4 - i;                   // 4,3,2,1
                    for (int c = bordeHex + 1; c <= bordeHex + tam; c++) {
                        posiciones.add(new Posicion(fila, c));
                    }
                }
                break;
        }

        return posiciones;
    }

    public boolean moverFicha(Posicion origen, Posicion destino) {
        // No permitir movimientos si el juego ya terminó
        if (juegoTerminado()) {
            System.out.println("El juego ya ha terminado!");
            return false;
        }

        String keyOrigen = origen.toString();
        String keyDestino = destino.toString();

        // Verificar que ambas posiciones existen
        if (!casillas.containsKey(keyOrigen) || !casillas.containsKey(keyDestino)) {
            System.out.println("Posición inválida");
            return false;
        }

        Ficha fichaOrigen = casillas.get(keyOrigen);
        Ficha fichaDestino = casillas.get(keyDestino);

        // Verificar que hay ficha en origen
        if (fichaOrigen.getPropietario() == null) {
            System.out.println("No hay ficha en la posición de origen");
            return false;
        }

        // Verificar que el destino está vacío
        if (fichaDestino.getPropietario() != null) {
            System.out.println("La posición de destino está ocupada");
            return false;
        }

        // Verificar que es el turno del jugador
        if (fichaOrigen.getPropietario() != jugadores.get(turnoActual)) {
            System.out.println("No es el turno de este jugador");
            return false;
        }

        // VALIDAR EL MOVIMIENTO USANDO EL VALIDADOR
        if (!ValidadorMovimientos.esMovimientoValido(this, origen, destino)) {
            System.out.println("Movimiento no válido según las reglas");
            return false;
        }

        // Realizar el movimiento
        fichaOrigen.setPosicion(destino);
        casillas.put(keyDestino, fichaOrigen);
        casillas.put(keyOrigen, new Ficha(null, origen));

        System.out.println("Movimiento exitoso: " + origen + " -> " + destino);

        // Verificar si el jugador ha ganado
        Jugador jugadorActual = jugadores.get(turnoActual);
        if (haGanado(jugadorActual)) {
            System.out.println("¡¡¡ " + jugadorActual.getNombre() + " ("
                    + jugadorActual.getColor() + ") HA GANADO EL JUEGO !!!");
        }

        notificarObservadores();
        return true;
    }

    public void siguienteTurno() {
        // No cambiar turno si el juego ya terminó
        if (!juegoTerminado()) {
            turnoActual = (turnoActual + 1) % jugadores.size();
            notificarObservadores();
        }
    }

    public Jugador getJugadorActual() {
        return jugadores.isEmpty() ? null : jugadores.get(turnoActual);
    }

    public Ficha getFicha(int fila, int col) {
        return casillas.get(new Posicion(fila, col).toString());
    }

    public boolean existePosicion(int fila, int col) {
        return casillas.containsKey(new Posicion(fila, col).toString());
    }

    public List<Jugador> getJugadores() {
        return jugadores;
    }

    public void agregarObservador(ObservadorTablero observador) {
        if (observadores == null) {
            observadores = new ArrayList<>();
        }
        observadores.add(observador);
    }

    public void eliminarObservador(ObservadorTablero observador) {
        if (observadores != null) {
            observadores.remove(observador);
        }
    }

    private void notificarObservadores() {
        if (observadores != null) {
            for (ObservadorTablero obs : observadores) {
                obs.actualizarTablero(this);
            }
        }
    }

    /**
     * Verifica si un jugador ha ganado el juego. Un jugador gana cuando tiene
     * las 10 fichas en el triángulo opuesto.
     */
    public boolean haGanado(Jugador jugador) {
        if (jugador == null) {
            return false;
        }

        // Obtener el triángulo de destino según el color del jugador
        int trianguloDestino = getTrianguloDestinoParaColor(jugador.getColor());
        if (trianguloDestino == -1) {
            return false;
        }

        // Obtener las posiciones del triángulo de destino
        List<Posicion> posicionesDestino = getPosicionesTriangulo(trianguloDestino);

        // Verificar que las 10 fichas del jugador estén en el triángulo de destino
        int fichasEnDestino = 0;

        for (Posicion pos : posicionesDestino) {
            String key = pos.toString();
            if (casillas.containsKey(key)) {
                Ficha ficha = casillas.get(key);
                if (ficha != null && ficha.getPropietario() != null
                        && ficha.getPropietario().equals(jugador)) {
                    fichasEnDestino++;
                }
            }
        }

        // Gana si tiene las 10 fichas en el triángulo de destino
        return fichasEnDestino == 10;
    }

    /**
     * Retorna el índice del triángulo de destino para un color dado. Los
     * triángulos opuestos son: VERDE (0) <-> ROJO (4) AZUL (1) <-> NARANJA (3)
     * AMARILLO (2) <-> MORADO (5)
     */
    private int getTrianguloDestinoParaColor(String color) {
        switch (color) {
            case "VERDE":
                return 4;    // Destino: ROJO (abajo)
            case "AZUL":
                return 3;     // Destino: NARANJA (derecha-abajo)
            case "AMARILLO":
                return 5; // Destino: MORADO (izquierda-abajo)
            case "NARANJA":
                return 1;  // Destino: AZUL (izquierda-arriba)
            case "ROJO":
                return 0;     // Destino: VERDE (arriba)
            case "MORADO":
                return 2;   // Destino: AMARILLO (derecha-arriba)
            default:
                return -1;
        }
    }

    /**
     * Verifica si hay un ganador en el juego actual.
     *
     * @return El jugador ganador, o null si no hay ganador
     */
    public Jugador obtenerGanador() {
        for (Jugador jugador : jugadores) {
            if (haGanado(jugador)) {
                return jugador;
            }
        }
        return null;
    }

    /**
     * Verifica si el juego ha terminado.
     */
    public boolean juegoTerminado() {
        return obtenerGanador() != null;
    }
}
