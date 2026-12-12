package cl.duoc.ADO.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Datos comunes de todos los instrumentos de Casa de Música Armonía.
 * <p>
 * El identificador (id) vale 0 mientras el instrumento no ha sido almacenado.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 */
public abstract class Productos{

    public static final List<String> ESTADOS_POSIBLES = new ArrayList<>(Arrays.asList(
            "EN VENTA", "PRESTADO", "DEVUELTO"));

    public String getIdentificador() {
        return identificador;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmpresa() {
        return empresa;
    }

    private String identificador;
    private String nombre;
    private String estado;
    private String empresa;

    public Productos(String identificador, String nombre, String empresa) {
        setIdentificador(identificador);
        setNombre(nombre);
        this.estado = "EN VENTA";
        setEmpresa(empresa);
    }


    public void setIdentificador(String identificador) {
        String id1 = identificador.substring(0,3);              //Primeros 3 digitos del identificador
        String id2 = identificador.substring(4);      //ultimos 3 digitos del identificador

        if (!id1.matches("\\p{L}+") || !id2.matches("\\d+")){
            throw new IllegalArgumentException("El identificador no concuerda con el formato 'AAA111'");
        }
        this.identificador = identificador;
    }

    public void setNombre(String nombre) {
        int largoNombre = nombre.length();
        if (largoNombre >= 3 && largoNombre <= 40){
            this.nombre = nombre;
        } else {
            throw new IllegalArgumentException("El nombre no cumple el tamaño (3-40)" + nombre);
        }

    }

    public void setEstado(String estado) {
        if(ESTADOS_POSIBLES.contains(estado.toUpperCase())){

            this.estado = estado.toUpperCase();
        }else{

        throw new IllegalArgumentException("El estado no es posible");
        }
    }

    public void setEmpresa(String empresa) {
        int largoEmpresa = empresa.length();
        if (largoEmpresa >= 3 && largoEmpresa <= 20) {
            this.empresa = empresa;
        } else {


            throw new IllegalArgumentException("El nombre de la empresa no cumple el tamaño (3-20)");

        }
    }

    public String getEstado() {
        return estado;
    }

    /** @return tarifa de la arriendo del instrumento, en pesos. */
    public abstract double calcularPrecio();


}
