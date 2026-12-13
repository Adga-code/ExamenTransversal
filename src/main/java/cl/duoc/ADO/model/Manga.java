package cl.duoc.ADO.model;

import cl.duoc.ADO.dao.ProductosDAOImpl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class Manga extends Productos implements Prestable {

    /** Tipo del producto*/
    public static final String TIPO = "Manga";

    /** Costo del manga base*/
    private static final double COSTO_BASE = 7000;

    /** Lista de Idiomas Disponibles*/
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


    /** El porcentaje debe cumplir de ser al menos 10% pero no mas del 100%*/
    public void setPorcentajePrecio(double porcentajePrecio) {
        //El 0.1 es el 10% y el 1 es el 100%
        if (porcentajePrecio >= 0.1 && porcentajePrecio <= 1){
            this.porcentajePrecio = porcentajePrecio;
        } else{
            throw new IllegalArgumentException("El porcentaje " + porcentajePrecio+ " no tiene sentido");
        }
    }


    /** El idioma debe estar en la lista Idioma Disponibles*/
    public void setIdioma(String idioma) {
        if(IDIOMAS_DISPONIBLES.contains(idioma.toUpperCase())){
            this.idioma = idioma.toUpperCase();
        } else{
            throw new IllegalArgumentException("El idioma "+ idioma +" no es posible");
        }

    }


    public String getIdioma() {
        return idioma;
    }

    public boolean isTraducido() {
        return traducido;
    }


    //** EL precio se calcula en base al porcentaje y el aumento si no es traducido*/
    @Override
    public double calcularPrecio(){
        //EL costo mas un aumento segun la empresa asociada
        double precio = COSTO_BASE + (COSTO_BASE * porcentajePrecio);

        if (!traducido) {
            precio += 2000;
        }

        return precio;
    }


    /** El cambio de estado va en solo 1 sentido. No se puede volver a un estado anterior*/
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
