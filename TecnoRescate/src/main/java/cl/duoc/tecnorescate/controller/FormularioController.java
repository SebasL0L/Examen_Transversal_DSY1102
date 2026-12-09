
package cl.duoc.tecnorescate.controller;

import cl.duoc.tecnorescate.dao.OrdenRecuperacionSQLDAO;
import cl.duoc.tecnorescate.dao.SolicitanteSQLDAO;
import cl.duoc.tecnorescate.model.*;
import cl.duoc.tecnorescate.repository.OrdenRecuperacionRepository;
import cl.duoc.tecnorescate.repository.SolicitanteRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormularioController {
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<Solicitante> cmbSolicitante;
    @FXML private ComboBox<String> cmbModoSolicitante;
    @FXML private VBox datosNuevoSolicitante;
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
            new OrdenRecuperacionRepository(new OrdenRecuperacionSQLDAO());

    private final SolicitanteRepository solicitanteRepository =
            new SolicitanteRepository(new SolicitanteSQLDAO());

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
        cmbModoSolicitante.getItems().addAll(
                "Seleccionar existente",
                "Crear nuevo solicitante"
        );
        cmbModoSolicitante.setValue("Seleccionar existente");
        cmbTipo.setOnAction(event -> configurarCampos());
        cmbModoSolicitante.setOnAction(event -> configurarSolicitante());
        cargarSolicitantes();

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
        configurarSolicitante();
    }
    private void cargarSolicitantes() {
        cmbSolicitante.setItems(
                FXCollections.observableArrayList(solicitanteRepository.listar())
        );
    }

    public void setOrdenEditar(OrdenRecuperacion orden) {
        ordenEditar = orden;
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);
        txtDescripcion.setText(orden.getDescripcion());
        txtCantidad.setText(String.valueOf(orden.getCantidadEquipos()));
        cmbModoSolicitante.setValue("Seleccionar existente");
        cmbModoSolicitante.setDisable(true);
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
        configurarSolicitante();
    }

    private void configurarCampos() {
        boolean disco = "RecuperacionDisco".equals(cmbTipo.getValue());
        boolean memoria = "RecuperacionMemoria".equals(cmbTipo.getValue());
        txtGigabytes.setDisable(!disco);
        cmbPrioridad.setDisable(!disco);
        cmbMedio.setDisable(!memoria);
        cmbEntrega.setDisable(!memoria);
    }

    private void configurarSolicitante() {
        boolean crearNuevo =
                "Crear nuevo solicitante".equals(cmbModoSolicitante.getValue());
        datosNuevoSolicitante.setVisible(crearNuevo);
        datosNuevoSolicitante.setManaged(crearNuevo);
        cmbSolicitante.setDisable(crearNuevo);
        if (crearNuevo) {
            cmbSolicitante.getSelectionModel().clearSelection();
        } else {
            txtCodigoSolicitante.clear();
            txtNombre.clear();
            txtCorreo.clear();
        }
    }

    private void guardar() {
        try {
            String codigo = txtCodigo.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            if (codigo.isEmpty() || descripcion.isEmpty()) {
                throw new IllegalArgumentException(
                        "Complete el código y la descripción de la solicitud"
                );
            }
            if (cmbTipo.getValue() == null) {
                throw new IllegalArgumentException(
                        "Seleccione un tipo de recuperación"
                );
            }
            if (txtCantidad.getText().trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Ingrese la cantidad de equipos"
                );
            }
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            Solicitante solicitante;

            if ("Crear nuevo solicitante".equals(cmbModoSolicitante.getValue())) {
                String codigoSolicitante = txtCodigoSolicitante.getText().trim();
                String nombre = txtNombre.getText().trim();
                String correo = txtCorreo.getText().trim();
                if (codigoSolicitante.isEmpty()
                        || nombre.isEmpty()
                        || correo.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Complete todos los datos del nuevo solicitante"
                    );
                }
                solicitante = solicitanteRepository.buscar(codigoSolicitante);
                if (solicitante == null) {
                    solicitante = new Solicitante(
                            codigoSolicitante,
                            nombre,
                            correo
                    );
                }

            } else {
                solicitante = cmbSolicitante.getValue();
                if (solicitante == null) {
                    throw new IllegalArgumentException(
                            "Seleccione un solicitante"
                    );
                }
            }

            int cantidadSolicitudes =
                    ordenRepository.contarPorSolicitante(solicitante.getCodigo());
            if (ordenEditar == null ||
                    !ordenEditar.getSolicitante().getCodigo()
                            .equals(solicitante.getCodigo())) {
                if (cantidadSolicitudes >= 5) {
                    throw new IllegalArgumentException(
                            "El solicitante ya tiene 5 solicitudes registradas"
                    );
                }
            }
            OrdenRecuperacion orden;

            if ("RecuperacionDisco".equals(cmbTipo.getValue())) {
                if (txtGigabytes.getText().trim().isEmpty()
                        || cmbPrioridad.getValue() == null) {
                    throw new IllegalArgumentException(
                            "Complete los gigabytes y la prioridad"
                    );
                }

                orden = new RecuperacionDisco(
                        codigo,
                        descripcion,
                        cantidad,
                        solicitante,
                        Integer.parseInt(txtGigabytes.getText().trim()),
                        cmbPrioridad.getValue()
                );

            } else {
                if (cmbMedio.getValue() == null
                        || cmbEntrega.getValue() == null) {
                    throw new IllegalArgumentException(
                            "Seleccione el medio y el tipo de entrega"
                    );
                }

                orden = new RecuperacionMemoria(
                        codigo,
                        descripcion,
                        cantidad,
                        solicitante,
                        cmbMedio.getValue(),
                        cmbEntrega.getValue()
                );
            }

            if ("Crear nuevo solicitante".equals(cmbModoSolicitante.getValue())
                    && solicitanteRepository.buscar(solicitante.getCodigo()) == null) {
                solicitanteRepository.agregar(solicitante);
            }

            if (ordenEditar == null) {
                ordenRepository.agregar(orden);
            } else {
                orden.setEstado(ordenEditar.getEstado());
                ordenRepository.actualizar(orden);
            }

            mostrarInformacion(
                    ordenEditar == null
                            ? "Solicitud registrada correctamente"
                            : "Solicitud actualizada correctamente"
            );
            cerrar();

        } catch (NumberFormatException e) {
            mostrarError("Ingrese valores numéricos válidos");
        } catch (RuntimeException e) {
            mostrarError(e.getMessage() == null
                    ? "No fue posible guardar la solicitud"
                    : e.getMessage());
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

    private void mostrarInformacion(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Operación exitosa");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
