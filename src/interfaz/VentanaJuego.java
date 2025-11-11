package interfaz;

import red.*;
import logicaNegocio.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Ventana principal del juego
 */
public class VentanaJuego extends JFrame implements Cliente.ClienteListener {
    
    private Cliente cliente;
    private String nombreJugador;
    private PanelTablero panelTablero;
    private JLabel lblTurno;
    private JLabel lblJugador;
    private JTextArea areaChat;
    private JTextField txtChat;
    private JButton btnIniciar;
    
    private String jugadorTurnoActual = "";
    
    public VentanaJuego(Cliente cliente, String nombreJugador) {
        this.cliente = cliente;
        this.nombreJugador = nombreJugador;
        this.cliente.setListener(this);
        
        inicializarComponentes();
        configurarVentana();
    }
    
    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        
        // Panel superior
        JPanel panelSuperior = new JPanel(new GridLayout(1, 2, 10, 0));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelSuperior.setBackground(new Color(240, 240, 240));
        
        lblJugador = new JLabel("Jugador: " + nombreJugador);
        lblJugador.setFont(new Font("Arial", Font.BOLD, 14));
        
        lblTurno = new JLabel("Esperando inicio del juego...");
        lblTurno.setFont(new Font("Arial", Font.BOLD, 14));
        lblTurno.setHorizontalAlignment(SwingConstants.CENTER);
        
        panelSuperior.add(lblJugador);
        panelSuperior.add(lblTurno);
        
        // Panel central - Tablero
        panelTablero = new PanelTablero(cliente, nombreJugador);
        panelTablero.setPreferredSize(new Dimension(700, 700));
        
        // Panel lateral - Chat e información
        JPanel panelLateral = new JPanel(new BorderLayout());
        panelLateral.setPreferredSize(new Dimension(250, 0));
        panelLateral.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Chat
        JLabel lblChat = new JLabel("Chat:");
        lblChat.setFont(new Font("Arial", Font.BOLD, 12));
        
        areaChat = new JTextArea();
        areaChat.setEditable(false);
        areaChat.setLineWrap(true);
        areaChat.setWrapStyleWord(true);
        JScrollPane scrollChat = new JScrollPane(areaChat);
        scrollChat.setPreferredSize(new Dimension(230, 300));
        
        txtChat = new JTextField();
        txtChat.addActionListener(e -> enviarMensajeChat());
        
        JButton btnEnviar = new JButton("Enviar");
        btnEnviar.addActionListener(e -> enviarMensajeChat());
        
        JPanel panelChatInput = new JPanel(new BorderLayout(5, 0));
        panelChatInput.add(txtChat, BorderLayout.CENTER);
        panelChatInput.add(btnEnviar, BorderLayout.EAST);
        
        JPanel panelChatCompleto = new JPanel(new BorderLayout(0, 5));
        panelChatCompleto.add(lblChat, BorderLayout.NORTH);
        panelChatCompleto.add(scrollChat, BorderLayout.CENTER);
        panelChatCompleto.add(panelChatInput, BorderLayout.SOUTH);
        
        // Panel de ayuda
        JPanel panelAyuda = new JPanel(new BorderLayout());
        panelAyuda.setBorder(BorderFactory.createTitledBorder("Instrucciones"));
        
        JTextArea areaAyuda = new JTextArea();
        areaAyuda.setEditable(false);
        areaAyuda.setLineWrap(true);
        areaAyuda.setWrapStyleWord(true);
        areaAyuda.setFont(new Font("Arial", Font.PLAIN, 10));
        areaAyuda.setText(
            "MOVIMIENTOS:\n" +
            "• Click en tu ficha\n" +
            "• Click en destino válido\n\n" +
            "REGLAS:\n" +
            "• Casilla adyacente vacía\n" +
            "• Saltar sobre fichas\n" +
            "• Llevar 10 fichas al\n" +
            "  triángulo opuesto\n\n" +
            "Solo puedes mover\n" +
            "en TU TURNO"
        );
        JScrollPane scrollAyuda = new JScrollPane(areaAyuda);
        scrollAyuda.setPreferredSize(new Dimension(230, 150));
        
        panelAyuda.add(scrollAyuda, BorderLayout.CENTER);
        
        panelLateral.add(panelChatCompleto, BorderLayout.CENTER);
        panelLateral.add(panelAyuda, BorderLayout.SOUTH);
        
        add(panelSuperior, BorderLayout.NORTH);
        add(panelTablero, BorderLayout.CENTER);
        add(panelLateral, BorderLayout.EAST);
    }
    
    private void configurarVentana() {
        setTitle("Damas Chinas - " + nombreJugador);
        setSize(1000, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cliente.desconectar();
            }
        });
    }
    
    private void enviarMensajeChat() {
        String mensaje = txtChat.getText().trim();
        if (!mensaje.isEmpty()) {
            cliente.enviarChat(mensaje);
            txtChat.setText("");
        }
    }
    
    private void agregarMensajeChat(String mensaje) {
        areaChat.append(mensaje + "\n");
        areaChat.setCaretPosition(areaChat.getDocument().getLength());
    }
    
    /**
     * Actualiza el indicador de turno
     */
    private void actualizarTurno(String nombreJugadorTurno) {
        this.jugadorTurnoActual = nombreJugadorTurno;
        
        if (nombreJugadorTurno.equals(nombreJugador)) {
            lblTurno.setText(">>> TU TURNO <<<");
            lblTurno.setForeground(new Color(0, 150, 0));
            lblTurno.setFont(new Font("Arial", Font.BOLD, 16));
            
            // Habilitar interacción en el tablero
            panelTablero.setHabilitado(true);
        } else {
            lblTurno.setText("Turno de: " + nombreJugadorTurno);
            lblTurno.setForeground(Color.BLACK);
            lblTurno.setFont(new Font("Arial", Font.BOLD, 14));
            
            // Deshabilitar interacción en el tablero
            panelTablero.setHabilitado(false);
        }
    }
    
    /**
     * Verifica si es el turno de este jugador
     */
    public boolean esMiTurno() {
        return jugadorTurnoActual.equals(nombreJugador);
    }
    
    @Override
    public void onMensajeRecibido(Mensaje mensaje) {
        SwingUtilities.invokeLater(() -> {
            switch (mensaje.getTipo()) {
                case CHAT:
                    agregarMensajeChat(mensaje.getContenido());
                    break;
                    
                case INICIAR_JUEGO:
                    lblTurno.setText("¡Juego iniciado!");
                    agregarMensajeChat("Sistema: El juego ha comenzado");
                    break;
                    
                case ACTUALIZAR_TABLERO:
                    System.out.println("[VentanaJuego] Recibida actualización del tablero");
                    if (mensaje.getDatos() instanceof Tablero) {
                        Tablero tableroActualizado = (Tablero) mensaje.getDatos();
                        panelTablero.repintarTablero(tableroActualizado);
                    }
                    break;
                    
                case CAMBIO_TURNO:
                    actualizarTurno(mensaje.getContenido());
                    agregarMensajeChat("Turno de: " + mensaje.getContenido());
                    break;
                    
                case FIN_JUEGO:
                    panelTablero.setHabilitado(false);
                    JOptionPane.showMessageDialog(this,
                        "¡Ganador: " + mensaje.getContenido() + "!",
                        "Fin del Juego",
                        JOptionPane.INFORMATION_MESSAGE);
                    agregarMensajeChat("=== JUEGO TERMINADO ===");
                    agregarMensajeChat("¡Ganador: " + mensaje.getContenido() + "!");
                    break;
                    
                case ERROR:
                    JOptionPane.showMessageDialog(this,
                        mensaje.getContenido(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                    break;
            }
        });
    }
    
    @Override
    public void onTableroActualizado(Tablero tablero) {
        SwingUtilities.invokeLater(() -> {
            panelTablero.repintarTablero(tablero);
        });
    }
    
    @Override
    public void onDesconectado() {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this,
                "Desconectado del servidor",
                "Desconexión",
                JOptionPane.WARNING_MESSAGE);
            dispose();
        });
    }
}