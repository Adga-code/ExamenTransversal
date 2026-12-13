package cl.duoc.ADO.model;

/**
 * Guitarra disponible para arriendo en Casa de Música Armonía.
 * <p>
 * Tarifa de arriendo: base de $15.000; si no está afinada, se incrementa un 30%.
 */
public class FiguraAnime extends Productos implements Prestable {

    /** Tipo del producto*/
    public static final String TIPO = "Figura_anime";

    /** Costo base de la figura. Son 20,000*/
    private static final double COSTO_BASE = 20000;

    private int tamanio;
    private boolean edicionLimitada;


    /** Constructor de la figura Anime
     * @param identificador Identificador de la figura
     * @param nombre Nombre de la figura
     * @param empresa Empresa que la produce
     * @param tamanio Tamaño de la figura (5 a 50 cm)
     * @param edicionLimitada Si es edición limitada o no
    */
    public FiguraAnime(String identificador, String nombre, String empresa, int tamanio, boolean edicionLimitada) {
        super(identificador, nombre, empresa);
        setTamanio(tamanio);
        this.edicionLimitada = edicionLimitada;
    }


    public int getTamanio() {
        return tamanio;
    }

    public boolean isEdicionLimitada() {
        return edicionLimitada;
    }


    /** Establece el tamaño de la figura
     * @param tamanio Tamaño de la figura (5 a 50 cm)
     */
    public void setTamanio(int tamanio) {
        if (tamanio >= 5 && tamanio <= 50){
            this.tamanio = tamanio;
        } else {
        throw new IllegalArgumentException("El tamaño no coincide (5 a 50 cm)");
        }
    }


    /** Cambia el estado de la figura
     * @return true si el cambio fue exitoso, false si no lo fue
     */
    @Override
    public boolean cambioEstado() {

        if (getEstado().equals("EN VENTA")){
            setEstado("PRESTADO");
            return true;

        } else {
            setEstado("DEVUELTO");
            return true;
        }
    }


    /** Calcula el precio de la figura
     * @return Precio de la figura
     */
    @Override
    public double calcularPrecio() {
        // Costo base más un aumento según el tamaño
        double precio = (COSTO_BASE + tamanio * 1000);

        // Si es edición limitada, se multiplica por 2.5
        if (edicionLimitada){
            precio *= 2.50;
        }
        
        return precio;
    }
}
