package cl.duoc.zapatillas.controlador;

import cl.duoc.zapatillas.excepciones.PersistenciaException;
import cl.duoc.zapatillas.excepciones.ValidacionException;
import cl.duoc.zapatillas.modelo.Proveedor;
import cl.duoc.zapatillas.modelo.Zapatilla;
import cl.duoc.zapatillas.modelo.ZapatillaDeportiva;
import cl.duoc.zapatillas.modelo.ZapatillaUrbana;
import cl.duoc.zapatillas.repositorio.ZapatillaRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtTalla;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<String> cbEstado;

    @FXML private VBox boxDeportiva;
    @FXML private ComboBox<String> cbDisciplina;
    @FXML private ComboBox<String> cbAmortiguacion;

    @FXML private VBox boxUrbana;
    @FXML private ComboBox<String> cbMaterial;
    @FXML private CheckBox chkEdicionLimitada;

    @FXML private ComboBox<Proveedor> cbProveedor;
    @FXML private CheckBox chkNuevoProveedor;
    @FXML private GridPane gridNuevoProveedor;
    @FXML private TextField txtRutProveedor;
    @FXML private TextField txtNombreProveedor;
    @FXML private TextField txtTelefonoProveedor;

    private ZapatillaRepository repository;
    private Zapatilla zapatillaEditar;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("DEPORTIVA", "URBANA"));
        cbEstado.setItems(FXCollections.observableArrayList("Disponible", "Reservada", "Agotada"));
        cbDisciplina.setItems(FXCollections.observableArrayList("Running", "Basketball", "Fútbol", "Training"));
        cbAmortiguacion.setItems(FXCollections.observableArrayList("Aire", "Gel", "Espuma EVA"));
        cbMaterial.setItems(FXCollections.observableArrayList("Cuero", "Gamuzado", "Lona", "Sintético"));

        cbTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarCamposPorTipo(newVal));
        chkNuevoProveedor.selectedProperty().addListener((obs, oldVal, nuevo) -> {
            gridNuevoProveedor.setDisable(!nuevo);
            cbProveedor.setDisable(nuevo);
        });

        cbTipo.setValue("DEPORTIVA");
        cbEstado.setValue("Disponible");
        actualizarCamposPorTipo("DEPORTIVA");
    }

    public void inicializarDatos(ZapatillaRepository repository, Zapatilla zapatillaEditar) {
        this.repository = repository;
        this.zapatillaEditar = zapatillaEditar;

        try {
            cbProveedor.setItems(FXCollections.observableArrayList(repository.obtenerProveedores()));
        } catch (PersistenciaException e) {
            mostrarError("No se pudieron cargar los proveedores: " + e.getMessage());
        }

        if (zapatillaEditar != null) {
            lblTitulo.setText("Editar Zapatilla");
            txtCodigo.setText(zapatillaEditar.getCodigo());
            txtCodigo.setDisable(true);
            cbTipo.setValue(zapatillaEditar.getTipo());
            txtMarca.setText(zapatillaEditar.getMarca());
            txtModelo.setText(zapatillaEditar.getModelo());
            txtTalla.setText(String.valueOf(zapatillaEditar.getTalla()));
            txtPrecioBase.setText(String.valueOf((int) zapatillaEditar.getPrecioBase()));
            cbEstado.setValue(zapatillaEditar.getEstado());
            cbProveedor.setValue(zapatillaEditar.getProveedor());

            if (zapatillaEditar instanceof ZapatillaDeportiva dep) {
                cbDisciplina.setValue(dep.getDisciplina());
                cbAmortiguacion.setValue(dep.getAmortiguacion());
            } else if (zapatillaEditar instanceof ZapatillaUrbana urb) {
                cbMaterial.setValue(urb.getMaterial());
                chkEdicionLimitada.setSelected(urb.isEdicionLimitada());
            }
            actualizarCamposPorTipo(zapatillaEditar.getTipo());
        } else {
            cbEstado.setValue("Disponible");
            cbEstado.setDisable(true);
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esDeportiva = "DEPORTIVA".equals(tipo);
        boxDeportiva.setDisable(!esDeportiva);
        boxUrbana.setDisable(esDeportiva);
    }

    @FXML
    private void handleGuardar() {
        try {
            Zapatilla zapatilla = construirYValidarZapatilla();
            if (zapatillaEditar == null) {
                repository.registrar(zapatilla);
            } else {
                repository.actualizar(zapatilla);
            }
            guardadoExitoso = true;
            cerrarVentana();
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error en base de datos: " + e.getMessage());
        }
    }

    private Zapatilla construirYValidarZapatilla() throws ValidacionException {
        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim().toUpperCase();
        if (!codigo.matches("^ZAP-\\d{4}$")) {
            throw new ValidacionException("El código debe respetar el formato ZAP-0000 (ejemplo: ZAP-1004).");
        }

        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Debe seleccionar un tipo de zapatilla.");
        }

        String marca = txtMarca.getText() == null ? "" : txtMarca.getText().trim();
        String modelo = txtModelo.getText() == null ? "" : txtModelo.getText().trim();
        if (marca.isEmpty() || modelo.isEmpty()) {
            throw new ValidacionException("La marca y el modelo son obligatorios.");
        }

        int talla;
        try {
            talla = Integer.parseInt(txtTalla.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("La talla debe ser un número entero válido.");
        }
        if (talla < 34 || talla > 50) {
            throw new ValidacionException("La talla debe estar entre 34 y 50.");
        }

        double precioBase;
        try {
            precioBase = Double.parseDouble(txtPrecioBase.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El precio base debe ser un valor numérico válido.");
        }
        if (precioBase <= 0 || precioBase > 5000000) {
            throw new ValidacionException("El precio base debe ser mayor a $0 y menor o igual a $5.000.000.");
        }

        String estado = cbEstado.getValue();
        if (estado == null) {
            throw new ValidacionException("Debe seleccionar un estado válido.");
        }

        Proveedor proveedor = obtenerYValidarProveedor();

        if ("DEPORTIVA".equals(tipo)) {
            if (cbDisciplina.getValue() == null || cbAmortiguacion.getValue() == null) {
                throw new ValidacionException("Para zapatillas deportivas debe seleccionar disciplina y amortiguación.");
            }
            return new ZapatillaDeportiva(
                    codigo, marca, modelo, talla, precioBase, estado, proveedor,
                    cbDisciplina.getValue(), cbAmortiguacion.getValue()
            );
        } else {
            if (cbMaterial.getValue() == null) {
                throw new ValidacionException("Para zapatillas urbanas debe seleccionar el material.");
            }
            return new ZapatillaUrbana(
                    codigo, marca, modelo, talla, precioBase, estado, proveedor,
                    cbMaterial.getValue(), chkEdicionLimitada.isSelected()
            );
        }
    }

    private Proveedor obtenerYValidarProveedor() throws ValidacionException {
        if (chkNuevoProveedor.isSelected()) {
            String rut = txtRutProveedor.getText() == null ? "" : txtRutProveedor.getText().trim().toUpperCase();
            String nombre = txtNombreProveedor.getText() == null ? "" : txtNombreProveedor.getText().trim();
            String telefono = txtTelefonoProveedor.getText() == null ? "" : txtTelefonoProveedor.getText().trim();

            if (!rut.matches("^\\d{7,8}-[0-9K]$")) {
                throw new ValidacionException("El RUT del proveedor debe tener formato 12345678-9 o 12345678-K.");
            }
            if (nombre.isEmpty()) {
                throw new ValidacionException("El nombre del nuevo proveedor es obligatorio.");
            }
            if (!telefono.matches("^\\d{9}$")) {
                throw new ValidacionException("El teléfono del proveedor debe tener exactamente 9 dígitos.");
            }
            return new Proveedor(rut, nombre, telefono);
        } else {
            Proveedor seleccionado = cbProveedor.getValue();
            if (seleccionado == null) {
                throw new ValidacionException("Debe seleccionar un proveedor existente o marcar 'Registrar un nuevo proveedor'.");
            }
            return seleccionado;
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Validación");
        alert.setHeaderText("Revise los datos ingresados");
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }
}