package cl.duoc.tecnorescate.controller;

import cl.duoc.tecnorescate.dao.OrdenRecuperacionSQLDAO;
import cl.duoc.tecnorescate.dao.SolicitanteSQLDAO;
import cl.duoc.tecnorescate.model.OrdenRecuperacion;
import cl.duoc.tecnorescate.model.RecuperacionDisco;
import cl.duoc.tecnorescate.model.RecuperacionMemoria;
import cl.duoc.tecnorescate.repository.OrdenRecuperacionRepository;
import cl.duoc.tecnorescate.repository.SolicitanteRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class OrdenRecuperacionController {
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TableView<OrdenRecuperacion> tblOrdenes;
    @FXML private TableColumn<OrdenRecuperacion, String> colCodigo;
    @FXML private TableColumn<OrdenRecuperacion, String> colTipo;
    @FXML private TableColumn<OrdenRecuperacion, String> colEntidad;
    @FXML private TableColumn<OrdenRecuperacion, String> colEstado;
    @FXML private TableColumn<OrdenRecuperacion, Double> colValor;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    private final OrdenRecuperacionRepository ordenRepository =
            new OrdenRecuperacionRepository(new OrdenRecuperacionSQLDAO());
    private final SolicitanteRepository solicitanteRepository =
            new SolicitanteRepository(new SolicitanteSQLDAO());
    private ObservableList<OrdenRecuperacion> listaOrdenes =
            FXCollections.observableArrayList();
    private FilteredList<OrdenRecuperacion> listaFiltrada;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarFiltro();
        cargarOrdenes();
        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> filtrar());
        cmbTipo.getItems().addAll(
                "Todos",
                "RecuperacionDisco",
                "RecuperacionMemoria"
        );
        cmbTipo.setValue("Todos");
        cmbTipo.valueProperty().addListener((observable, anterior, nuevo) -> filtrar());
        btnNuevo.setOnAction(event -> abrirFormulario());
        btnEditar.setOnAction(event -> editarOrden());
        btnEliminar.setOnAction(event -> eliminarOrden());
    }

    private void configurarTabla() {

        colCodigo.setCellValueFactory(
                new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(cell -> {
            OrdenRecuperacion orden = cell.getValue();

            String tipo = orden instanceof RecuperacionDisco
                    ? "RecuperacionDisco"
                    : "RecuperacionMemoria";
            return new javafx.beans.property.SimpleStringProperty(tipo);
        });
        colEntidad.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getSolicitante().getNombre()));
        colEstado.setCellValueFactory(
                new PropertyValueFactory<>("estado"));
        colValor.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        cell.getValue().calcularValor()));
        colValor.setCellFactory(column ->
                new TableCell<OrdenRecuperacion, Double>() {
                    @Override
                    protected void updateItem(Double valor, boolean vacio) {
                        super.updateItem(valor, vacio);
                        if (vacio || valor == null) {
                            setText(null);
                        } else {
                            setText("$" + String.format("%.0f", valor));
                        }
                    }
                });
    }

    private void cargarOrdenes() {

        try {
            List<OrdenRecuperacion> ordenes = ordenRepository.listar();
            listaOrdenes.setAll(ordenes);
            listaFiltrada = new FilteredList<>(listaOrdenes, orden -> true);
            tblOrdenes.setItems(listaFiltrada);

        } catch (RuntimeException e) {
            e.printStackTrace();
            mostrarError("Error al cargar solicitudes", e.getMessage());
        }
    }

    private void configurarFiltro() {
        listaFiltrada = new FilteredList<>(listaOrdenes, orden -> true);
    }

    private void filtrar() {

        if (listaFiltrada == null) {
            return;
        }

        String busqueda = txtBuscar.getText() == null
                ? ""
                : txtBuscar.getText().toLowerCase().trim();

        String tipo = cmbTipo.getValue();
        listaFiltrada.setPredicate(orden -> {

            boolean coincideCodigo = orden.getCodigo()
                    .toLowerCase().contains(busqueda);
            boolean coincideSolicitante = orden.getSolicitante()
                    .getNombre().toLowerCase().contains(busqueda);
            boolean coincideTipo;
            if (tipo == null || tipo.equals("Todos")) {
                coincideTipo = true;
            } else if (tipo.equals("RecuperacionDisco")) {
                coincideTipo = orden instanceof RecuperacionDisco;
            } else {
                coincideTipo = orden instanceof RecuperacionMemoria;
            }

            return (coincideCodigo || coincideSolicitante) && coincideTipo;
        });
    }

    private void abrirFormulario() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/tecnorescate/view/formulario.fxml")
            );

            Parent root = loader.load();

            Stage ventana = new Stage();
            ventana.setTitle("Nueva solicitud");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(new Scene(root));
            ventana.showAndWait();
            cargarOrdenes();
        } catch (IOException e) {
            mostrarError("Error al abrir formulario", e.getMessage());
        }
    }

    private void editarOrden() {

        OrdenRecuperacion seleccionada =
                tblOrdenes.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarError("Editar solicitud",
                    "Seleccione una solicitud primero.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/tecnorescate/view/formulario.fxml")
            );

            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.setOrdenEditar(seleccionada);

            Stage ventana = new Stage();
            ventana.setTitle("Editar solicitud");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(new Scene(root));
            ventana.showAndWait();

            cargarOrdenes();

        } catch (IOException e) {
            mostrarError("Error al editar solicitud", e.getMessage());
        }
    }

    private void eliminarOrden() {

        OrdenRecuperacion seleccionada =
                tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Eliminar solicitud",
                    "Seleccione una solicitud primero.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar solicitud");
        confirmacion.setHeaderText("¿Desea eliminar esta solicitud?");
        confirmacion.setContentText(seleccionada.getCodigo());

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {
            try {
                ordenRepository.eliminar(seleccionada.getCodigo());
                cargarOrdenes();
            } catch (RuntimeException e) {
                mostrarError("Error al eliminar", e.getMessage());
            }
        }
    }
    private void mostrarError(String titulo, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}