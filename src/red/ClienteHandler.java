package red;

import logicaNegocio.*;
import java.io.*;
import java.net.Socket;
import java.util.List;

/**
 * Handler para cada cliente conectado con manejo de sala de espera
 * y validación de turnos
 */
public class ClienteHandler implements Runnable {

    private Socket socket;
    private Servidor servidor;
    private ObjectInputStream entrada;
    private ObjectOutputStream salida;
    private Jugador jugador;
    private boolean conectado;

    public ClienteHandler(Socket socket, Servidor servidor) {
        this.socket = socket;
        this.servidor = servidor;
        this.conectado = true;

        try {
            salida = new ObjectOutputStream(socket.getOutputStream());
            salida.flush();
            entrada = new ObjectInputStream(socket.getInputStream());

            System.out.println("[ClienteHandler] Streams creados correctamente");

        } catch (IOException e) {
            System.err.println("[ClienteHandler] Error al crear streams: " + e.getMessage());
        }
    }

    @Override
    public void run() {
        try {
            // Recibir nombre del jugador
            Mensaje mensajeInicial = (Mensaje) entrada.readObject();

            if (mensajeInicial.getTipo() == TipoMensaje.REGISTRO_JUGADOR) {
                String nombre = mensajeInicial.getContenido();
                jugador = new Jugador();
                jugador.setNombre(nombre);

                System.out.println("[ClienteHandler] Jugador registrado: " + nombre);

                // Confirmar registro
                Mensaje confirmacion = new Mensaje(
                        TipoMensaje.CONFIRMACION_REGISTRO,
                        "Bienvenido " + nombre
                );
                enviarMensaje(confirmacion);

                // Notificar a todos sobre el nuevo jugador y enviar lista actualizada
                servidor.broadcastListaJugadores();
            }

            // Bucle principal para recibir mensajes
            while (conectado) {
                Mensaje mensaje = (Mensaje) entrada.readObject();
                procesarMensaje(mensaje);
            }

        } catch (EOFException e) {
            System.out.println("[ClienteHandler] Cliente desconectado");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[ClienteHandler] Error: " + e.getMessage());
        } finally {
            cerrar();
        }
    }

    /**
     * Procesa los diferentes tipos de mensajes ACTUALIZADO con validación de
     * turnos
     */
    private void procesarMensaje(Mensaje mensaje) {
        System.out.println("[ClienteHandler] Procesando mensaje: " + mensaje.getTipo());

        switch (mensaje.getTipo()) {
            case MOVIMIENTO:
                procesarMovimiento(mensaje);
                break;

            case SELECCION_COLOR:
                procesarSeleccionColor(mensaje);
                break;

            case INICIAR_JUEGO:
                procesarIniciarJuego();
                break;

            case CHAT:
                servidor.broadcastMensaje(mensaje, this);
                break;

            case FIN_JUEGO:
                servidor.broadcastATodos(mensaje);
                break;

            default:
                System.out.println("[ClienteHandler] Mensaje no reconocido: " + mensaje.getTipo());
        }
    }

    /**
     * Procesa la selección de color
     */
    private void procesarSeleccionColor(Mensaje mensaje) {
        String colorSeleccionado = mensaje.getContenido();

        // Verificar que el color no esté ocupado
        List<Jugador> jugadores = servidor.obtenerJugadores();
        for (Jugador j : jugadores) {
            if (j != jugador && colorSeleccionado.equals(j.getColor())) {
                // Color ya ocupado
                Mensaje error = new Mensaje(TipoMensaje.ERROR,
                        "El color " + colorSeleccionado + " ya está ocupado");
                enviarMensaje(error);
                return;
            }
        }

        // Asignar color al jugador
        jugador.setColor(colorSeleccionado);
        System.out.println("[ClienteHandler] " + jugador.getNombre()
                + " seleccionó color: " + colorSeleccionado);

        // Notificar a todos sobre la selección
        Mensaje notificacion = new Mensaje(TipoMensaje.COLOR_SELECCIONADO,
                jugador.getNombre() + " seleccionó " + colorSeleccionado);
        servidor.broadcastATodos(notificacion);

        // Actualizar lista de jugadores
        servidor.broadcastListaJugadores();
    }

    /**
     * Procesa el movimiento con validación de turno
     */
    private void procesarMovimiento(Mensaje mensaje) {
        String[] partes = mensaje.getContenido().split(",");
        if (partes.length == 4) {
            try {
                int filaOrigen = Integer.parseInt(partes[0]);
                int colOrigen = Integer.parseInt(partes[1]);
                int filaDestino = Integer.parseInt(partes[2]);
                int colDestino = Integer.parseInt(partes[3]);

                Posicion origen = new Posicion(filaOrigen, colOrigen);
                Posicion destino = new Posicion(filaDestino, colDestino);

                // VALIDACIÓN: Verificar que es el turno de este jugador
                Jugador jugadorTurnoActual = servidor.getControlador().getJugadorTurnoActual();

                if (jugadorTurnoActual == null || !jugadorTurnoActual.getNombre().equals(jugador.getNombre())) {
                    System.out.println("[ClienteHandler] Movimiento rechazado: No es el turno de " + jugador.getNombre());
                    Mensaje error = new Mensaje(TipoMensaje.ERROR,
                            "No es tu turno. Turno actual: "
                            + (jugadorTurnoActual != null ? jugadorTurnoActual.getNombre() : "N/A"));
                    enviarMensaje(error);
                    return;
                }

                System.out.println("[ClienteHandler] Movimiento de " + jugador.getNombre()
                        + ": " + origen + " -> " + destino);

                boolean movido = servidor.getControlador()
                        .procesarMovimiento(origen, destino);

                if (movido) {
                    System.out.println("[ClienteHandler] Movimiento válido, enviando actualización");

                    // Enviar actualización a todos
                    Tablero tablero = servidor.getControlador().getTablero();
                    Mensaje actualizacion = new Mensaje(
                            TipoMensaje.ACTUALIZAR_TABLERO,
                            "Tablero actualizado",
                            tablero
                    );
                    servidor.broadcastATodos(actualizacion);

                    // Verificar si hay ganador
                    Jugador ganador = tablero.obtenerGanador();
                    if (ganador != null) {
                        System.out.println("[ClienteHandler] ¡¡¡GANADOR: " + ganador.getNombre() + "!!!");
                        Mensaje finJuego = new Mensaje(TipoMensaje.FIN_JUEGO, ganador.getNombre());
                        servidor.broadcastATodos(finJuego);
                    } else {
                        // Notificar cambio de turno
                        Jugador siguiente = servidor.getControlador().getJugadorTurnoActual();
                        Mensaje turno = new Mensaje(
                                TipoMensaje.CAMBIO_TURNO,
                                siguiente.getNombre()
                        );
                        servidor.broadcastATodos(turno);
                    }
                } else {
                    System.out.println("[ClienteHandler] Movimiento inválido");
                    Mensaje error = new Mensaje(TipoMensaje.ERROR,
                            "Movimiento no válido según las reglas del juego");
                    enviarMensaje(error);
                }
            } catch (Exception e) {
                System.err.println("[ClienteHandler] Error procesando movimiento: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void procesarIniciarJuego() {
        System.out.println("[ClienteHandler] Iniciando juego...");

        if (servidor.hayJugadoresSuficientes(2)) {
            try {
                // 1. validar colores
                List<Jugador> jugadores = servidor.obtenerJugadores();
                for (Jugador j : jugadores) {
                    if (j.getColor() == null) {
                        Mensaje error = new Mensaje(
                                TipoMensaje.ERROR,
                                "Todos los jugadores deben seleccionar un color antes de iniciar"
                        );
                        enviarMensaje(error);
                        return;
                    }
                }

                System.out.println("[ClienteHandler] Jugadores conectados: " + jugadores.size());

                // 2. inicializar partida
                servidor.getControlador().iniciarNuevaPartida(jugadores);
                System.out.println("[ClienteHandler] Partida inicializada");

                Tablero tablero = servidor.getControlador().getTablero();
                if (tablero != null) {

                    // 3. primero avisamos que el juego inicia
                    Mensaje msgInicio = new Mensaje(TipoMensaje.INICIAR_JUEGO, "Juego iniciado");
                    servidor.broadcastATodos(msgInicio);

                    // 4. luego mandamos el tablero inicial ya listo
                    Mensaje msgTablero = new Mensaje(
                            TipoMensaje.ACTUALIZAR_TABLERO,
                            "Tablero inicial",
                            tablero
                    );
                    servidor.broadcastATodos(msgTablero);

                    // 5. y por último avisamos de quién es el turno
                    Jugador primero = servidor.getControlador().getJugadorTurnoActual();
                    if (primero != null) {
                        Mensaje turno = new Mensaje(
                                TipoMensaje.CAMBIO_TURNO,
                                primero.getNombre()
                        );
                        servidor.broadcastATodos(turno);
                        System.out.println("[ClienteHandler] Turno inicial: " + primero.getNombre());
                    }

                } else {
                    System.err.println("[ClienteHandler] ERROR: Tablero es null!");
                }

            } catch (Exception e) {
                System.err.println("[ClienteHandler] Error al iniciar juego: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.out.println("[ClienteHandler] No hay suficientes jugadores");
            Mensaje error = new Mensaje(
                    TipoMensaje.ERROR,
                    "Se necesitan al menos 2 jugadores para iniciar"
            );
            enviarMensaje(error);
        }
    }

    /**
     * Envía un mensaje al cliente
     */
    public void enviarMensaje(Mensaje mensaje) {
        try {
            if (salida != null) {
                salida.writeObject(mensaje);
                salida.flush();
                salida.reset();
                System.out.println("[ClienteHandler] Mensaje enviado a "
                        + (jugador != null ? jugador.getNombre() : "cliente")
                        + ": " + mensaje.getTipo());
            }
        } catch (IOException e) {
            System.err.println("[ClienteHandler] Error al enviar mensaje: " + e.getMessage());
            cerrar();
        }
    }

    /**
     * Cierra la conexión del cliente
     */
    public void cerrar() {
        conectado = false;

        try {
            if (entrada != null) {
                entrada.close();
            }
            if (salida != null) {
                salida.close();
            }
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }

            servidor.removerCliente(this);

        } catch (IOException e) {
            System.err.println("[ClienteHandler] Error al cerrar cliente: " + e.getMessage());
        }
    }

    public Jugador getJugador() {
        return jugador;
    }

    public boolean isConectado() {
        return conectado;
    }
}
