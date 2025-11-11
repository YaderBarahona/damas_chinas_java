
package patrones;

import logicaNegocio.Tablero;

/**
 * Patrón Observer para notificar cambios en el tablero
 * Observer permite que múltiples objetos (clientes conectados,
 * interfaz gráfica) sean notificados automáticamente cuando el estado del
 * tablero cambia, manteniendo la sincronización entre todos los jugadores
 */
public interface ObservadorTablero {
    /**
     * Método llamado cuando el tablero cambia
     */
    void actualizarTablero(Tablero tablero);
}
