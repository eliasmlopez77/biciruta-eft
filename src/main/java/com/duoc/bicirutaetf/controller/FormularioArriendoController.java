package com.duoc.bicirutaetf.controller;

import com.duoc.bicirutaetf.model.*;
import com.duoc.bicirutaetf.repository.BicicletaRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

// Controlador del modal formulario-arriendo.fxml (Crear y Editar arriendos)
public class FormularioArriendoController {

    @FXML private Label lblTituloFormulario;

    // 1. Datos del Cliente
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;

    // 2. Datos de Bicicleta y Arriendo
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtDias;
    @FXML private ComboBox<EstadoArriendo> cmbEstado;
    @FXML private ToggleGroup grupoTipo;
    @FXML private RadioButton rbConvencional;
    @FXML private RadioButton rbElectrica;

    // 3. Especificaciones Técnicas
    @FXML private ComboBox<TipoTerreno> cmbTerreno;
    @FXML private TextField txtCambios;
    @FXML private TextField txtAutonomia;
    @FXML private TextField txtPotencia;

    private BicicletaRepository repository;
    private Bicicleta bicicletaEditar;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoArriendo.values()));
        cmbEstado.setValue(EstadoArriendo.RESERVADA);

        cmbTerreno.setItems(FXCollections.observableArrayList(TipoTerreno.values()));
        if (TipoTerreno.values().length > 0) {
            cmbTerreno.setValue(TipoTerreno.values()[0]);
        }

        onCambiarTipo();
    }

    public void setRepository(BicicletaRepository repository) {
        this.repository = repository;
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    // Rellena los campos cuando se abre en modo Edición (bici != null)
    public void cargarDatosParaEdicion(Bicicleta bici) {
        this.bicicletaEditar = bici;
        if (bici == null) {
            lblTituloFormulario.setText("Registrar Nuevo Arriendo");
            return;
        }

        lblTituloFormulario.setText("Editar Arriendo (" + bici.getCodigo() + ")");

        // Datos cliente
        Cliente cli = bici.getCliente();
        txtRut.setText(cli.getRut());
        txtRut.setDisable(true);
        txtNombre.setText(cli.getNombre());
        txtTelefono.setText(cli.getTelefono());
        txtCorreo.setText(cli.getCorreo());

        // Datos comunes bicicleta
        txtCodigo.setText(bici.getCodigo());
        txtMarca.setText(bici.getMarca());
        txtDias.setText(String.valueOf(bici.getDiasArriendo()));
        cmbEstado.setValue(bici.getEstado());

        // Datos específicos según subclase
        if (bici instanceof BicicletaConvencional conv) {
            rbConvencional.setSelected(true);
            cmbTerreno.setValue(conv.getTipoTerreno());
            txtCambios.setText(String.valueOf(conv.getCantidadCambios()));
        } else if (bici instanceof BicicletaElectrica elec) {
            rbElectrica.setSelected(true);
            txtAutonomia.setText(String.valueOf(elec.getAutonomiaKm()));
            txtPotencia.setText(String.valueOf(elec.getPotenciaWatts()));
        }
        onCambiarTipo();
    }

    // Habilita o deshabilita los campos técnicos según el RadioButton seleccionado
    @FXML
    private void onCambiarTipo() {
        boolean esConvencional = rbConvencional.isSelected();

        cmbTerreno.setDisable(!esConvencional);
        txtCambios.setDisable(!esConvencional);

        txtAutonomia.setDisable(esConvencional);
        txtPotencia.setDisable(esConvencional);
    }

    // Busca un cliente existente en MySQL por RUT para autocompletar sus datos
    @FXML
    private void onBuscarCliente() {
        try {
            String rut = txtRut.getText() == null ? "" : txtRut.getText().trim();
            if (rut.isEmpty()) {
                alerta(Alert.AlertType.WARNING, "Aviso", "Ingrese un RUT para buscar.");
                return;
            }

            Cliente encontrado = repository.buscarClientePorRut(rut);
            if (encontrado != null) {
                txtNombre.setText(encontrado.getNombre());
                txtTelefono.setText(encontrado.getTelefono());
                txtCorreo.setText(encontrado.getCorreo());
                alerta(Alert.AlertType.INFORMATION, "Cliente Encontrado",
                        "Se cargaron los datos de " + encontrado.getNombre() + ".");
            } else {
                alerta(Alert.AlertType.INFORMATION, "Cliente Nuevo",
                        "No existe un cliente con ese RUT. Complete sus datos para registrarlo.");
            }
        } catch (SQLException e) {
            alerta(Alert.AlertType.ERROR, "Error MySQL", e.getMessage());
        }
    }

    // Valida los datos mediante las clases del modelo y guarda/actualiza vía Repository
    @FXML
    private void onGuardar() {
        try {
            // 1. Construir Cliente (sus setters ejecutan Validador)
            Cliente cliente = new Cliente(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    txtCorreo.getText()
            );

            // 2. Parsear valores numéricos comunes
            int dias = Integer.parseInt(txtDias.getText().trim());
            EstadoArriendo estado = cmbEstado.getValue();

            // 3. Instanciar la subclase correspondiente (Polimorfismo)
            Bicicleta bici;
            if (rbConvencional.isSelected()) {
                int cambios = Integer.parseInt(txtCambios.getText().trim());
                bici = new BicicletaConvencional(
                        txtCodigo.getText(),
                        cliente,
                        txtMarca.getText(),
                        dias,
                        estado,
                        cmbTerreno.getValue(),
                        cambios
                );
            } else {
                int autonomia = Integer.parseInt(txtAutonomia.getText().trim());
                int potencia = Integer.parseInt(txtPotencia.getText().trim());
                bici = new BicicletaElectrica(
                        txtCodigo.getText(),
                        cliente,
                        txtMarca.getText(),
                        dias,
                        estado,
                        autonomia,
                        potencia
                );
            }

            // 4. Delegar al Repository (Crear o Actualizar)
            if (bicicletaEditar == null) {
                repository.registrarArriendo(bici);
            } else {
                bici.setIdBicicleta(bicicletaEditar.getIdBicicleta());
                repository.actualizarArriendo(bici);
            }

            guardadoExitoso = true;
            cerrarVentana();

        } catch (NumberFormatException e) {
            alerta(Alert.AlertType.WARNING, "Dato Inválido",
                    "Días, cambios, autonomía y potencia deben ser números enteros.");
        } catch (IllegalArgumentException e) {
            alerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            alerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtRut.getScene().getWindow();
        stage.close();
    }

    private void alerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo, mensaje);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}