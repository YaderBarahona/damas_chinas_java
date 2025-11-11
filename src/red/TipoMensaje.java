package red;

/**
 * Enumeración de tipos de mensajes
 */
public enum TipoMensaje {
    REGISTRO_JUGADOR,
    CONFIRMACION_REGISTRO,
    SELECCION_COLOR,
    INICIAR_JUEGO,
    MOVIMIENTO,
    ACTUALIZAR_TABLERO,
    CAMBIO_TURNO,
    FIN_JUEGO,
    CHAT,
    ERROR,
    DESCONEXION,
    
    // MENSAJES PARA SINCRONIZACIÓN
    LISTA_JUGADORES,      // Envía lista completa de jugadores conectados
    JUGADOR_UNIDO,        // Notifica cuando un nuevo jugador se une
    JUGADOR_DESCONECTADO, // Notifica cuando un jugador se desconecta
    COLOR_SELECCIONADO    // Notifica cuando un jugador selecciona color
}