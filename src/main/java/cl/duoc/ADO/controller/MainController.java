package cl.duoc.ADO.controller;

import cl.duoc.ADO.dao.PersistenciaException;
import cl.duoc.ADO.dao.ProductosDAO;
import cl.duoc.ADO.dao.ProductosDAOImpl;
import cl.duoc.ADO.model.FiguraAnime;
import cl.duoc.ADO.model.Manga;
import cl.duoc.ADO.model.Productos;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import javafx.collections.transformation.FilteredList;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

public class MainController {

    // DAO para acceder a los productos en la base de datos y modificarlos
    private final ProductosDAO dao = new ProductosDAOImpl();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

/*----------- Elementos de vista -----------*/

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtIdentificador;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEmpresa;

    @FXML private TextField txtTamanio;
    @FXML private CheckBox chkEdicionLimitada;

    @FXML private ComboBox<String> cbIdioma;
    @FXML private CheckBox chkTraducido;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Productos> tabla;
    @FXML private TableColumn<Productos, String> colId;
    @FXML private TableColumn<Productos, String> colTipo;
    @FXML private TableColumn<Productos, String> colNombre;
    @FXML private TableColumn<Productos, String> colEmpresa;
    @FXML private TableColumn<Productos, String> colEstado;
    @FXML private TableColumn<Productos, String> colPrecio;
    
    @FXML private ComboBox<String> cmbFiltro;
    @FXML private TextField txtFiltro;
    
    @FXML private Label lblMensaje;
    
    @FXML private Label lblProdCant;
    @FXML private Label lblPrecioTotal;
    
/*----------- Variables usadas -----------*/


    private Productos productoEnEdicion;
    
    private ObservableList<Productos> listaProductos;
    private FilteredList<Productos> listaFiltrada;

    /** Inicializa los componentes de la vista y configura los listeners */
    @FXML
    private void initialize() {
        // Configura los ComboBox y sus listeners
        cbTipo.setItems(FXCollections.observableArrayList(FiguraAnime.TIPO, Manga.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbIdioma.setItems(FXCollections.observableArrayList(Manga.IDIOMAS_DISPONIBLES));

        // Configura las columnas de la tabla para mostrar los datos de los productos
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIdentificador()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(
                (c.getValue() instanceof FiguraAnime) ? FiguraAnime.TIPO : Manga.TIPO));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colEmpresa.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmpresa()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecio())));

        // Configura la tabla para mostrar un mensaje por si falla la carga de datos o no hay productos que mostrar
        tabla.setPlaceholder(new Label("No hay productos para mostrar."));

        limpiarFormulario();

        // Configura los filtros de búsqueda y tipo
        configurarFiltros();

        // Carga los productos desde la base de datos y los muestra en la tabla
        cargarTabla();
    }


    /** Maneja el evento de registro de un nuevo producto */
    @FXML
    private void onRegistrar() {

        Productos producto;
        
        try {
            // Crea un producto a partir de los datos ingresados en el formulario
            producto = crearProductoDesdeFormulario();

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        // Intenta insertar o actualizar el producto en la base de datos según corresponda en base a la variable productoEnEdicion
        try {
            if (productoEnEdicion == null) {
                dao.insertar(producto);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(producto) + " registrado correctamente.");
            } else {
                dao.actualizar(producto);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(producto) + " actualizado correctamente.");
            }

        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }


    /** Maneja el evento de cambio de estado de un producto */
    @FXML
    private void onCambiarEstado() throws IllegalAccessException {

        // Obtiene el producto seleccionado en la tabla
        Productos seleccionado = tabla.getSelectionModel().getSelectedItem();
        
        if (seleccionado == null) {
            // Muestra un mensaje de error si no hay ningún producto seleccionado
            mostrarError("Selecciona un producto de la tabla para editar.");
            return;
        
        } else if (seleccionado.getEstado().equals("DEVUELTO")){
            // Muestra un mensaje de error si el producto seleccionado ya está en estado "DEVUELTO"
            mostrarError("No se puede cambiar el estado 'DEVUELTO'.");
            return;
        }

        // Muestra un cuadro de diálogo de confirmación antes de cambiar el estado del producto
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Confirmar cambio de estado");
        alert.setHeaderText("¿Deseas cambiar el estado de este registro?");
        alert.setContentText("No se puede volver al estado acutal una vez se cambia.");

        if (alert.showAndWait().get() == ButtonType.OK) {

            // Accede al método cambioEstado() del producto seleccionado por su tipo (Manga o FiguraAnime) y actualiza su estado
            if (seleccionado instanceof Manga) {
                ((Manga) seleccionado).cambioEstado();

            } else if (seleccionado instanceof FiguraAnime) {
                ((FiguraAnime) seleccionado).cambioEstado();

            }

            // Actualiza el producto en la base de datos y recarga la tabla
            try {
                dao.cambioEstado(seleccionado);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(seleccionado) + " actualizado correctamente.");

            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            } catch (SQLException e) {
                mostrarError(e.getMessage());
            }
        } else {
            mostrarInfo("Cambio de estado cancelado.");
        }
    }


    /** Maneja el evento de edición de un producto
     * Obtiene datos del producto seleccionado y los coloca en el formulario para su edición
     */
    @FXML
    private void onEditar() {

        // Obtiene el producto seleccionado en la tabla
        Productos seleccionado = tabla.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            // Muestra un mensaje de error si no hay ningún producto seleccionado
            mostrarError("Selecciona un producto de la tabla para editar.");
            return;
        }

        // Coloca el producto seleccionado en la variable productoEnEdicion para indicar que se está editando
        productoEnEdicion = seleccionado;

        // Llena el formulario con los datos del producto seleccionado y deshabilita campos que no se pueden cambiar

        cbTipo.setValue((seleccionado instanceof FiguraAnime) ? FiguraAnime.TIPO : Manga.TIPO);
        cbTipo.setDisable(true);

        txtIdentificador.setText(seleccionado.getIdentificador());
        txtIdentificador.setDisable(true);
        txtNombre.setText(seleccionado.getNombre());
        txtEmpresa.setText(seleccionado.getEmpresa());

        if (seleccionado instanceof FiguraAnime figura) {
            txtTamanio.setText(String.valueOf(figura.getTamanio()));
            chkEdicionLimitada.setSelected(figura.isEdicionLimitada());
        } else if (seleccionado instanceof Manga manga) {
            cbIdioma.setValue(manga.getIdioma());
            chkTraducido.setSelected(manga.isTraducido());
        }

        // Cambia el texto del botón de registro a "Guardar cambios" y habilita el botón de cancelar
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);


        txtNombre.requestFocus();
        mostrarInfo("Editando: " + describir(seleccionado) + ". Modifica los datos y presiona Guardar cambios.");
    }


    /** Maneja el evento de cancelación de la edición de un producto */
    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }


    /** Maneja el evento de eliminación de un producto
     * Obtiene el producto seleccionado en la tabla y lo elimina de la base de datos
     */
    @FXML
    private void onEliminar() {

        // Obtiene el producto seleccionado en la tabla
        Productos seleccionado = tabla.getSelectionModel().getSelectedItem();
        
        if (seleccionado == null) {
            // Muestra un mensaje de error si no hay ningún producto seleccionado
            mostrarError("Selecciona un producto de la tabla para eliminar.");
            return;
        }

        // Muestra un cuadro de diálogo de confirmación antes de eliminar el producto
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Confirmar eliminación");
        alert.setHeaderText("¿Deseas eliminar este registro?");
        alert.setContentText("Esta acción no se puede deshacer.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            // Intenta eliminar el producto de la base de datos y recargar la tabla
            try {
                dao.eliminar(seleccionado.getIdentificador());
                if (productoEnEdicion != null &&
                    productoEnEdicion.getIdentificador().equals(seleccionado.getIdentificador())
                ) {
                    // Si el producto eliminado estaba en edición, se limpia el formulario
                    limpiarFormulario();
                }
                cargarTabla();
                mostrarExito(describir(seleccionado) + " eliminado correctamente.");

            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        } else {

            mostrarInfo("Eliminación cancelada.");
        }
    }


    /** Carga los productos desde la base de datos y los muestra en la tabla */
    private void cargarTabla() {
        try {
            // Obtiene todos los productos desde la base de datos y los coloca en la lista observable
            listaProductos = FXCollections.observableArrayList(dao.obtenerTodos());

            // Crea una lista filtrada a partir de la lista de productos y la asigna a la tabla
            listaFiltrada = new FilteredList<>(listaProductos, p -> true);

            tabla.setItems(listaFiltrada);

            // Aplica los filtros de búsqueda y tipo a la lista filtrada
            aplicarFiltros();

            // Actualiza los indicadores de cantidad y valor total de productos
            actualizarIndicadores();

            // Configura el estilo de las filas de la tabla según el estado del producto
            tabla.setRowFactory(tv -> new TableRow<Productos>(){


                @Override
                protected void updateItem(Productos producto, boolean empty) {
                    super.updateItem(producto, empty);

                    // Elimina todas las clases de estilo de estado antes de aplicar la nueva
                    getStyleClass().removeAll(
                            "estado-venta",
                            "estado-prestado",
                            "estado-devuelto"
                    );

                    if (empty || producto == null) {
                        return;
                    }

                    // Aplica la clase de estilo correspondiente al estado del producto
                    switch (producto.getEstado()) {

                        case "EN VENTA":
                            getStyleClass().add("estado-venta");
                            break;

                        case "PRESTADO":
                            getStyleClass().add("estado-prestado");
                            break;

                        case "DEVUELTO":
                            getStyleClass().add("estado-devuelto");
                            break;
                    }
                }
            });

        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }


    }


    /** Crea un producto a partir de los datos ingresados en el formulario */
    private Productos crearProductoDesdeFormulario() {

        // Obtiene el tipo de producto seleccionado en el ComboBox
        String tipo = cbTipo.getValue();

        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de producto.");
        }

        // Obtiene los datos ingresados en los campos de texto y los valida

        String id = txtIdentificador.getText() != null ? txtIdentificador.getText().trim().toUpperCase() : "";
        String nombre = txtNombre.getText() != null ? txtNombre.getText().trim() : "";
        String empresa = txtEmpresa.getText() != null ? txtEmpresa.getText().trim() : "";

        Productos producto;

        // Crea un objeto de la clase correspondiente según el tipo seleccionado y los datos ingresados
        if (FiguraAnime.TIPO.equals(tipo)) {

            int tamanio = leerEntero(txtTamanio.getText(), "El tamaño debe ser un número entero (cm).");
            producto = new FiguraAnime(id, nombre, empresa, tamanio, chkEdicionLimitada.isSelected());
        
        } else {
        
            String idioma = cbIdioma.getValue();

            if (idioma == null) {
                throw new IllegalArgumentException("Selecciona el idioma del manga.");
            }
        
            producto = new Manga(id, nombre, empresa, idioma, chkTraducido.isSelected());
        }

        return producto;
    }


    /** Actualiza los campos del formulario según el tipo de producto seleccionado */
    private void actualizarCamposPorTipo() {
        // Obtiene el tipo de producto seleccionado en el ComboBox
        String tipo = cbTipo.getValue();
        boolean esFigura = FiguraAnime.TIPO.equals(tipo);
        boolean esManga = Manga.TIPO.equals(tipo);

        // Habilita o deshabilita los campos del formulario según el tipo de producto seleccionado
        txtTamanio.setDisable(!esFigura);
        chkEdicionLimitada.setDisable(!esFigura);

        // Habilita o deshabilita los campos del formulario según el tipo de producto seleccionado
        cbIdioma.setDisable(!esManga);
        chkTraducido.setDisable(!esManga);
    }


    /** Limpia el formulario y restablece los valores por defecto */
    private void limpiarFormulario() {

        productoEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);

        txtIdentificador.setDisable(false);
        txtIdentificador.clear();
        txtNombre.clear();
        txtEmpresa.clear();

        txtTamanio.clear();
        chkEdicionLimitada.setSelected(false);

        cbIdioma.setValue(null);
        chkTraducido.setSelected(false);

        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
    }


    /** Lee un número entero a partir de una cadena de texto */
    private int leerEntero(String texto, String mensajeError) {

        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }


    /** Formatea un valor como moneda chilena sin decimales */
    private String formatearPrecio(double valor) {
        // Formatea el valor como moneda chilena sin decimales
        NumberFormat nf = NumberFormat.getCurrencyInstance(LOCALE_CL);
        nf.setMaximumFractionDigits(0);
        return nf.format(valor);
    }


    /** Describe un producto en formato de cadena */
    private String describir(Productos p) {
        return p.getNombre() + " [" + p.getIdentificador() + "]";
    }

    
    /** Muestra un mensaje de error en la etiqueta de mensaje */
    private void mostrarError(String msg) {
        lblMensaje.setStyle("-fx-text-fill: #b00020; -fx-font-weight: bold;");
        lblMensaje.setText(msg);
    }

    /** Muestra un mensaje de éxito en la etiqueta de mensaje */
    private void mostrarExito(String msg) {
        lblMensaje.setStyle("-fx-text-fill: #1b5e20; -fx-font-weight: bold;");
        lblMensaje.setText(msg);
    }

    /** Muestra un mensaje informativo en la etiqueta de mensaje */
    private void mostrarInfo(String msg) {
        lblMensaje.setStyle("-fx-text-fill: #0d47a1;");
        lblMensaje.setText(msg);
    }


    /** Configura los filtros de búsqueda */
    private void configurarFiltros() {

        // Configura el ComboBox de filtro de tipo con las opciones disponibles
        cmbFiltro.setItems(FXCollections.observableArrayList(
                "Todos",
                "Manga",
                "Figura_anime"
        ));
        cmbFiltro.setValue("Todos");


        txtFiltro.setPromptText("Buscar producto por nombre o identificador...");

        // Asocia la lista filtrada a la tabla para que se actualice automáticamente al aplicar los filtros
        tabla.setItems(listaFiltrada);

        // Configura los listeners para aplicar los filtros cuando cambie el valor del ComboBox o el texto del TextField

        cmbFiltro.setOnAction(e -> aplicarFiltros());

        txtFiltro.textProperty().addListener(
                (obs, anterior, nuevo) -> aplicarFiltros()
        );
    }


    /** Aplica los filtros de búsqueda y tipo a la lista filtrada */
    private void aplicarFiltros() {

        // Obtiene el tipo de producto seleccionado en el ComboBox de filtro
        String tipo = cmbFiltro.getValue();

        // Obtiene el texto ingresado en el TextField de búsqueda y lo convierte a minúsculas y sin espacios al inicio o final
        String busqueda = txtFiltro.getText()
                .toLowerCase()
                .trim();

        // Aplica los filtros a la lista filtrada usando un predicado que verifica si cada producto coincide con el tipo y la búsqueda
        listaFiltrada.setPredicate(producto -> {

            boolean coincideTipo =
                    // Si el tipo es "Todos", todos los productos coinciden; si no, solo los productos del tipo seleccionado coinciden
                    tipo.equals("Todos") ||
                            (producto instanceof FiguraAnime &&
                                    tipo.equals(FiguraAnime.TIPO)) ||
                            (producto instanceof Manga &&
                                    tipo.equals(Manga.TIPO));

            // Verifica si el identificador o el nombre del producto contienen la cadena de búsqueda (ignorando mayúsculas y minúsculas)
            boolean coincideBusqueda =
                    producto.getIdentificador().toLowerCase().contains(busqueda) ||
                            producto.getNombre().toLowerCase().contains(busqueda);

            // Devuelve true si el producto coincide con ambos filtros (tipo y búsqueda), false si no
            return coincideTipo && coincideBusqueda;
        });
    }


    /** Actualiza los indicadores de cantidad y valor total */
    private void actualizarIndicadores() {

        // Cantidad total de productos
        int cantidad = listaProductos.size();

        // Suma del valor calculado de todos los productos
        double valorTotal = listaProductos.stream()
                .mapToDouble(Productos::calcularPrecio)
                .sum();

        // Actualiza las etiquetas de cantidad y valor total con los valores calculados
        
        lblProdCant.setText(""+cantidad);

        lblPrecioTotal.setText(formatearPrecio(valorTotal));
    }
}
