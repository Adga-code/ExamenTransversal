package cl.duoc.ADO.model;

/**
 * Guitarra disponible para arriendo en Casa de Música Armonía.
 * <p>
 * Tarifa de arriendo: base de $15.000; si no está afinada, se incrementa un 30%.
 */
public class FiguraAnime extends Productos implements Prestable {

    public static final String TIPO = "Figura_anime";
    private static final double COSTO_BASE = 20000;

    private int tamanio;
    private boolean edicionLimitada;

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

    public void setTamanio(int tamanio) {
        if (tamanio >= 5 && tamanio <= 50){
            this.tamanio = tamanio;
        } else {
        throw new IllegalArgumentException("El tamaño no coincide (5 a 50 cm)");
        }
    }


    @Override
    public boolean cambioEstado() {

        if (getEstado().equals("EN VENTA")){
            setEstado("PRESTADO");
            return false;
        } else {
            setEstado("DEVUELTO");
        }

        return true;
    }

    @Override
    public double calcularPrecio() {
        double precio = (COSTO_BASE + tamanio * 1000);

        if (edicionLimitada){
            precio *= 2.50;
        }
        
        return precio;
    }
}
