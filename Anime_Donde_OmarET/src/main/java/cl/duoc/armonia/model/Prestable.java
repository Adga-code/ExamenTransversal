package cl.duoc.armonia.model;

/**
 * Comportamiento de los productos que pueden ser prestados.
 */
public interface Prestable {

    /** @return true si el producto cambio su estado. */
    boolean cambioEstado();
}
