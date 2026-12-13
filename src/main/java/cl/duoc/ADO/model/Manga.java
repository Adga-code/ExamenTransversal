package cl.duoc.ADO.model;

import cl.duoc.ADO.dao.ProductosDAOImpl;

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
    private double porcentajePrecio;

    public Manga(String identificador, String nombre, String empresa, String idioma, boolean traducido) {
        super(identificador, nombre, empresa);
        setIdioma(idioma);

        this.traducido = traducido;
    }

    public void setPorcentajePrecio(double porcentajePrecio) {
        if (porcentajePrecio >= 0.1 && porcentajePrecio <= 1){
            this.porcentajePrecio = porcentajePrecio;
        } else{
            throw new IllegalArgumentException("El porcentaje no tiene sentido");
        }
    }

    public void setIdioma(String idioma) {
        if(IDIOMAS_DISPONIBLES.contains(idioma.toUpperCase())){
            this.idioma = idioma.toUpperCase();
        } else{
            throw new IllegalArgumentException("El idioma "+ idioma +" no es posible");
        }

    }

    @Override
    public double calcularPrecio(){
        double precio = COSTO_BASE + COSTO_BASE * porcentajePrecio;

        if (!traducido) {
            precio += 2000;
        }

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
