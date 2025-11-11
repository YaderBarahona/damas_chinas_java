package interfaz;

import red.Cliente;
import javax.swing.*;
import java.awt.*;

/**
 * Ventana inicial del juego
 */
public class VentanaInicio extends JFrame {

    private JTextField txtNombre;
    private JTextField txtServidor;
    private JTextField txtPuerto;
    private JButton btnConectar;
    private JButton btnCrearServidor;
    private JButton btnEstadisticas;

    public VentanaInicio() {
        inicializarComponentes();
        configurarVentana();
    }

    private void inicializarComponentes() {
        // Panel principal
        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Título
        JLabel lblTitulo = new JLabel("DAMAS CHINAS");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 32));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitulo.setForeground(new Color(0, 102, 204));

        panelPrincipal.add(lblTitulo);
        panelPrincipal.add(Box.createRigidArea(new Dimension(0, 30)));

        // Panel de conexión
        JPanel panelConexion = new JPanel(new GridLayout(3, 2, 10, 10));
        panelConexion.setMaximumSize(new Dimension(400, 120));

        panelConexion.add(new JLabel("Nombre:"));
        txtNombre = new JTextField("Jugador1");
        panelConexion.add(txtNombre);

        panelConexion.add(new JLabel("Servidor:"));
        txtServidor = new JTextField("localhost");
        panelConexion.add(txtServidor);

        panelConexion.add(new JLabel("Puerto:"));
        txtPuerto = new JTextField("5000");
        panelConexion.add(txtPuerto);

        panelPrincipal.add(panelConexion);
        panelPrincipal.add(Box.createRigidArea(new Dimension(0, 20)));

        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout());

        btnConectar = new JButton("Conectar al Juego");
        btnConectar.setFont(new Font("Arial", Font.BOLD, 14));
        btnConectar.setBackground(new Color(46, 204, 113));
        btnConectar.setForeground(Color.WHITE);
        btnConectar.setFocusPainted(false);
        btnConectar.addActionListener(e -> conectarAlServidor());

        btnCrearServidor = new JButton("Crear Servidor");
        btnCrearServidor.setFont(new Font("Arial", Font.BOLD, 14));
        btnCrearServidor.setBackground(new Color(52, 152, 219));
        btnCrearServidor.setForeground(Color.WHITE);
        btnCrearServidor.setFocusPainted(false);
        btnCrearServidor.addActionListener(e -> crearServidor());

        btnEstadisticas = new JButton("Ver Estadísticas");
        btnEstadisticas.setFont(new Font("Arial", Font.BOLD, 14));
        btnEstadisticas.setBackground(new Color(155, 89, 182));
        btnEstadisticas.setForeground(Color.WHITE);
        btnEstadisticas.setFocusPainted(false);
        btnEstadisticas.addActionListener(e -> mostrarEstadisticas());

        panelBotones.add(btnConectar);
        panelBotones.add(btnCrearServidor);
        panelBotones.add(btnEstadisticas);

        panelPrincipal.add(panelBotones);

        add(panelPrincipal);
    }

    private void configurarVentana() {
        setTitle("Damas Chinas - Inicio");
        setSize(500, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    /**
     * Conecta al servidor y abre la ventana del juego
     */
    private void conectarAlServidor() {
        String nombre = txtNombre.getText().trim();
        String servidor = txtServidor.getText().trim();
        String puertoStr = txtPuerto.getText().trim();

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Por favor ingrese su nombre",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int puerto = Integer.parseInt(puertoStr);

            // Crear cliente y conectar
            Cliente cliente = new Cliente(servidor, puerto, nombre);

            if (cliente.isConectado()) {
                // Abrir sala de espera en lugar de ventana de juego
                VentanaSalaEspera ventanaSala = new VentanaSalaEspera(cliente, nombre);
                ventanaSala.setVisible(true);

                // Cerrar ventana de inicio
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "No se pudo conectar al servidor.\n"
                        + "Verifica que el servidor esté activo.",
                        "Error de Conexión",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Puerto inválido. Debe ser un número entre 1024 y 65535",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error al conectar: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Crea un nuevo servidor
     */
    private void crearServidor() {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Desea crear un servidor en este equipo?",
                "Crear Servidor",
                JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {
            // Iniciar servidor en un hilo separado
            new Thread(() -> {
                red.Servidor servidor = new red.Servidor();
                servidor.iniciar();
            }).start();

            JOptionPane.showMessageDialog(this,
                    "Servidor creado exitosamente en puerto 5000",
                    "Servidor Activo",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Muestra la ventana de estadísticas
     */
    private void mostrarEstadisticas() {
        VentanaEstadisticas ventanaStats = new VentanaEstadisticas();
        ventanaStats.setVisible(true);
    }

    /**
     * Método principal
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            VentanaInicio ventana = new VentanaInicio();
            ventana.setVisible(true);
        });
    }
}
