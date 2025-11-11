# Diagrama UML - Sistema de Damas Chinas (Código Mermaid)

## Instrucciones de Uso

Puedes visualizar este diagrama de 3 formas:

1. **GitHub:** Pega este código en un archivo `.md` en GitHub y se renderizará automáticamente
2. **Mermaid Live Editor:** Copia el código y pégalo en https://mermaid.live
3. **VS Code:** Instala la extensión "Markdown Preview Mermaid Support"

---

## Diagrama Completo

```mermaid
classDiagram
    %% ========================================
    %% PAQUETE INTERFAZ
    %% ========================================
    namespace interfaz {
        class VentanaInicio {
            -JTextField txtNombre
            -JTextField txtServidor
            -JTextField txtPuerto
            -JButton btnConectar
            -JButton btnCrearServidor
            -JButton btnEstadisticas
            +VentanaInicio()
            -inicializarComponentes() void
            -conectarAlServidor() void
            -crearServidor() void
            -mostrarEstadisticas() void
            +main(String[]) void
        }

        class VentanaSalaEspera {
            -Cliente cliente
            -String nombreJugador
            -JPanel panelJugadores
            -JComboBox comboColores
            -JButton btnIniciar
            -List~InfoJugadorSala~ jugadoresConectados
            +VentanaSalaEspera(Cliente, String)
            -inicializarComponentes() void
            -elegirColor() void
            -iniciarJuego() void
            +actualizarListaJugadores(List) void
        }

        class VentanaJuego {
            -Cliente cliente
            -ControladorJuego controlador
            -PanelTablero panelTablero
            -JLabel lblTurno
            -Tablero tablero
            +VentanaJuego(Cliente)
            +actualizarTablero(Tablero) void
            +mostrarGanador(Jugador) void
        }

        class PanelTablero {
            -Tablero tablero
            -Posicion fichaSeleccionada
            -Jugador jugadorLocal
            -int RADIO_FICHA
            +PanelTablero()
            +setTablero(Tablero) void
            #paintComponent(Graphics) void
            -dibujarTablero(Graphics2D) void
            -manejarClick(MouseEvent) void
        }

        class VentanaEstadisticas {
            -JTable tablaEstadisticas
            -DefaultTableModel modeloTabla
            -PartidaDAO partidaDAO
            +VentanaEstadisticas()
            -cargarEstadisticas() void
        }
    }

    %% ========================================
    %% PAQUETE RED
    %% ========================================
    namespace red {
        class Servidor {
            -int PUERTO$ = 5000
            -ServerSocket serverSocket
            -List~ClienteHandler~ clientes
            -ControladorJuego controlador
            -boolean ejecutando
            +Servidor()
            +iniciar() void
            +detener() void
            +broadcastMensaje(Mensaje, ClienteHandler) void
            +broadcastATodos(Mensaje) void
            +broadcastListaJugadores() void
            +obtenerJugadores() List~Jugador~
            +main(String[]) void
        }

        class Cliente {
            -Socket socket
            -ObjectOutputStream out
            -ObjectInputStream in
            -String nombreJugador
            -boolean conectado
            -VentanaJuego ventanaJuego
            +Cliente(String, int, String)
            +enviarMensaje(Mensaje) void
            -recibirMensajes() void
            -procesarMensaje(Mensaje) void
            +isConectado() boolean
            +desconectar() void
        }

        class ClienteHandler {
            -Socket socket
            -Servidor servidor
            -ObjectOutputStream out
            -Jugador jugador
            -boolean conectado
            +ClienteHandler(Socket, Servidor)
            +run() void
            -procesarMensaje(Mensaje) void
            +enviarMensaje(Mensaje) void
            +getJugador() Jugador
            +cerrar() void
        }

        class Mensaje {
            <<Serializable>>
            -TipoMensaje tipo
            -Object contenido
            +Mensaje(TipoMensaje, Object)
            +getTipo() TipoMensaje
            +getContenido() Object
        }

        class TipoMensaje {
            <<enumeration>>
            CONEXION
            DESCONEXION
            LISTA_JUGADORES
            ELEGIR_COLOR
            INICIAR_JUEGO
            MOVIMIENTO
            ACTUALIZAR_TABLERO
            TURNO_ACTUAL
            GANADOR
            JUGADOR_DESCONECTADO
        }

        class InfoJugadorSala {
            <<Serializable>>
            -String nombre
            -String color
            -boolean listo
            +InfoJugadorSala(String, String, boolean)
            +getNombre() String
            +getColor() String
            +isListo() boolean
        }
    }

    %% ========================================
    %% PAQUETE CONTROL
    %% ========================================
    namespace control {
        class ControladorJuego {
            -Tablero tablero
            -Partida partidaActual
            -JugadorDAO jugadorDAO
            -PartidaDAO partidaDAO
            -EstadoJuego estado
            +ControladorJuego()
            +iniciarNuevaPartida(List~Jugador~) void
            +procesarMovimiento(Posicion, Posicion) boolean
            -finalizarPartida(Jugador) void
            +getJugadorTurnoActual() Jugador
            +getTablero() Tablero
            +getEstado() EstadoJuego
        }

        class EstadoJuego {
            <<enumeration>>
            ESPERANDO_JUGADORES
            EN_JUEGO
            FINALIZADO
        }

        class GestorPartidas {
            -Map~Integer, ControladorJuego~ partidas
            +GestorPartidas()
            +crearPartida() int
            +obtenerPartida(int) ControladorJuego
            +eliminarPartida(int) void
        }
    }

    %% ========================================
    %% PAQUETE LOGICA DE NEGOCIO
    %% ========================================
    namespace logicaNegocio {
        class Tablero {
            <<Serializable>>
            -Map~String, Ficha~ casillas
            -List~Jugador~ jugadores
            -List~ObservadorTablero~ observadores
            -int turnoActual
            -String[] COLORES$
            +Tablero()
            -inicializarEstructuraEstrella() void
            +inicializarJuego(List~Jugador~) void
            +moverFicha(Posicion, Posicion) boolean
            +siguienteTurno() void
            +haGanado(Jugador) boolean
            +obtenerGanador() Jugador
            +juegoTerminado() boolean
            +agregarObservador(ObservadorTablero) void
        }

        class ValidadorMovimientos {
            +esMovimientoValido(Tablero, Posicion, Posicion)$ boolean
            -esAdyacente(Posicion, Posicion)$ boolean
            -esSalto(Tablero, Posicion, Posicion)$ boolean
            -int[][] DIRECCIONES$
        }

        class Jugador {
            <<Serializable>>
            -int idJugador
            -String nombre
            -String color
            +Jugador(String)
            +getIdJugador() int
            +getNombre() String
            +getColor() String
            +setColor(String) void
            +equals(Object) boolean
            +hashCode() int
        }

        class Ficha {
            <<Serializable>>
            -Jugador propietario
            -Posicion posicion
            -boolean enZonaObjetivo
            +Ficha(Jugador, Posicion)
            +getPropietario() Jugador
            +getPosicion() Posicion
            +setPosicion(Posicion) void
            +isEnZonaObjetivo() boolean
        }

        class Posicion {
            <<Serializable>>
            -int fila
            -int columna
            +Posicion(int, int)
            +getFila() int
            +getColumna() int
            +toString() String
            +equals(Object) boolean
        }

        class Partida {
            <<Serializable>>
            -int idPartida
            -Date fechaInicio
            -Date fechaFin
            -int numeroJugadores
            -Jugador ganador
            +Partida(int)
            +finalizarPartida(Jugador) void
            +getIdPartida() int
            +getGanador() Jugador
        }
    }

    %% ========================================
    %% PAQUETE ACCESO DATOS
    %% ========================================
    namespace accesodatos {
        class JugadorDAO {
            +JugadorDAO()
            +obtenerOCrearJugador(String) Jugador
            +obtenerJugador(int) Jugador
            +insertarJugador(Jugador) int
            +actualizarEstadisticas(int) void
        }

        class PartidaDAO {
            +PartidaDAO()
            +insertarPartida(Partida) int
            +registrarJugadorEnPartida(int, Jugador, String) void
            +finalizarPartida(int, int) void
            +obtenerEstadisticas() List~Map~
        }
    }

    %% ========================================
    %% PAQUETE DATOS
    %% ========================================
    namespace datos {
        class ConexionDB {
            <<Singleton>>
            -ConexionDB instancia$
            -Connection conexion
            -String URL$
            -String USUARIO$
            -String PASSWORD$
            -ConexionDB()
            +getInstance()$ ConexionDB
            +getConexion() Connection
            +cerrarConexion() void
        }
    }

    %% ========================================
    %% PAQUETE PATRONES
    %% ========================================
    namespace patrones {
        class ObservadorTablero {
            <<interface>>
            +actualizarTablero(Tablero)* void
        }

        class IteradorFichas {
            -Tablero tablero
            -Jugador jugador
            -List~Ficha~ fichas
            -int indiceActual
            +IteradorFichas(Tablero, Jugador)
            +hasNext() boolean
            +next() Ficha
        }

        class ColeccionFichas {
            -List~Ficha~ fichas
            +ColeccionFichas(Tablero, Jugador)
            +crearIterador() IteradorFichas
            +agregarFicha(Ficha) void
        }
    }

    %% ========================================
    %% RELACIONES - INTERFAZ
    %% ========================================
    VentanaInicio ..> Cliente : crea
    VentanaInicio ..> VentanaSalaEspera : abre
    VentanaInicio ..> VentanaEstadisticas : abre
    VentanaSalaEspera --> Cliente : usa
    VentanaSalaEspera ..> InfoJugadorSala : usa
    VentanaJuego --> Cliente : usa
    VentanaJuego --> ControladorJuego : usa
    VentanaJuego *-- PanelTablero : contiene
    VentanaJuego ..|> ObservadorTablero : implementa
    PanelTablero --> Tablero : renderiza
    VentanaEstadisticas --> PartidaDAO : consulta

    %% ========================================
    %% RELACIONES - RED
    %% ========================================
    Servidor *-- ClienteHandler : administra
    Servidor --> ControladorJuego : usa
    Cliente --> Mensaje : envía/recibe
    Cliente --> VentanaJuego : actualiza
    ClienteHandler --> Servidor : notifica
    ClienteHandler --> Mensaje : procesa
    ClienteHandler --> Jugador : representa
    Mensaje --> TipoMensaje : tipo
    Mensaje ..> InfoJugadorSala : transporta

    %% ========================================
    %% RELACIONES - CONTROL
    %% ========================================
    ControladorJuego *-- Tablero : posee
    ControladorJuego --> Partida : gestiona
    ControladorJuego --> JugadorDAO : usa
    ControladorJuego --> PartidaDAO : usa
    ControladorJuego --> EstadoJuego : tiene
    GestorPartidas o-- ControladorJuego : administra

    %% ========================================
    %% RELACIONES - LOGICA DE NEGOCIO
    %% ========================================
    Tablero *-- Ficha : contiene 121
    Tablero o-- Jugador : tiene 2-6
    Tablero --> ObservadorTablero : notifica
    Tablero ..> ValidadorMovimientos : valida con
    Ficha o-- Jugador : pertenece
    Ficha o-- Posicion : ubicada en
    Partida o-- Jugador : ganador
    ValidadorMovimientos ..> Tablero : consulta
    ValidadorMovimientos ..> Posicion : usa

    %% ========================================
    %% RELACIONES - ACCESO DATOS
    %% ========================================
    JugadorDAO ..> ConexionDB : usa
    JugadorDAO ..> Jugador : persiste
    PartidaDAO ..> ConexionDB : usa
    PartidaDAO ..> Partida : persiste

    %% ========================================
    %% RELACIONES - PATRONES
    %% ========================================
    IteradorFichas --> Tablero : itera sobre
    IteradorFichas --> Jugador : filtra por
    IteradorFichas --> Ficha : retorna
    ColeccionFichas --> IteradorFichas : crea
    ColeccionFichas --> Tablero : consulta
    ControladorJuego ..> IteradorFichas : usa

    %% ========================================
    %% NOTAS
    %% ========================================
    note for ConexionDB "PATRÓN SINGLETON\nGarantiza única conexión a Oracle DB"
    note for ObservadorTablero "PATRÓN OBSERVER\nNotifica cambios a la interfaz"
    note for IteradorFichas "PATRÓN ITERATOR\nRecorre fichas sin exponer estructura"
    note for JugadorDAO "PATRÓN DAO\nAbstrae acceso a base de datos"
    note for Tablero "TABLERO 121 POSICIONES\nHexágono: 61 + Triángulos: 60"
```

---

## Diagrama Simplificado (Solo Paquetes)

Para una vista de alto nivel, este diagrama muestra solo las dependencias entre paquetes:

```mermaid
graph TD
    A[interfaz] --> B[red]
    A --> C[control]
    A --> D[accesodatos]
    B --> C
    B --> E[logicaNegocio]
    C --> E
    C --> D
    C --> G[patrones]
    D --> F[datos]
    D --> E
    E --> G

    style A fill:#ADD8E6
    style B fill:#90EE90
    style C fill:#FFFFE0
    style E fill:#F08080
    style D fill:#E6E6FA
    style F fill:#98FB98
    style G fill:#EEE8AA
```

---

## Diagrama de Arquitectura en Capas

Representación de la arquitectura en capas del sistema:

```mermaid
graph TB
    subgraph "CAPA DE PRESENTACIÓN"
        UI[VentanaInicio<br/>VentanaJuego<br/>PanelTablero<br/>VentanaSalaEspera<br/>VentanaEstadisticas]
    end

    subgraph "CAPA DE RED"
        NET[Servidor<br/>Cliente<br/>ClienteHandler<br/>Mensaje<br/>TipoMensaje]
    end

    subgraph "CAPA DE CONTROL"
        CTRL[ControladorJuego<br/>GestorPartidas<br/>EstadoJuego]
    end

    subgraph "CAPA DE LÓGICA DE NEGOCIO"
        BL[Tablero<br/>Jugador<br/>Ficha<br/>Posicion<br/>ValidadorMovimientos<br/>Partida]
    end

    subgraph "CAPA DE ACCESO A DATOS"
        DAO[JugadorDAO<br/>PartidaDAO]
    end

    subgraph "CAPA DE CONEXIÓN"
        DB[(ConexionDB<br/>Singleton)]
    end

    subgraph "CAPA DE PATRONES"
        PAT[ObservadorTablero<br/>IteradorFichas<br/>ColeccionFichas]
    end

    UI --> NET
    NET --> CTRL
    CTRL --> BL
    CTRL --> DAO
    DAO --> DB
    BL --> PAT
    UI --> PAT

    style UI fill:#ADD8E6
    style NET fill:#90EE90
    style CTRL fill:#FFFFE0
    style BL fill:#F08080
    style DAO fill:#E6E6FA
    style DB fill:#98FB98
    style PAT fill:#EEE8AA
```

---

## Diagrama de Patrones de Diseño

Visualización específica de los patrones implementados:

```mermaid
graph LR
    subgraph "SINGLETON"
        CONN[ConexionDB]
    end

    subgraph "OBSERVER"
        OBS[ObservadorTablero]
        TABOBS[Tablero]
        VENTOBS[VentanaJuego]
        TABOBS -.notifica.-> OBS
        VENTOBS -.implementa.-> OBS
    end

    subgraph "ITERATOR"
        ITER[IteradorFichas]
        COL[ColeccionFichas]
        COL -->|crea| ITER
    end

    subgraph "DAO"
        JDAO[JugadorDAO]
        PDAO[PartidaDAO]
        JDAO -->|usa| CONN
        PDAO -->|usa| CONN
    end

    subgraph "MVC"
        MODEL[Tablero<br/>Jugador<br/>Ficha]
        VIEW[VentanaJuego<br/>PanelTablero]
        CONTROLLER[ControladorJuego]
        CONTROLLER -->|actualiza| MODEL
        MODEL -.notifica.-> VIEW
        VIEW -->|interactúa| CONTROLLER
    end

    style CONN fill:#98FB98
    style OBS fill:#FFB6C1
    style ITER fill:#FFD700
    style JDAO fill:#E6E6FA
    style MODEL fill:#F08080
    style VIEW fill:#ADD8E6
    style CONTROLLER fill:#FFFFE0
```

---

## Notas de Visualización

### Para PlantUML (Recomendado)
El archivo `UML_DIAGRAMA.puml` ofrece más detalles y mejor formato. Visualízalo en:
- **PlantUML Online:** https://www.plantuml.com/plantuml/uml/
- **VS Code:** Extensión "PlantUML"
- **IntelliJ IDEA:** Plugin integrado

### Para Mermaid
Este archivo es compatible con:
- **GitHub:** Renderización automática en archivos .md
- **Mermaid Live:** https://mermaid.live
- **VS Code:** Extensión "Markdown Preview Mermaid Support"
- **Confluence, Notion, GitLab:** Soporte nativo

### Exportar como Imagen

**Desde Mermaid Live:**
1. Pega el código en https://mermaid.live
2. Click en "Actions" → "PNG" o "SVG"
3. Descarga la imagen

**Desde PlantUML:**
1. Pega el código en https://www.plantuml.com/plantuml/uml/
2. Click derecho en la imagen → "Guardar como"

---

## Leyenda de Relaciones

| Símbolo | Significado | Descripción |
|---------|-------------|-------------|
| `-->` | Asociación | Una clase usa otra |
| `*--` | Composición | Contención fuerte (si se destruye el padre, se destruye el hijo) |
| `o--` | Agregación | Contención débil (el hijo puede existir sin el padre) |
| `..>` | Dependencia | Usa temporalmente |
| <code>..\|></code> | Implementación | Implementa interfaz |

---

## Arquitectura Resumida

```
┌─────────────────────────────────────────────────────────────┐
│                    ARQUITECTURA EN CAPAS                     │
├─────────────────────────────────────────────────────────────┤
│  Capa de Presentación (interfaz)                            │
│  ↓                                                           │
│  Capa de Red (red)                                          │
│  ↓                                                           │
│  Capa de Control (control)                                  │
│  ↓                                                           │
│  Capa de Lógica de Negocio (logicaNegocio)                │
│  ↓                                                           │
│  Capa de Acceso a Datos (accesodatos)                      │
│  ↓                                                           │
│  Capa de Conexión (datos)                                  │
│                                                              │
│  Patrones de Diseño (patrones) - Transversal               │
└─────────────────────────────────────────────────────────────┘
```

**Total de Clases:** 32
**Patrones de Diseño:** 5 (Singleton, Observer, Iterator, DAO, MVC)
**Paquetes:** 7
