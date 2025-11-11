package interfaz;

import control.GestorPartidas;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Ventana para mostrar estadísticas e historial de partidas
 */
public class VentanaEstadisticas extends JFrame {
    
    private GestorPartidas gestor;
    private JTable tablaHistorial;
    private JTable tablaEstadisticas;
    private JLabel lblRecordHolder;
    private JTextArea areaDetalles;
    
    public VentanaEstadisticas() {
        this.gestor = new GestorPartidas();
        inicializarComponentes();
        configurarVentana();
        cargarDatos();
    }
    
    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        
        // Panel superior - Record Holder
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBorder(BorderFactory.createTitledBorder("🏆 Record Holder"));
        panelSuperior.setBackground(new Color(255, 215, 0, 50));
        
        lblRecordHolder = new JLabel("Cargando...");
        lblRecordHolder.setFont(new Font("Arial", Font.BOLD, 18));
        lblRecordHolder.setHorizontalAlignment(SwingConstants.CENTER);
        lblRecordHolder.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        panelSuperior.add(lblRecordHolder, BorderLayout.CENTER);
        
        // Panel con pestañas
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Pestaña 1: Historial de Partidas
        JPanel panelHistorial = crearPanelHistorial();
        tabbedPane.addTab("Historial de Partidas", panelHistorial);
        
        // Pestaña 2: Estadísticas de Jugadores
        JPanel panelEstadisticas = crearPanelEstadisticas();
        tabbedPane.addTab("Estadísticas", panelEstadisticas);
        
        // Panel inferior - Detalles
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setBorder(BorderFactory.createTitledBorder("Detalles de la Partida"));
        
        areaDetalles = new JTextArea(8, 40);
        areaDetalles.setEditable(false);
        areaDetalles.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollDetalles = new JScrollPane(areaDetalles);
        
        panelInferior.add(scrollDetalles, BorderLayout.CENTER);
        
        // Agregar componentes
        add(panelSuperior, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);
    }
    
    /**
     * Crea el panel de historial de partidas
     */
    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Columnas de la tabla
        String[] columnas = {"ID", "Fecha Inicio", "Fecha Fin", "Jugadores", "Ganador"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaHistorial = new JTable(modelo);
        tablaHistorial.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaHistorial.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDetallesPartida();
            }
        });
        
        JScrollPane scroll = new JScrollPane(tablaHistorial);
        panel.add(scroll, BorderLayout.CENTER);
        
        // Botón de actualizar
        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.addActionListener(e -> cargarHistorial());
        
        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBoton.add(btnActualizar);
        panel.add(panelBoton, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * Crea el panel de estadísticas
     */
    private JPanel crearPanelEstadisticas() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Columnas de la tabla
        String[] columnas = {"Ranking", "Jugador", "Partidas Ganadas"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaEstadisticas = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tablaEstadisticas);
        panel.add(scroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void configurarVentana() {
        setTitle("Estadísticas - Damas Chinas");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }
    
    /**
     * Carga todos los datos
     */
    private void cargarDatos() {
        cargarRecordHolder();
        cargarHistorial();
        cargarEstadisticas();
    }
    
    /**
     * Carga el record holder
     */
    private void cargarRecordHolder() {
        Map<String, Object> record = gestor.obtenerRecordHolder();
        
        if (record != null) {
            String nombre = (String) record.get("nombre");
            int victorias = (int) record.get("partidas_ganadas");
            
            lblRecordHolder.setText(String.format(
                "🏆 %s - %d Victoria%s",
                nombre,
                victorias,
                victorias != 1 ? "s" : ""
            ));
        } else {
            lblRecordHolder.setText("No hay partidas registradas aún");
        }
    }
    
    /**
     * Carga el historial de partidas
     */
    private void cargarHistorial() {
        DefaultTableModel modelo = (DefaultTableModel) tablaHistorial.getModel();
        modelo.setRowCount(0); // Limpiar tabla
        
        List<Map<String, Object>> historial = gestor.obtenerHistorial();
        
        for (Map<String, Object> partida : historial) {
            Object[] fila = {
                partida.get("id_partida"),
                partida.get("fecha_inicio"),
                partida.get("fecha_fin"),
                partida.get("num_jugadores"),
                partida.get("ganador")
            };
            modelo.addRow(fila);
        }
    }
    
    /**
     * Carga las estadísticas de jugadores
     */
    private void cargarEstadisticas() {
        DefaultTableModel modelo = (DefaultTableModel) tablaEstadisticas.getModel();
        modelo.setRowCount(0); // Limpiar tabla
        
        List<Map<String, Object>> stats = gestor.obtenerEstadisticas();
        
        for (Map<String, Object> stat : stats) {
            Object[] fila = {
                stat.get("ranking"),
                stat.get("nombre"),
                stat.get("partidas_ganadas")
            };
            modelo.addRow(fila);
        }
    }
    
    /**
     * Muestra los detalles de la partida seleccionada
     */
    private void mostrarDetallesPartida() {
        int filaSeleccionada = tablaHistorial.getSelectedRow();
        
        if (filaSeleccionada >= 0) {
            int idPartida = (int) tablaHistorial.getValueAt(filaSeleccionada, 0);
            String reporte = gestor.generarReportePartida(idPartida);
            areaDetalles.setText(reporte);
        }
    }
}