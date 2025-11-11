package red;

import logicaNegocio.*;
import control.ControladorJuego;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Servidor del juego de Damas Chinas
 * Con sincronización de sala de espera
 */
public class Servidor {
    
    private static final int PUERTO = 5000;
    private ServerSocket serverSocket;
    private List<ClienteHandler> clientes;
    private ControladorJuego controlador;
    private boolean ejecutando;
    
    public Servidor() {
        this.clientes = new CopyOnWriteArrayList<>();
        this.controlador = new ControladorJuego();
        this.ejecutando = false;
    }
    
    /**
     * Inicia el servidor
     */
    public void iniciar() {
        try {
            serverSocket = new ServerSocket(PUERTO);
            ejecutando = true;
            System.out.println("========================================");
            System.out.println("   SERVIDOR DAMAS CHINAS INICIADO");
            System.out.println("   Puerto: " + PUERTO);
            System.out.println("   Esperando jugadores...");
            System.out.println("========================================");
            
            // Hilo para aceptar conexiones
            Thread hiloAceptar = new Thread(() -> {
                while (ejecutando) {
                    try {
                        Socket socketCliente = serverSocket.accept();
                        System.out.println("\n[Servidor] Nuevo cliente conectado: " + 
                                         socketCliente.getInetAddress());
                        
                        // Crear handler para el cliente
                        ClienteHandler handler = new ClienteHandler(socketCliente, this);
                        clientes.add(handler);
                        
                        // Iniciar hilo del cliente
                        new Thread(handler).start();
                        
                        System.out.println("[Servidor] Clientes conectados: " + clientes.size());
                        
                    } catch (IOException e) {
                        if (ejecutando) {
                            System.err.println("[Servidor] Error aceptando cliente: " + e.getMessage());
                        }
                    }
                }
            });
            
            hiloAceptar.start();
            
        } catch (IOException e) {
            System.err.println("[Servidor] Error al iniciar servidor: " + e.getMessage());
        }
    }
    
    /**
     * Broadcast de mensaje a todos los clientes excepto el remitente
     */
    public void broadcastMensaje(Mensaje mensaje, ClienteHandler remitente) {
        for (ClienteHandler cliente : clientes) {
            if (cliente != remitente && cliente.isConectado()) {
                cliente.enviarMensaje(mensaje);
            }
        }
    }
    
    /**
     * Envía mensaje a todos incluyendo el remitente
     */
    public void broadcastATodos(Mensaje mensaje) {
        System.out.println("[Servidor] Broadcasting a " + clientes.size() + " clientes: " + mensaje.getTipo());
        for (ClienteHandler cliente : clientes) {
            if (cliente.isConectado()) {
                cliente.enviarMensaje(mensaje);
            }
        }
    }
    
    /**
     * Envía la lista actualizada de jugadores a todos los clientes
     */
    public void broadcastListaJugadores() {
        List<InfoJugadorSala> listaJugadores = new ArrayList<>();
        
        for (ClienteHandler cliente : clientes) {
            if (cliente.getJugador() != null) {
                InfoJugadorSala info = new InfoJugadorSala(
                    cliente.getJugador().getNombre(),
                    cliente.getJugador().getColor(),
                    cliente.getJugador().getColor() != null
                );
                listaJugadores.add(info);
            }
        }
        
        Mensaje mensaje = new Mensaje(TipoMensaje.LISTA_JUGADORES, 
                                      "Lista actualizada", 
                                      listaJugadores);
        broadcastATodos(mensaje);
        
        System.out.println("[Servidor] Lista de jugadores enviada: " + listaJugadores.size() + " jugadores");
    }
    
    /**
     * Elimina un cliente desconectado
     */
    public void removerCliente(ClienteHandler cliente) {
        clientes.remove(cliente);
        System.out.println("[Servidor] Cliente desconectado. Clientes actuales: " + clientes.size());
        
        // Notificar a los demás sobre la desconexión
        if (cliente.getJugador() != null) {
            Mensaje mensaje = new Mensaje(TipoMensaje.JUGADOR_DESCONECTADO,
                                         cliente.getJugador().getNombre());
            broadcastMensaje(mensaje, cliente);
            
            // Actualizar lista de jugadores
            broadcastListaJugadores();
        }
    }
    
    /**
     * Verifica si hay suficientes jugadores para iniciar
     */
    public boolean hayJugadoresSuficientes(int minimo) {
        return clientes.size() >= minimo;
    }
    
    /**
     * Obtiene el número de clientes conectados
     */
    public int getNumeroClientes() {
        return clientes.size();
    }
    
    /**
     * Obtiene la lista de jugadores conectados
     */
    public List<Jugador> obtenerJugadores() {
        List<Jugador> jugadores = new ArrayList<>();
        for (ClienteHandler cliente : clientes) {
            if (cliente.getJugador() != null) {
                jugadores.add(cliente.getJugador());
            }
        }
        System.out.println("[Servidor] Obteniendo jugadores: " + jugadores.size());
        return jugadores;
    }
    
    /**
     * Detiene el servidor
     */
    public void detener() {
        ejecutando = false;
        
        // Cerrar todas las conexiones de clientes
        for (ClienteHandler cliente : clientes) {
            cliente.cerrar();
        }
        
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("[Servidor] Error al cerrar servidor: " + e.getMessage());
        }
        
        System.out.println("[Servidor] Servidor detenido");
    }
    
    public ControladorJuego getControlador() {
        return controlador;
    }
    
    /**
     * Método principal para ejecutar el servidor
     */
    public static void main(String[] args) {
        Servidor servidor = new Servidor();
        servidor.iniciar();
        
        // Agregar hook para cerrar el servidor al salir
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n[Servidor] Cerrando servidor...");
            servidor.detener();
        }));
    }
}