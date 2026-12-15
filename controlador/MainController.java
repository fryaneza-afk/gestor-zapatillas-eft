package cl.duoc.zapatillas.controlador;

import cl.duoc.zapatillas.excepciones.PersistenciaException;
import cl.duoc.zapatillas.modelo.Zapatilla;
import cl.duoc.zapatillas.repositorio.ZapatillaRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Label lblTotalElementos;
    @FXML private Label lblSumaPrecios;

    @FXML private TableView<Zapatilla> tablaZapatillas;
    @FXML private TableColumn<Zapatilla, String> colCodigo;
    @FXML private TableColumn<Zapatilla, String> colTipo;
    @FXML private TableColumn<Zapatilla, String> colMarcaModelo;
    @FXML private TableColumn<Zapatilla, Number> colTalla;
    @FXML private TableColumn<Zapatilla, String> colProveedor;
    @FXML private TableColumn<Zapatilla, String> colEstado;
    @FXML private TableColumn<Zapatilla, String> colPrecioFinal;

    private ZapatillaRepository repository;
    private final ObservableList<Zapatilla> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Zapatilla> listaFiltrada;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarEstilosPorEstado();

        cbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "DEPORTIVA", "URBANA"));
        cbFiltroTipo.setValue("Todos");

        listaFiltrada = new FilteredList<>(listaMaestra, z -> true);
        tablaZapatillas.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
    }

    public void setRepository(ZapatillaRepository repository) {
        this.repository = repository;
        cargarDatos();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipo()));
        colMarcaModelo.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getMarca() + " " + cell.getValue().getModelo()));
        colTalla.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getTalla()));
        colProveedor.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getProveedor().getNombre()));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado()));
        colPrecioFinal.setCellValueFactory(cell ->
                new SimpleStringProperty(formatoMoneda.format(cell.getValue().calcularPrecioFinal())));
    }

    private void configurarEstilosPorEstado() {
        tablaZapatillas.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Zapatilla item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("fila-disponible", "fila-reservada", "fila-agotada");
                if (item != null && !empty) {
                    if ("Disponible".equalsIgnoreCase(item.getEstado())) {
                        getStyleClass().add("fila-disponible");
                    } else if ("Reservada".equalsIgnoreCase(item.getEstado())) {
                        getStyleClass().add("fila-reservada");
                    } else if ("Agotada".equalsIgnoreCase(item.getEstado())) {
                        getStyleClass().add("fila-agotada");
                    }
                }
            }
        });
    }

    private void cargarDatos() {
        try {
            listaMaestra.setAll(repository.obtenerTodas());
            actualizarIndicadores();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cbFiltroTipo.getValue();

        listaFiltrada.setPredicate(z -> {
            boolean coincideTipo = "Todos".equals(tipoSeleccionado) || z.getTipo().equalsIgnoreCase(tipoSeleccionado);
            boolean coincideTexto = texto.isEmpty()
                    || z.getCodigo().toLowerCase().contains(texto)
                    || z.getProveedor().getNombre().toLowerCase().contains(texto)
                    || z.getProveedor().getRut().toLowerCase().contains(texto);
            return coincideTipo && coincideTexto;
        });
        actualizarIndicadores();
    }

    private void actualizarIndicadores() {
        int cantidad = listaMaestra.size();
        double suma = 0.0;
        for (Zapatilla z : listaMaestra) {
            suma += z.calcularPrecioFinal();
        }
        lblTotalElementos.setText(String.valueOf(cantidad));
        lblSumaPrecios.setText(formatoMoneda.format(suma));
    }

    @FXML
    private void handleNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditar() {
        Zapatilla seleccionada = tablaZapatillas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una zapatilla de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void handleEliminar() {
        Zapatilla seleccionada = tablaZapatillas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una zapatilla de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar " + seleccionada.obtenerResumen() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro permanentemente de MySQL.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminar(seleccionada.getCodigo());
                cargarDatos();
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormulario(Zapatilla zapatillaEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/zapatillas/vista/FormularioView.fxml"));
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.inicializarDatos(repository, zapatillaEditar);

            Stage stage = new Stage();
            stage.setTitle(zapatillaEditar == null ? "Nueva Zapatilla" : "Editar Zapatilla");
            stage.initModality(Modality.APPLICATION_MODAL);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/cl/duoc/zapatillas/css/estilos.css").toExternalForm());
            stage.setScene(scene);
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir vista", "No se pudo cargar el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}