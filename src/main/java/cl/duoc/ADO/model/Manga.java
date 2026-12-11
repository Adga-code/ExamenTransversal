package cl.duoc.ADO.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Teclado disponible para arriendo en Casa de Música Armonía.
 * <p>
 * Tarifa de arriendo: base de $12.000; si incluye soporte, se incrementa en un 15%.
 */
public class Manga extends Productos implements Prestable {

    public static final String TIPO = "Manga";
    private static final double COSTO_BASE = 7000;

    public String getIdioma() {
        return idioma;
    }

    public boolean isTraducido() {
        return traducido;
    }

    public static final List<String> IDIOMAS_DISPONIBLES = new ArrayList<>(Arrays.asList(
            "ESPAÑOL NEUTRO", "ESPAÑOL LATINO", "ESPAÑOL ESPAÑA", "INGLES", "ORIGINAL"));

    private String idioma;
    private boolean traducido;

    public Manga(String identificador, String nombre, String empresa, String idioma, boolean traducido) {
        super(identificador, nombre, empresa);
        setIdioma(idioma);
        this.traducido = traducido;
    }


    public void setIdioma(String idioma) {
        if(ESTADOS_POSIBLES.contains(idioma.toUpperCase())){

            this.idioma = idioma.toUpperCase();
        }

        throw new IllegalArgumentException("El idioma no es posible");
    }

    @Override
    public double calcularPrecio(){
        double precio = COSTO_BASE;

        if (!traducido) {
            precio += 2000;
        }

        return precio;
    }


    public double calcularPrecio(double porcentajeEmpresa) {
        double precio = calcularPrecio();

        precio = precio * porcentajeEmpresa;

        return precio;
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
}
