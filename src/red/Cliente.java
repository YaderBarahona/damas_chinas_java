package red;

import logicaNegocio.Tablero;
import java.io.*;
import java.net.Socket;

/**
 * Cliente del juego de Damas Chinas
 */
public class Cliente {
    
    private Socket socket;
    private ObjectOutputStream salida;
    private ObjectInputStream entrada;
    private String nombreJugador;
    private boolean conectado;
    private ClienteListener listener;
    
    public Cliente(String servidor, int puerto, String nombreJugador) {
        this.nombreJugador = nombreJugador;
        this.conectado = false;
        
        try {
            socket = new Socket(servidor, puerto);
            
            salida = new ObjectOutputStream(socket.getOutputStream());
            salida.flush();
            entrada = new ObjectInputStream(socket.getInputStream());
            
            conectado = true;
            System.out.println("Conectado al servidor");
            
            // Enviar registro del jugador
            enviarMensaje(new Mensaje(TipoMensaje.REGISTRO_JUGADOR, nombreJugador));
            
            // Iniciar hilo para recibir mensajes
            iniciarHiloRecepcion();
            
        } catch (IOException e) {
            System.err.println("Error al conectar con servidor: " + e.getMessage());
        }
    }
    
    /**
     * Inicia un hilo para escuchar mensajes del servidor
     */
    private void iniciarHiloRecepcion() {
        Thread hiloRecepcion = new Thread(() -> {
            try {
                while (conectado) {
                    Mensaje mensaje = (Mensaje) entrada.readObject();
                    procesarMensaje(mensaje);
                }
            } catch (EOFException e) {
                System.out.println("Desconectado del servidor");
            } catch (IOException | ClassNotFoundException e) {
                if (conectado) {
                    System.err.println("Error al recibir mensaje: " + e.getMessage());
                }
            } finally {
                desconectar();
            }
        });
        
        hiloRecepcion.setDaemon(true);
        hiloRecepcion.start();
    }
    
    /**
     * Procesa mensajes recibidos del servidor
     */
    private void procesarMensaje(Mensaje mensaje) {
        System.out.println("[Cliente] Mensaje recibido: " + mensaje.getTipo());
        
        if (listener != null) {
            // Manejar actualización del tablero
            if (mensaje.getTipo() == TipoMensaje.ACTUALIZAR_TABLERO) {
                System.out.println("[Cliente] Procesando actualización del tablero...");
                if (mensaje.getDatos() instanceof Tablero) {
                    Tablero tablero = (Tablero) mensaje.getDatos();
                    System.out.println("[Cliente] Tablero recibido con " + 
                                     (tablero.getJugadores() != null ? tablero.getJugadores().size() : 0) + 
                                     " jugadores");
                    listener.onTableroActualizado(tablero);
                } else {
                    System.err.println("[Cliente] ERROR: getDatos() no es un Tablero!");
                }
            }
            
            listener.onMensajeRecibido(mensaje);
        }
    }
    
    /**
     * Envía un mensaje al servidor
     */
    public void enviarMensaje(Mensaje mensaje) {
        try {
            if (conectado && salida != null) {
                salida.writeObject(mensaje);
                salida.flush();
            }
        } catch (IOException e) {
            System.err.println("Error al enviar mensaje: " + e.getMessage());
            desconectar();
        }
    }
    
    /**
     * Envía un movimiento al servidor
     */
    public void enviarMovimiento(int filaOrigen, int colOrigen, 
                                 int filaDestino, int colDestino) {
        String movimiento = String.format("%d,%d,%d,%d", 
            filaOrigen, colOrigen, filaDestino, colDestino);
        
        Mensaje mensaje = new Mensaje(TipoMensaje.MOVIMIENTO, movimiento);
        enviarMensaje(mensaje);
    }
    
    /**
     * Selecciona un color para el jugador
     */
    public void seleccionarColor(String color) {
        Mensaje mensaje = new Mensaje(TipoMensaje.SELECCION_COLOR, color);
        enviarMensaje(mensaje);
    }
    
    /**
     * Solicita iniciar el juego
     */
    public void iniciarJuego() {
        Mensaje mensaje = new Mensaje(TipoMensaje.INICIAR_JUEGO, "");
        enviarMensaje(mensaje);
    }
    
    /**
     * Envía un mensaje de chat
     */
    public void enviarChat(String mensaje) {
        Mensaje msg = new Mensaje(TipoMensaje.CHAT, 
            nombreJugador + ": " + mensaje);
        enviarMensaje(msg);
    }
    
    /**
     * Recibe actualización del tablero (llamado por Observer)
     */
    public void recibirActualizacionTablero(Tablero tablero) {
        // Notificar a la interfaz gráfica
        if (listener != null) {
            listener.onTableroActualizado(tablero);
        }
    }
    
    /**
     * Desconecta del servidor
     */
    public void desconectar() {
        conectado = false;
        
        try {
            if (entrada != null) entrada.close();
            if (salida != null) salida.close();
            if (socket != null && !socket.isClosed()) socket.close();
            
            System.out.println("Desconectado");
            
        } catch (IOException e) {
            System.err.println("Error al desconectar: " + e.getMessage());
        }
    }
    
    public boolean isConectado() {
        return conectado;
    }
    
    public void setListener(ClienteListener listener) {
        this.listener = listener;
    }
    
    /**
     * Interface para notificar eventos al cliente
     */
    public interface ClienteListener {
        void onMensajeRecibido(Mensaje mensaje);
        void onTableroActualizado(Tablero tablero);
        void onDesconectado();
    }
}