package interfaz;

import red.*;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import logicaNegocio.Tablero;

/**
 * Ventana de sala de espera donde los jugadores seleccionan color
 * Con sincronización de jugadores
 */
public class VentanaSalaEspera extends JFrame implements Cliente.ClienteListener {

    private Cliente cliente;
    private String nombreJugador;
    private JComboBox<String> comboColores;
    private JButton btnConfirmar;
    private JButton btnIniciar;
    private JTextArea areaJugadores;
    private JLabel lblEstado;

    private static final String[] COLORES = {
        "VERDE", "AZUL", "AMARILLO", "NARANJA", "ROJO", "MORADO"
    };

    private Set<String> coloresOcupados;
    private boolean colorConfirmado;
    private List<InfoJugadorSala> jugadoresConectados;

    public VentanaSalaEspera(Cliente cliente, String nombreJugador) {
        this.cliente = cliente;
        this.nombreJugador = nombreJugador;
        this.coloresOcupados = new HashSet<>();
        this.colorConfirmado = false;
        this.jugadoresConectados = new ArrayList<>();

        // Registrar este objeto como listener del cliente
        this.cliente.setListener(this);

        inicializarComponentes();
        configurarVentana();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));

        // Panel superior - Título
        JPanel panelSuperior = new JPanel();
        panelSuperior.setBackground(new Color(70, 130, 180));
        JLabel lblTitulo = new JLabel("SALA DE ESPERA");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitulo.setForeground(Color.WHITE);
        panelSuperior.add(lblTitulo);

        // Panel central
        JPanel panelCentral = new JPanel(new BorderLayout(10, 10));
        panelCentral.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Sección de selección de color
        JPanel panelColor = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelColor.setBorder(BorderFactory.createTitledBorder("Selecciona tu color"));

        JLabel lblColor = new JLabel("Color: ");
        lblColor.setFont(new Font("Arial", Font.BOLD, 14));

        comboColores = new JComboBox<>(COLORES);
        comboColores.setFont(new Font("Arial", Font.PLAIN, 14));
        comboColores.setPreferredSize(new Dimension(150, 30));

        btnConfirmar = new JButton("Confirmar Color");
        btnConfirmar.setBackground(new Color(46, 204, 113));
        btnConfirmar.setForeground(Color.WHITE);
        btnConfirmar.setFocusPainted(false);
        btnConfirmar.addActionListener(e -> confirmarColor());

        panelColor.add(lblColor);
        panelColor.add(comboColores);
        panelColor.add(btnConfirmar);

        // Lista de jugadores conectados
        JPanel panelJugadores = new JPanel(new BorderLayout(5, 5));
        panelJugadores.setBorder(BorderFactory.createTitledBorder("Jugadores conectados"));

        areaJugadores = new JTextArea(10, 30);
        areaJugadores.setEditable(false);
        areaJugadores.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollJugadores = new JScrollPane(areaJugadores);

        panelJugadores.add(scrollJugadores, BorderLayout.CENTER);

        panelCentral.add(panelColor, BorderLayout.NORTH);
        panelCentral.add(panelJugadores, BorderLayout.CENTER);

        // Panel inferior - Botones y estado
        JPanel panelInferior = new JPanel(new BorderLayout(10, 10));
        panelInferior.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        lblEstado = new JLabel("Selecciona un color para continuar");
        lblEstado.setFont(new Font("Arial", Font.ITALIC, 12));
        lblEstado.setForeground(new Color(200, 0, 0));

        btnIniciar = new JButton("INICIAR JUEGO");
        btnIniciar.setFont(new Font("Arial", Font.BOLD, 16));
        btnIniciar.setBackground(new Color(231, 76, 60));
        btnIniciar.setForeground(Color.WHITE);
        btnIniciar.setFocusPainted(false);
        btnIniciar.setEnabled(false);
        btnIniciar.addActionListener(e -> iniciarJuego());

        panelInferior.add(lblEstado, BorderLayout.NORTH);
        panelInferior.add(btnIniciar, BorderLayout.CENTER);

        add(panelSuperior, BorderLayout.NORTH);
        add(panelCentral, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);
    }

    private void configurarVentana() {
        setTitle("Sala de Espera - " + nombreJugador);
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    /**
     * Confirma el color seleccionado
     */
    private void confirmarColor() {
        String colorSeleccionado = (String) comboColores.getSelectedItem();

        if (coloresOcupados.contains(colorSeleccionado)) {
            JOptionPane.showMessageDialog(this,
                    "Este color ya está siendo usado por otro jugador.\nPor favor selecciona otro color.",
                    "Color no disponible",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Enviar selección al servidor
        cliente.seleccionarColor(colorSeleccionado);

        // Actualizar UI
        colorConfirmado = true;
        comboColores.setEnabled(false);
        btnConfirmar.setEnabled(false);
        lblEstado.setText("Color confirmado: " + colorSeleccionado);
        lblEstado.setForeground(new Color(0, 150, 0));

        // Habilitar botón de iniciar si hay suficientes jugadores
        verificarCondicionesInicio();

        JOptionPane.showMessageDialog(this,
                "Color " + colorSeleccionado + " confirmado.\nEspera a que otros jugadores se unan.",
                "Confirmación",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Actualiza la lista de jugadores con datos del servidor
     */
    public void actualizarListaJugadores(List<InfoJugadorSala> jugadores) {
        this.jugadoresConectados = new ArrayList<>(jugadores);

        // Actualizar colores ocupados
        coloresOcupados.clear();
        for (InfoJugadorSala info : jugadores) {
            if (info.isColorConfirmado()) {
                coloresOcupados.add(info.getColor());
            }
        }

        // Construir texto para mostrar
        StringBuilder sb = new StringBuilder();
        sb.append("Jugadores conectados: ").append(jugadores.size()).append("\n");
        sb.append("═════════════════════════════════\n");
        sb.append(String.format("%-20s %-15s\n", "Nombre", "Color"));
        sb.append("─────────────────────────────────\n");

        for (InfoJugadorSala info : jugadores) {
            String marcador = info.getNombre().equals(nombreJugador) ? " (Tú)" : "";
            String colorTexto = info.isColorConfirmado() ? info.getColor() : "Sin confirmar";
            sb.append(String.format("%-20s %-15s\n",
                    info.getNombre() + marcador,
                    colorTexto));
        }

        sb.append("═════════════════════════════════\n");
        sb.append("Mínimo 2 jugadores para iniciar");

        areaJugadores.setText(sb.toString());

        // Verificar condiciones de inicio
        verificarCondicionesInicio();
    }

    /**
     * Verifica si se puede iniciar el juego
     */
    private void verificarCondicionesInicio() {
        // Habilitar si:
        // - El color está confirmado
        // - Hay al menos 2 jugadores
        // - Todos los jugadores han confirmado color

        if (!colorConfirmado) {
            btnIniciar.setEnabled(false);
            return;
        }

        if (jugadoresConectados.size() < 2) {
            btnIniciar.setEnabled(false);
            lblEstado.setText("Esperando más jugadores... (mínimo 2)");
            lblEstado.setForeground(new Color(200, 100, 0));
            return;
        }

        // Verificar que todos tengan color confirmado
        boolean todosConfirmados = true;
        for (InfoJugadorSala info : jugadoresConectados) {
            if (!info.isColorConfirmado()) {
                todosConfirmados = false;
                break;
            }
        }

        if (todosConfirmados) {
            btnIniciar.setEnabled(true);
            lblEstado.setText("¡Listos para jugar! Presiona INICIAR JUEGO");
            lblEstado.setForeground(new Color(0, 150, 0));
        } else {
            btnIniciar.setEnabled(false);
            lblEstado.setText("Esperando que todos confirmen sus colores...");
            lblEstado.setForeground(new Color(200, 100, 0));
        }
    }

    /**
     * Inicia el juego
     */
    private void iniciarJuego() {
        cliente.iniciarJuego();
    }

    // ============================================================
    // IMPLEMENTACIÓN DE Cliente.ClienteListener
    // ============================================================
    @Override
    public void onMensajeRecibido(Mensaje mensaje) {
        SwingUtilities.invokeLater(() -> {
            switch (mensaje.getTipo()) {
                case LISTA_JUGADORES:
                    // Recibir lista actualizada de jugadores
                    if (mensaje.getDatos() instanceof List) {
                        @SuppressWarnings("unchecked")
                        List<InfoJugadorSala> lista = (List<InfoJugadorSala>) mensaje.getDatos();
                        actualizarListaJugadores(lista);
                    }
                    break;

                case COLOR_SELECCIONADO:
                    // Otro jugador seleccionó un color
                    JOptionPane.showMessageDialog(this,
                            mensaje.getContenido(),
                            "Actualización",
                            JOptionPane.INFORMATION_MESSAGE);
                    break;

                case INICIAR_JUEGO:
                    // El juego ha iniciado, abrir ventana de juego
                    VentanaJuego ventanaJuego = new VentanaJuego(cliente, nombreJugador);
                    ventanaJuego.setVisible(true);
                    this.dispose();
                    break;

                case ERROR:
                    // Mostrar error
                    JOptionPane.showMessageDialog(this,
                            mensaje.getContenido(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    break;

                default:
                    break;
            }
        });
    }

    @Override
    public void onTableroActualizado(Tablero tablero) {
        // No aplica en sala de espera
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
