package cl.duoc.armonia.controller;

import cl.duoc.armonia.dao.ProductosDAO;
import cl.duoc.armonia.dao.ProductosDAOImpl;
import cl.duoc.armonia.dao.PersistenciaException;
import cl.duoc.armonia.model.Manga;
import cl.duoc.armonia.model.Productos;
import cl.duoc.armonia.model.Figura_Anime;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

/**
 * Controlador de la ventana principal: formulario, tabla y área de mensajes.
 * Accede a los datos únicamente a través de la interfaz InstrumentoDAO.
 */
public class MainController {

    // =====================================================================
    // EP3: asigna aquí tu implementación de InstrumentoDAO
    //      (por ejemplo: = new MiImplementacionDAO();).
    //      No es necesario modificar ninguna otra parte de esta clase.
    // =====================================================================
    private final ProductosDAO dao = new ProductosDAOImpl();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtAntiguedad;
    @FXML private TextField txtPeso;
    @FXML private TextField txtMarca;
    @FXML private CheckBox chkAfinada;
    @FXML private CheckBox chkPrestamo;
    @FXML private CheckBox chkSoporte;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Productos> tabla;
    @FXML private TableColumn<Productos, Integer> colId;
    @FXML private TableColumn<Productos, String> colTipo;
    @FXML private TableColumn<Productos, String> colNombre;
    @FXML private TableColumn<Productos, Integer> colAntiguedad;
    @FXML private TableColumn<Productos, Double> colPeso;
    @FXML private TableColumn<Productos, String> colTarifa;

    @FXML private Label lblMensaje;

    /** Instrumento que se está editando; null cuando el formulario registra uno nuevo. */
    private Productos productosEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Figura_Anime.TIPO, Manga.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colAntiguedad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAntiguedad()));
        colPeso.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPeso()));
        colTarifa.setCellValueFactory(c ->
                new SimpleStringProperty(formatearTarifa(c.getValue().calcularTarifaArriendo())));
        tabla.setPlaceholder(new Label("No hay instrumentos para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Productos productos;
        try {
            productos = crearInstrumentoDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (productosEnEdicion == null) {
                dao.insertar(productos);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(productos) + " registrado correctamente.");
            } else {
                productos.setId(productosEnEdicion.getId());
                dao.actualizar(productos);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(productos) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Productos seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un instrumento de la tabla para editar.");
            return;
        }
        productosEnEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtNombre.setText(seleccionado.getNombre());
        txtAntiguedad.setText(String.valueOf(seleccionado.getAntiguedad()));
        txtPeso.setText(String.valueOf(seleccionado.getPeso()));
        if (seleccionado instanceof Figura_Anime figuraAnime) {
            txtMarca.setText(figuraAnime.getMarca());
            chkAfinada.setSelected(figuraAnime.isAfinada());
            chkPrestamo.setSelected(figuraAnime.cambioEstado());
        } else if (seleccionado instanceof Manga manga) {
            chkSoporte.setSelected(manga.isIncluyeSoporte());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombre.requestFocus();
        mostrarInfo("Editando: " + describir(seleccionado)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        Productos seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un instrumento de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            if (productosEnEdicion != null && productosEnEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer todos los instrumentos desde el almacenamiento y las muestra en la tabla. */
    private void cargarTabla() {
        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de InstrumentoDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Productos crearInstrumentoDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de instrumento.");
        }
        String nombre = txtNombre.getText();
        int antiguedad = leerEntero(txtAntiguedad.getText(), "La antigüedad debe ser un número entero.");
        double peso = leerDecimal(txtPeso.getText(), "El peso debe ser un número.");

        if (Figura_Anime.TIPO.equals(tipo)) {
            return new Figura_Anime(nombre, antiguedad, peso, txtMarca.getText(),
                    chkAfinada.isSelected(), chkPrestamo.isSelected());
        }
        return new Manga(nombre, antiguedad, peso, chkSoporte.isSelected());
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esGuitarra = Figura_Anime.TIPO.equals(cbTipo.getValue());
        boolean esTeclado = Manga.TIPO.equals(cbTipo.getValue());
        txtMarca.setDisable(!esGuitarra);
        chkAfinada.setDisable(!esGuitarra);
        chkPrestamo.setDisable(!esGuitarra);
        chkSoporte.setDisable(!esTeclado);
    }

    private void limpiarFormulario() {
        productosEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtNombre.clear();
        txtAntiguedad.clear();
        txtPeso.clear();
        txtMarca.clear();
        chkAfinada.setSelected(false);
        chkPrestamo.setSelected(false);
        chkSoporte.setSelected(false);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Productos productos) {
        return productos.getNombre() + " (" + productos.getTipo() + ")";
    }

    private String formatearTarifa(double tarifa) {
        return String.format(LOCALE_CL, "$%,.0f", tarifa);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
