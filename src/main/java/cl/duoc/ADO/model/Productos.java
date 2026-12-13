package cl.duoc.ADO.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class Productos{

    /** Lista de los estados posibles usada como validante */
    public static final List<String> ESTADOS_POSIBLES = new ArrayList<>(Arrays.asList(
            "EN VENTA", "PRESTADO", "DEVUELTO"));

    
    

    private String identificador;
    private String nombre;
    private String estado;
    private String empresa;


    /** Constructor de la clase Productos
     * @param identificador Identificador del producto, debe cumplir el formato AAA111
     * @param nombre Nombre del producto, debe tener entre 3 y 40 caracteres
     * @param empresa Nombre de la empresa, debe tener entre 3 y 20 caracteres
     * @throws IllegalArgumentException si alguno de los parámetros no cumple con las restricciones
     */
    public Productos(String identificador, String nombre, String empresa) {
        setIdentificador(identificador);
        setNombre(nombre);
        this.estado = "EN VENTA";
        setEmpresa(empresa);
    }


    /** Establece el identificador del producto
     * @param identificador Identificador del producto, debe cumplir el formato AAA111
     * @throws IllegalArgumentException si el identificador no cumple con el formato
     */
    public void setIdentificador(String identificador) {
        String id1 = identificador.substring(0,3);              //Primeros 3 digitos del identificador
        String id2 = identificador.substring(4);      //ultimos 3 digitos del identificador

        // Se valida que los primeros 3 caracteres sean letras y los ultimos 3 sean numeros
        if (!id1.matches("\\p{L}+") || !id2.matches("\\d+")){ 
            throw new IllegalArgumentException("El identificador no concuerda con el formato 'AAA111'");
        }

        this.identificador = identificador;
    }


    /** Se establece el nombre del producto
     * @param nombre Nombre del producto, debe tener entre 3 y 40 caracteres
     * @throws IllegalArgumentException si el nombre no cumple con las restricciones
     */
    public void setNombre(String nombre) {
        int largoNombre = nombre.length();
        if (largoNombre >= 3 && largoNombre <= 40){
            this.nombre = nombre;
        } else {
            throw new IllegalArgumentException("El nombre no cumple el tamaño (3-40)" + nombre);
        }

    }


    /** Se establece el estado del producto
     * @param estado Estado del producto, debe ser uno de los valores posibles
     * @throws IllegalArgumentException si el estado no es posible
     */
    public void setEstado(String estado) {
        if(ESTADOS_POSIBLES.contains(estado.toUpperCase())){

            this.estado = estado.toUpperCase();
        }else{

        throw new IllegalArgumentException("El estado no es posible");
        }
    }


    /** Se establece el nombre de la empresa
     * @param empresa Nombre de la empresa, debe tener entre 3 y 20 caracteres
     * @throws IllegalArgumentException si el nombre de la empresa no cumple con las restricciones
     */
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

    public String getIdentificador() {
        return identificador;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmpresa() {
        return empresa;
    }

    /** @return Precio en double por porsentajes */
    public abstract double calcularPrecio();


}
