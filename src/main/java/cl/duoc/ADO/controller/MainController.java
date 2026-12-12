package cl.duoc.ADO.controller;

import cl.duoc.ADO.dao.PersistenciaException;
import cl.duoc.ADO.dao.ProductosDAO;
import cl.duoc.ADO.dao.ProductosDAOImpl;
import cl.duoc.ADO.model.FiguraAnime;
import cl.duoc.ADO.model.Manga;
import cl.duoc.ADO.model.Productos;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.text.NumberFormat;
import java.util.Locale;

public class MainController {

    private final ProductosDAO dao = new ProductosDAOImpl();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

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

    @FXML private Label lblMensaje;

    private Productos productoEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(FiguraAnime.TIPO, Manga.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbIdioma.setItems(FXCollections.observableArrayList(Manga.IDIOMAS_DISPONIBLES));

        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIdentificador()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(
                (c.getValue() instanceof FiguraAnime) ? FiguraAnime.TIPO : Manga.TIPO));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colEmpresa.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmpresa()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPrecio.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecio())));

        tabla.setPlaceholder(new Label("No hay productos para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        Productos producto;
        try {
            producto = crearProductoDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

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

    @FXML
    private void onCambiarEstado(){
        Productos seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para editar.");
            return;
        } else if (seleccionado.getEstado().equals("DEVUELTO")){
            mostrarError("No se puede cambiar el estado 'DEVUELTO'.");
            return;
        }


        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Confirmar cambio de estado");
        alert.setHeaderText("¿Deseas cambiar el estado de este registro?");
        alert.setContentText("No se puede volver al estado acutal una vez se cambia.");

        if (alert.showAndWait().get() == ButtonType.OK) {

            if (seleccionado instanceof Manga) {
                ((Manga) seleccionado).cambioEstado();

            } else if (seleccionado instanceof FiguraAnime) {
                ((FiguraAnime) seleccionado).cambioEstado();

            }

            try {
                dao.actualizar(seleccionado);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(seleccionado) + " actualizado correctamente.");

            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        } else {
            mostrarInfo("Cambio de estado cancelado.");
        }
    }

    @FXML
    private void onEditar() {
        Productos seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para editar.");
            return;
        }

        productoEnEdicion = seleccionado;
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

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);


        txtNombre.requestFocus();
        mostrarInfo("Editando: " + describir(seleccionado) + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Productos seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para eliminar.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Confirmar eliminación");
        alert.setHeaderText("¿Deseas eliminar este registro?");
        alert.setContentText("Esta acción no se puede deshacer.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            try {
                dao.eliminar(seleccionado.getIdentificador());
                if (productoEnEdicion != null &&
                        productoEnEdicion.getIdentificador().equals(seleccionado.getIdentificador())) {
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

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private Productos crearProductoDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de producto.");
        }

        String id = txtIdentificador.getText() != null ? txtIdentificador.getText().trim().toUpperCase() : "";
        String nombre = txtNombre.getText() != null ? txtNombre.getText().trim() : "";
        String empresa = txtEmpresa.getText() != null ? txtEmpresa.getText().trim() : "";

        Productos producto;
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

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esFigura = FiguraAnime.TIPO.equals(tipo);
        boolean esManga = Manga.TIPO.equals(tipo);

        txtTamanio.setDisable(!esFigura);
        chkEdicionLimitada.setDisable(!esFigura);

        cbIdioma.setDisable(!esManga);
        chkTraducido.setDisable(!esManga);
    }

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

    private String formatearPrecio(double valor) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(LOCALE_CL);
        nf.setMaximumFractionDigits(0);
        return nf.format(valor);
    }

    private String describir(Productos p) {
        return p.getNombre() + " [" + p.getIdentificador() + "]";
    }

    private void mostrarError(String msg) {
        lblMensaje.setStyle("-fx-text-fill: #b00020; -fx-font-weight: bold;");
        lblMensaje.setText(msg);
    }

    private void mostrarExito(String msg) {
        lblMensaje.setStyle("-fx-text-fill: #1b5e20; -fx-font-weight: bold;");
        lblMensaje.setText(msg);
    }

    private void mostrarInfo(String msg) {
        lblMensaje.setStyle("-fx-text-fill: #0d47a1;");
        lblMensaje.setText(msg);
    }
}
