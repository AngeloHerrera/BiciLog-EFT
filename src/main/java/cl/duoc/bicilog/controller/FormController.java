package cl.duoc.bicilog.controller;

import cl.duoc.bicilog.exception.PersistenciaException;
import cl.duoc.bicilog.exception.ValidacionException;
import cl.duoc.bicilog.model.*;
import cl.duoc.bicilog.repository.BiciLogRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormController {

    @FXML private Label lblTituloForm;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cbEstado;

    @FXML private CheckBox chkNuevoRemitente;
    @FXML private ComboBox<Remitente> cbRemitente;
    @FXML private VBox boxNuevoRemitente;
    @FXML private TextField txtRemCodigo;
    @FXML private TextField txtRemNombre;
    @FXML private TextField txtRemCorreo;

    @FXML private VBox boxDocumentos;
    @FXML private TextField txtKilometros;
    @FXML private ComboBox<String> cbPrioridad;

    @FXML private VBox boxPaquete;
    @FXML private ComboBox<String> cbTamano;
    @FXML private ComboBox<String> cbProteccion;

    @FXML private Label lblErrorForm;

    private BiciLogRepository repository;
    private OrdenEnvio ordenEdicion;
    private boolean guardadoExitoso = false;
    private String mensajeResultado = "";

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(EnvioDocumentos.TIPO, EnvioPaquete.TIPO));
        cbEstado.setItems(FXCollections.observableArrayList(OrdenEnvio.ESTADOS_VALIDOS));
        cbPrioridad.setItems(FXCollections.observableArrayList("normal", "urgente"));
        cbTamano.setItems(FXCollections.observableArrayList("pequeño", "mediano"));
        cbProteccion.setItems(FXCollections.observableArrayList("simple", "reforzada"));

        cbTipo.setValue(EnvioDocumentos.TIPO);
        cbEstado.setValue("Pendiente");
        cbPrioridad.setValue("normal");
        cbTamano.setValue("pequeño");
        cbProteccion.setValue("simple");

        actualizarCamposPorTipo(EnvioDocumentos.TIPO);
        cbTipo.valueProperty().addListener((obs, ant, nuevo) -> actualizarCamposPorTipo(nuevo));

        toggleModoRemitente(false);
        chkNuevoRemitente.selectedProperty().addListener((obs, ant, nuevo) -> toggleModoRemitente(nuevo));
    }

    public void inicializarDatos(BiciLogRepository repository, OrdenEnvio ordenEdicion) {
        this.repository = repository;
        this.ordenEdicion = ordenEdicion;

        try {
            cbRemitente.setItems(FXCollections.observableArrayList(repository.obtenerRemitentes()));
            if (!cbRemitente.getItems().isEmpty()) {
                cbRemitente.getSelectionModel().selectFirst();
            }
        } catch (PersistenciaException e) {
            lblErrorForm.setText("Error al cargar remitentes: " + e.getMessage());
        }

        if (ordenEdicion != null) {
            lblTituloForm.setText("Editar Solicitud " + ordenEdicion.getCodigo());
            txtCodigo.setText(ordenEdicion.getCodigo());
            txtCodigo.setDisable(true); // RF4: código inmutable al editar
            txtDescripcion.setText(ordenEdicion.getDescripcion());
            txtCantidad.setText(String.valueOf(ordenEdicion.getCantidadEnvios()));
            cbEstado.setValue(ordenEdicion.getEstado());

            for (Remitente r : cbRemitente.getItems()) {
                if (r.getCodigo().equals(ordenEdicion.getRemitente().getCodigo())) {
                    cbRemitente.setValue(r);
                    break;
                }
            }

            if (ordenEdicion instanceof EnvioDocumentos doc) {
                cbTipo.setValue(EnvioDocumentos.TIPO);
                txtKilometros.setText(String.valueOf(doc.getKilometros()));
                cbPrioridad.setValue(doc.getPrioridad());
            } else if (ordenEdicion instanceof EnvioPaquete paq) {
                cbTipo.setValue(EnvioPaquete.TIPO);
                cbTamano.setValue(paq.getTamano());
                cbProteccion.setValue(paq.getProteccion());
            }
        } else {
            lblTituloForm.setText("Registrar Nueva Solicitud");
            cbEstado.setValue("Pendiente");
            cbEstado.setDisable(true); // C6: toda solicitud nueva inicia en Pendiente
        }
    }

    // RF6: Habilitar únicamente los campos propios del tipo elegido
    private void actualizarCamposPorTipo(String tipo) {
        boolean esDoc = EnvioDocumentos.TIPO.equals(tipo);
        boxDocumentos.setDisable(!esDoc);
        boxPaquete.setDisable(esDoc);
    }

    private void toggleModoRemitente(boolean nuevo) {
        cbRemitente.setDisable(nuevo);
        boxNuevoRemitente.setDisable(!nuevo);
    }

    @FXML
    private void onGuardar() {
        lblErrorForm.setText("");
        try {
            String codigo = txtCodigo.getText();
            String descripcion = txtDescripcion.getText();
            int cantidad = parsearEntero(txtCantidad.getText(), "La cantidad de envíos debe ser un número entero.");
            String estado = cbEstado.getValue();

            Remitente remitente;
            boolean esRemitenteNuevo = chkNuevoRemitente.isSelected();
            if (esRemitenteNuevo) {
                remitente = new Remitente(
                        txtRemCodigo.getText(),
                        txtRemNombre.getText(),
                        txtRemCorreo.getText()
                );
            } else {
                remitente = cbRemitente.getValue();
                if (remitente == null) {
                    throw new ValidacionException("Debe seleccionar un remitente existente o registrar uno nuevo.");
                }
            }

            OrdenEnvio orden;
            if (EnvioDocumentos.TIPO.equals(cbTipo.getValue())) {
                int km = parsearEntero(txtKilometros.getText(), "Los kilómetros deben ser un número entero.");
                orden = new EnvioDocumentos(codigo, descripcion, cantidad, estado, remitente, km, cbPrioridad.getValue());
            } else {
                orden = new EnvioPaquete(codigo, descripcion, cantidad, estado, remitente, cbTamano.getValue(), cbProteccion.getValue());
            }

            if (ordenEdicion == null) {
                repository.registrarOrden(orden, esRemitenteNuevo);
                mensajeResultado = "Solicitud " + orden.getCodigo() + " registrada exitosamente.";
            } else {
                repository.actualizarOrden(orden);
                mensajeResultado = "Solicitud " + orden.getCodigo() + " actualizada exitosamente.";
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (ValidacionException | PersistenciaException e) {
            lblErrorForm.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        guardadoExitoso = false;
        cerrarVentana();
    }

    private int parsearEntero(String texto, String mensajeError) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException(mensajeError);
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() { return guardadoExitoso; }
    public String getMensajeResultado() { return mensajeResultado; }
}
