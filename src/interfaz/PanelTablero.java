package interfaz;

import logicaNegocio.*;
import red.Cliente;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Panel del tablero - Estrella de 6 puntas Hexágono central + 6 triángulos
 * externos
 */
public class PanelTablero extends JPanel {

    private Tablero tablero;
    private Cliente cliente;
    private Posicion casillaSelecionada;

    // Configuración visual para grilla hexagonal
    private static final int TAMANIO_CASILLA = 20;
    private static final double ESPACIADO_X = 28.0;
    private static final double ESPACIADO_Y = 24.25;  // ESPACIADO_X * sqrt(3)/2
    private static final int OFFSET_X = 360;
    private static final int OFFSET_Y = 360;

    // Colores exactos
    private static final Color COLOR_VERDE = new Color(0, 180, 0);
    private static final Color COLOR_AZUL = new Color(0, 0, 255);
    private static final Color COLOR_AMARILLO = new Color(255, 255, 0);
    private static final Color COLOR_NARANJA = new Color(255, 165, 0);
    private static final Color COLOR_ROJO = new Color(255, 0, 0);
    private static final Color COLOR_MORADO = new Color(200, 0, 255);
    private static final Color COLOR_VACIO = new Color(240, 240, 240);
    private static final Color COLOR_BORDE = Color.BLACK;

    private String nombreJugador;  // Nombre del jugador de este cliente
    private boolean habilitado;    // Si el tablero permite interacción

    public PanelTablero(Cliente cliente, String nombreJugador) {
        this.cliente = cliente;
        this.nombreJugador = nombreJugador;
        this.habilitado = false;  // Inicialmente deshabilitado hasta que sea el turno

        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 750));
        casillaSelecionada = null;

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (habilitado) {  // Solo procesar clicks si está habilitado
                    manejarClick(e.getX(), e.getY());
                } else {
                    System.out.println("No es tu turno, espera...");
                }
            }
        });
    }

    public void repintarTablero(Tablero tablero) {
        this.tablero = tablero;
        System.out.println("Repintando tablero...");
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        if (tablero == null) {
            g2d.setColor(Color.GRAY);
            g2d.setFont(new Font("Arial", Font.BOLD, 16));
            g2d.drawString("Esperando inicio del juego...", 250, 350);
            return;
        }

        // Dibujar indicador de turno en el tablero
        if (!habilitado) {
            // Overlay semi-transparente cuando no es el turno
            g2d.setColor(new Color(200, 200, 200, 50));
            g2d.fillRect(0, 0, getWidth(), getHeight());

            g2d.setColor(new Color(255, 0, 0));
            g2d.setFont(new Font("Arial", Font.BOLD, 20));
            String mensaje = "Esperando tu turno...";
            FontMetrics fm = g2d.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(mensaje)) / 2;
            g2d.drawString(mensaje, x, 30);
        }

        int fichasDibujadas = 0;

        // Dibujar todas las posiciones
        for (int fila = 0; fila <= 16; fila++) {
            for (int col = 5; col <= 19; col++) {

                if (tablero.existePosicion(fila, col)) {
                    Point p = obtenerCoordenadaPantalla(fila, col);
                    int x = p.x;
                    int y = p.y;

                    Ficha ficha = tablero.getFicha(fila, col);

                    if (ficha != null) {
                        Color colorFicha = COLOR_VACIO;
                        boolean tienePropietario = false;

                        if (ficha.getPropietario() != null) {
                            String colorNombre = ficha.getColor();
                            colorFicha = obtenerColorFicha(colorNombre);
                            tienePropietario = true;
                            fichasDibujadas++;
                        }

                        dibujarFicha(g2d, x, y, colorFicha, tienePropietario);

                        if (casillaSelecionada != null
                                && casillaSelecionada.getFila() == fila
                                && casillaSelecionada.getColumna() == col) {
                            dibujarSeleccion(g2d, x, y);
                        }
                    }
                }
            }
        }

        // Verificar si hay un ganador y mostrarlo
        Jugador ganador = tablero.obtenerGanador();
        if (ganador != null) {
            dibujarMensajeVictoria(g2d, ganador);
        }

        // Información de debug
        if (tablero.getJugadores() != null) {
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.PLAIN, 12));
            g2d.drawString("Jugadores: " + tablero.getJugadores().size(), 10, 20);
            g2d.drawString("Fichas dibujadas: " + fichasDibujadas, 10, 35);

            int y = 55;
            for (Jugador j : tablero.getJugadores()) {
                g2d.setColor(obtenerColorFicha(j.getColor()));
                g2d.fillOval(10, y - 10, 15, 15);
                g2d.setColor(Color.BLACK);
                g2d.drawString(j.getNombre() + " - " + j.getColor(), 30, y);
                y += 20;
            }
        }
    }

    /**
     * Dibuja un mensaje de victoria cuando hay un ganador
     */
    private void dibujarMensajeVictoria(Graphics2D g2d, Jugador ganador) {
        // Fondo semi-transparente oscuro
        g2d.setColor(new Color(0, 0, 0, 200));
        g2d.fillRect(150, 280, 500, 180);

        // Borde dorado brillante
        g2d.setColor(new Color(255, 215, 0));
        g2d.setStroke(new BasicStroke(6));
        g2d.drawRect(150, 280, 500, 180);

        // Borde interior dorado
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(160, 290, 480, 160);

        // Título "¡VICTORIA!"
        g2d.setFont(new Font("Arial", Font.BOLD, 56));
        g2d.setColor(new Color(255, 215, 0));
        String titulo = "¡VICTORIA!";
        FontMetrics fm = g2d.getFontMetrics();
        int tituloX = 400 - fm.stringWidth(titulo) / 2;

        // Sombra del título
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.drawString(titulo, tituloX + 3, 343);

        // Título dorado
        g2d.setColor(new Color(255, 215, 0));
        g2d.drawString(titulo, tituloX, 340);

        // Nombre del ganador con su color
        g2d.setFont(new Font("Arial", Font.BOLD, 36));
        Color colorGanador = obtenerColorFicha(ganador.getColor());

        String mensaje = ganador.getNombre() + " GANA!";
        fm = g2d.getFontMetrics();
        int mensajeX = 400 - fm.stringWidth(mensaje) / 2;

        // Sombra del nombre
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.drawString(mensaje, mensajeX + 2, 402);

        // Nombre con color del jugador
        g2d.setColor(colorGanador);
        g2d.drawString(mensaje, mensajeX, 400);

        // Mensaje adicional
        g2d.setFont(new Font("Arial", Font.PLAIN, 18));
        g2d.setColor(new Color(255, 255, 255));
        String mensaje2 = "Color: " + ganador.getColor();
        fm = g2d.getFontMetrics();
        int mensaje2X = 400 - fm.stringWidth(mensaje2) / 2;
        g2d.drawString(mensaje2, mensaje2X, 435);

        // Efectos decorativos - estrellas doradas en las esquinas
        dibujarEstrella(g2d, 180, 310, 15);
        dibujarEstrella(g2d, 620, 310, 15);
        dibujarEstrella(g2d, 180, 430, 15);
        dibujarEstrella(g2d, 620, 430, 15);
    }

    /**
     * Dibuja una estrella decorativa
     */
    private void dibujarEstrella(Graphics2D g2d, int x, int y, int radio) {
        int[] xPoints = new int[10];
        int[] yPoints = new int[10];

        for (int i = 0; i < 10; i++) {
            double angulo = Math.PI / 2 + (2 * Math.PI * i / 10);
            int r = (i % 2 == 0) ? radio : radio / 2;
            xPoints[i] = x + (int) (r * Math.cos(angulo));
            yPoints[i] = y - (int) (r * Math.sin(angulo));
        }

        g2d.setColor(new Color(255, 215, 0));
        g2d.fillPolygon(xPoints, yPoints, 10);

        g2d.setColor(new Color(255, 255, 0));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawPolygon(xPoints, yPoints, 10);
    }

    /**
     * Convierte coordenadas lógicas del tablero a coordenadas de pantalla
     * Sistema hexagonal: las filas impares están desplazadas hacia la derecha
     */
    private Point obtenerCoordenadaPantalla(int fila, int col) {
        // Centro lógico del tablero: fila 8, columna 12
        int centroFila = 8;
        int centroCol = 12;

        int deltaFila = fila - centroFila;
        int deltaCol = col - centroCol;

        // Desplazamiento hexagonal: filas impares se mueven media casilla a la derecha
        double desplazamientoX = (fila % 2 == 1) ? ESPACIADO_X / 2.0 : 0;

        double x = OFFSET_X + (deltaCol * ESPACIADO_X) + desplazamientoX;
        double y = OFFSET_Y + (deltaFila * ESPACIADO_Y);

        return new Point((int) Math.round(x), (int) Math.round(y));
    }

    private void dibujarFicha(Graphics2D g2d, int x, int y, Color color, boolean esFicha) {
        if (esFicha) {
            // Sombra
            g2d.setColor(new Color(0, 0, 0, 50));
            g2d.fillOval(x - TAMANIO_CASILLA / 2 + 2, y - TAMANIO_CASILLA / 2 + 2,
                    TAMANIO_CASILLA, TAMANIO_CASILLA);

            // Ficha
            g2d.setColor(color);
            g2d.fillOval(x - TAMANIO_CASILLA / 2, y - TAMANIO_CASILLA / 2,
                    TAMANIO_CASILLA, TAMANIO_CASILLA);

            // Brillo
            g2d.setColor(color.brighter().brighter());
            g2d.fillOval(x - TAMANIO_CASILLA / 2 + 3, y - TAMANIO_CASILLA / 2 + 3,
                    TAMANIO_CASILLA / 2, TAMANIO_CASILLA / 2);

            // Borde
            g2d.setColor(color.darker());
            g2d.setStroke(new BasicStroke(2.5f));
            g2d.drawOval(x - TAMANIO_CASILLA / 2, y - TAMANIO_CASILLA / 2,
                    TAMANIO_CASILLA, TAMANIO_CASILLA);
        } else {
            // Casilla vacía
            g2d.setColor(COLOR_VACIO);
            g2d.fillOval(x - TAMANIO_CASILLA / 2, y - TAMANIO_CASILLA / 2,
                    TAMANIO_CASILLA, TAMANIO_CASILLA);

            g2d.setColor(COLOR_BORDE);
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.drawOval(x - TAMANIO_CASILLA / 2, y - TAMANIO_CASILLA / 2,
                    TAMANIO_CASILLA, TAMANIO_CASILLA);
        }
    }

    private void dibujarSeleccion(Graphics2D g2d, int x, int y) {
        g2d.setColor(new Color(255, 215, 0));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawOval(x - TAMANIO_CASILLA / 2 - 5, y - TAMANIO_CASILLA / 2 - 5,
                TAMANIO_CASILLA + 10, TAMANIO_CASILLA + 10);

        g2d.setColor(new Color(255, 215, 0, 100));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawOval(x - TAMANIO_CASILLA / 2 - 8, y - TAMANIO_CASILLA / 2 - 8,
                TAMANIO_CASILLA + 16, TAMANIO_CASILLA + 16);
    }

    private void manejarClick(int mouseX, int mouseY) {
        // Verificar que el tablero esté habilitado
        if (!habilitado) {
            System.out.println("No es tu turno. Espera...");
            return;
        }

        // No permitir clicks si el juego terminó
        if (tablero != null && tablero.juegoTerminado()) {
            System.out.println("¡El juego ha terminado! No se pueden hacer más movimientos.");
            return;
        }

        if (tablero == null) {
            return;
        }

        double distanciaMinima = Double.MAX_VALUE;
        int filaSeleccionada = -1;
        int colSeleccionada = -1;

        // Buscar la casilla más cercana al click
        for (int fila = 0; fila <= 16; fila++) {
            for (int col = 5; col <= 19; col++) {
                if (tablero.existePosicion(fila, col)) {
                    Point p = obtenerCoordenadaPantalla(fila, col);

                    double distancia = Math.sqrt(
                            Math.pow(mouseX - p.x, 2) + Math.pow(mouseY - p.y, 2)
                    );

                    if (distancia < distanciaMinima && distancia <= TAMANIO_CASILLA + 5) {
                        distanciaMinima = distancia;
                        filaSeleccionada = fila;
                        colSeleccionada = col;
                    }
                }
            }
        }

        if (filaSeleccionada != -1) {
            procesarSeleccion(filaSeleccionada, colSeleccionada);
        }
    }

    private void procesarSeleccion(int fila, int col) {
        Posicion posicionClickeada = new Posicion(fila, col);

        if (casillaSelecionada == null) {
            // Primera selección - verificar que sea una ficha del jugador actual
            Ficha ficha = tablero.getFicha(fila, col);
            if (ficha != null && ficha.getPropietario() != null) {
                // Verificar que el jugador actual sea el del turno
                Jugador jugadorActual = tablero.getJugadorActual();
                if (jugadorActual != null
                        && ficha.getPropietario().equals(jugadorActual)) {

                    casillaSelecionada = posicionClickeada;
                    System.out.println("Ficha seleccionada: " + posicionClickeada
                            + " - Color: " + ficha.getColor());
                } else {
                    System.out.println("Esa ficha no es tuya o no es tu turno");
                    JOptionPane.showMessageDialog(this,
                            "Solo puedes mover tus propias fichas cuando sea tu turno",
                            "Movimiento no permitido",
                            JOptionPane.WARNING_MESSAGE);
                }
            } else {
                System.out.println("No hay ficha en esta posición");
            }
        } else {
            // Segunda selección - intentar mover
            System.out.println("Moviendo de " + casillaSelecionada + " a " + posicionClickeada);

            cliente.enviarMovimiento(
                    casillaSelecionada.getFila(),
                    casillaSelecionada.getColumna(),
                    fila,
                    col
            );

            casillaSelecionada = null;
        }

        repaint();
    }

    private Color obtenerColorFicha(String nombreColor) {
        if (nombreColor == null) {
            return COLOR_VACIO;
        }

        switch (nombreColor) {
            case "VERDE":
                return COLOR_VERDE;
            case "AZUL":
                return COLOR_AZUL;
            case "AMARILLO":
                return COLOR_AMARILLO;
            case "NARANJA":
                return COLOR_NARANJA;
            case "ROJO":
                return COLOR_ROJO;
            case "MORADO":
                return COLOR_MORADO;
            default:
                return COLOR_VACIO;
        }
    }

    /**
     * Habilita o deshabilita la interacción con el tablero
     */
    public void setHabilitado(boolean habilitado) {
        this.habilitado = habilitado;
        if (!habilitado) {
            casillaSelecionada = null;  // Limpiar selección si se deshabilita
            repaint();
        }
    }

    public boolean isHabilitado() {
        return habilitado;
    }
}
