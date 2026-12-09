package cl.duoc.bicilog.controller;

import cl.duoc.bicilog.app.App;
import cl.duoc.bicilog.exception.PersistenciaException;
import cl.duoc.bicilog.model.OrdenEnvio;
import cl.duoc.bicilog.repository.BiciLogRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<OrdenEnvio> tblOrdenes;
    @FXML private TableColumn<OrdenEnvio, String> colCodigo;
    @FXML private TableColumn<OrdenEnvio, String> colTipo;
    @FXML private TableColumn<OrdenEnvio, String> colRemitente;
    @FXML private TableColumn<OrdenEnvio, String> colDescripcion;
    @FXML private TableColumn<OrdenEnvio, String> colEstado;
    @FXML private TableColumn<OrdenEnvio, String> colValor;
    @FXML private Label lblMensaje;
    @FXML private Label lblResumen;

    private final ObservableList<OrdenEnvio> datosTabla = FXCollections.observableArrayList();
    private final NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
    private BiciLogRepository repository;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colRemitente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRemitente().toString()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(formatoCLP.format(c.getValue().calcularValor())));

        tblOrdenes.setItems(datosTabla);
        tblOrdenes.setPlaceholder(new Label("No hay solicitudes registradas o que coincidan con la búsqueda."));

        // RF3: Búsqueda dinámica en tiempo real sin botón de confirmación
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltroTiempoReal(nuevo));
    }

    public void setRepository(BiciLogRepository repository) {
        this.repository = repository;
        recargarDesdeBD();
    }

    private void recargarDesdeBD() {
        try {
            List<OrdenEnvio> lista = repository.cargarTodas();
            aplicarFiltroTiempoReal(txtBuscar.getText());
            mostrarExito("Datos sincronizados con MySQL (" + lista.size() + " solicitudes).");
        } catch (PersistenciaException e) {
            datosTabla.clear();
            actualizarResumen();
            mostrarError("Error de conexión con MySQL: " + e.getMessage());
        }
    }

    private void aplicarFiltroTiempoReal(String texto) {
        if (repository == null) return;
        List<OrdenEnvio> filtradas = repository.buscar(texto);
        datosTabla.setAll(filtradas);
        actualizarResumen();
    }

    private void actualizarResumen() {
        double sumaVisible = 0;
        for (OrdenEnvio o : datosTabla) {
            sumaVisible += o.calcularValor();
        }
        lblResumen.setText("Mostrando: " + datosTabla.size() + " solicitudes | Total: " + formatoCLP.format(sumaVisible));
    }

    @FXML
    private void onRegistrar() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        OrdenEnvio seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una solicitud de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        OrdenEnvio seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una solicitud de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la solicitud " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText(seleccionada.obtenerResumen());

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarOrden(seleccionada.getCodigo());
                aplicarFiltroTiempoReal(txtBuscar.getText());
                mostrarExito("Solicitud " + seleccionada.getCodigo() + " eliminada correctamente.");
            } catch (PersistenciaException e) {
                mostrarError("No se pudo eliminar: " + e.getMessage());
            }
        }
    }

    private void abrirFormulario(OrdenEnvio ordenAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/bicilog/view/form-view.fxml"));
            Scene scene = new Scene(loader.load(), 640, 580);
            scene.getStylesheets().add(Objects.requireNonNull(
                    App.class.getResource("/cl/duoc/bicilog/view/bicilog.css")).toExternalForm());

            FormController formController = loader.getController();
            formController.inicializarDatos(repository, ordenAEditar);

            Stage modal = new Stage();
            modal.setTitle(ordenAEditar == null ? "BiciLog · Nueva Solicitud" : "BiciLog · Editar " + ordenAEditar.getCodigo());
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tblOrdenes.getScene().getWindow());
            modal.setResizable(false);
            modal.setScene(scene);
            modal.showAndWait();

            if (formController.isGuardadoExitoso()) {
                aplicarFiltroTiempoReal(txtBuscar.getText());
                mostrarExito(formController.getMensajeResultado());
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarExito(String msg) {
        lblMensaje.getStyleClass().removeAll("msg-error");
        if (!lblMensaje.getStyleClass().contains("msg-ok")) {
            lblMensaje.getStyleClass().add("msg-ok");
        }
        lblMensaje.setText(msg);
    }

    private void mostrarError(String msg) {
        lblMensaje.getStyleClass().removeAll("msg-ok");
        if (!lblMensaje.getStyleClass().contains("msg-error")) {
            lblMensaje.getStyleClass().add("msg-error");
        }
        lblMensaje.setText(msg);
    }
}
