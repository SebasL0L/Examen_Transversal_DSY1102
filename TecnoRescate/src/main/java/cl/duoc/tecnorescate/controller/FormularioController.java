
package cl.duoc.tecnorescate.controller;

import cl.duoc.tecnorescate.dao.OrdenRecuperacionImplementacion;
import cl.duoc.tecnorescate.dao.SolicitanteImplementacion;
import cl.duoc.tecnorescate.model.*;
import cl.duoc.tecnorescate.repository.OrdenRecuperacionRepository;
import cl.duoc.tecnorescate.repository.SolicitanteRepository;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<Solicitante> cmbSolicitante;
    @FXML private TextField txtCodigoSolicitante;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtGigabytes;
    @FXML private ComboBox<String> cmbPrioridad;
    @FXML private ComboBox<String> cmbMedio;
    @FXML private ComboBox<String> cmbEntrega;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private final OrdenRecuperacionRepository ordenRepository =
            new OrdenRecuperacionRepository(new OrdenRecuperacionImplementacion());

    private final SolicitanteRepository solicitanteRepository =
            new SolicitanteRepository(new SolicitanteImplementacion());

    private OrdenRecuperacion ordenEditar;

    @FXML
    public void initialize() {

        cmbTipo.getItems().addAll(
                "RecuperacionDisco",
                "RecuperacionMemoria"
        );

        cmbPrioridad.getItems().addAll("Normal", "Urgente");
        cmbMedio.getItems().addAll("USB", "SD");
        cmbEntrega.getItems().addAll("Digital", "Copia física");

        cmbTipo.setOnAction(event -> configurarCampos());

        cmbSolicitante.setItems(
                FXCollections.observableArrayList(solicitanteRepository.listar())
        );

        cmbSolicitante.setCellFactory(lista -> new ListCell<>() {
            @Override
            protected void updateItem(Solicitante solicitante, boolean vacio) {
                super.updateItem(solicitante, vacio);
                setText(vacio || solicitante == null
                        ? null
                        : solicitante.getCodigo() + " - " + solicitante.getNombre());
            }
        });

        cmbSolicitante.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Solicitante solicitante, boolean vacio) {
                super.updateItem(solicitante, vacio);
                setText(vacio || solicitante == null
                        ? null
                        : solicitante.getCodigo() + " - " + solicitante.getNombre());
            }
        });

        btnGuardar.setOnAction(event -> guardar());
        btnCancelar.setOnAction(event -> cerrar());

        configurarCampos();
    }

    public void setOrdenEditar(OrdenRecuperacion orden) {

        ordenEditar = orden;

        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);

        txtDescripcion.setText(orden.getDescripcion());
        txtCantidad.setText(String.valueOf(orden.getCantidadEquipos()));

        cmbSolicitante.getSelectionModel().select(
                solicitanteRepository.buscar(orden.getSolicitante().getCodigo())
        );

        if (orden instanceof RecuperacionDisco disco) {

            cmbTipo.setValue("RecuperacionDisco");
            txtGigabytes.setText(String.valueOf(disco.getGigabytes()));
            cmbPrioridad.setValue(disco.getPrioridad());

        } else if (orden instanceof RecuperacionMemoria memoria) {

            cmbTipo.setValue("RecuperacionMemoria");
            cmbMedio.setValue(memoria.getMedio());
            cmbEntrega.setValue(memoria.getEntrega());
        }

        configurarCampos();
    }

    private void configurarCampos() {

        boolean disco = "RecuperacionDisco".equals(cmbTipo.getValue());
        boolean memoria = "RecuperacionMemoria".equals(cmbTipo.getValue());

        txtGigabytes.setDisable(!disco);
        cmbPrioridad.setDisable(!disco);

        cmbMedio.setDisable(!memoria);
        cmbEntrega.setDisable(!memoria);
    }

    private void guardar() {

        try {
            String codigo = txtCodigo.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());

            Solicitante solicitante = cmbSolicitante.getValue();

            if (solicitante == null) {
                solicitante = new Solicitante(
                        txtCodigoSolicitante.getText().trim(),
                        txtNombre.getText().trim(),
                        txtCorreo.getText().trim()
                );

                Solicitante existente =
                        solicitanteRepository.buscar(solicitante.getCodigo());
                if (existente == null) {
                    solicitanteRepository.agregar(solicitante);
                } else {
                    solicitante = existente;
                }
            }
            int cantidadSolicitudes =
                    ordenRepository.contarPorSolicitante(solicitante.getCodigo());
            if (ordenEditar == null ||
                    !ordenEditar.getSolicitante().getCodigo()
                            .equals(solicitante.getCodigo())) {
                if (cantidadSolicitudes >= 5) {
                    throw new IllegalArgumentException(
                            "El solicitante ya tiene 5 solicitudes registradas");
                }
            }
            OrdenRecuperacion orden;

            if ("RecuperacionDisco".equals(cmbTipo.getValue())) {
                orden = new RecuperacionDisco(
                        codigo,
                        descripcion,
                        cantidad,
                        solicitante,
                        Integer.parseInt(txtGigabytes.getText().trim()),
                        cmbPrioridad.getValue()
                );
            } else if ("RecuperacionMemoria".equals(cmbTipo.getValue())) {
                orden = new RecuperacionMemoria(
                        codigo,
                        descripcion,
                        cantidad,
                        solicitante,
                        cmbMedio.getValue(),
                        cmbEntrega.getValue()
                );
            } else {
                throw new IllegalArgumentException("Seleccione un tipo de recuperación");
            }
            if (ordenEditar == null) {
                ordenRepository.agregar(orden);
            } else {
                orden.setEstado(ordenEditar.getEstado());
                ordenRepository.actualizar(orden);
            }
            cerrar();
        } catch (NumberFormatException e) {
            mostrarError("Ingrese valores numéricos válidos");
        } catch (RuntimeException e) {
            mostrarError(e.getMessage());
        }
    }
    private void cerrar() {
        Stage ventana = (Stage) btnCancelar.getScene().getWindow();
        ventana.close();
    }
    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
