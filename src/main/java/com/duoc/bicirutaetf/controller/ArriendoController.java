package com.duoc.bicirutaetf.controller;

import com.duoc.bicirutaetf.HelloApplication;
import com.duoc.bicirutaetf.dao.BicicletaDAO;
import com.duoc.bicirutaetf.dao.ClienteDAO;
import com.duoc.bicirutaetf.model.*;
import com.duoc.bicirutaetf.repository.BicicletaRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

// Controlador de la vista principal (arriendo-view.fxml)
public class ArriendoController {

    @FXML
    private TextField txtFiltro;

    @FXML
    private TableView<Bicicleta> tablaArriendos;
    @FXML
    private TableColumn<Bicicleta, String> colCodigo;
    @FXML
    private TableColumn<Bicicleta, String> colTipo;
    @FXML
    private TableColumn<Bicicleta, String> colMarca;
    @FXML
    private TableColumn<Bicicleta, String> colCliente;
    @FXML
    private TableColumn<Bicicleta, String> colRut;
    @FXML
    private TableColumn<Bicicleta, Integer> colDias;
    @FXML
    private TableColumn<Bicicleta, EstadoArriendo> colEstado;
    @FXML
    private TableColumn<Bicicleta, String> colDetalle;
    @FXML
    private TableColumn<Bicicleta, Integer> colTotal;

    @FXML
    private Label lblTotalRegistros;
    @FXML
    private Label lblEnUso;
    @FXML
    private Label lblTotalRecaudado;

    // Instancia única del Repository conectado a los DAO de MySQL
    private final BicicletaRepository repository =
            new BicicletaRepository(new BicicletaDAO(), new ClienteDAO());

    private final ObservableList<Bicicleta> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Bicicleta> listaFiltrada;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarFiltro();
        cargarDatos();
    }

    // Vincula las columnas de la tabla con los atributos y métodos de Bicicleta
    private void configurarTabla() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoDescripcion()));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getRut()));
        colDias.setCellValueFactory(new PropertyValueFactory<>("diasArriendo"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        // Muestra el detalle específico según la subclase (Convencional o Eléctrica)
        colDetalle.setCellValueFactory(c -> {
            Bicicleta b = c.getValue();
            if (b instanceof BicicletaConvencional conv) {
                return new SimpleStringProperty(conv.getTipoTerreno() + " (" + conv.getCantidadCambios() + " cambios)");
            } else if (b instanceof BicicletaElectrica elec) {
                return new SimpleStringProperty(elec.getAutonomiaKm() + " km / " + elec.getPotenciaWatts() + " W");
            }
            return new SimpleStringProperty("-");
        });

        // Llama polimórficamente a calcularCostoArriendo() de la interfaz Tarifable
        colTotal.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().calcularCostoArriendo()));

        // Aplica colores por estado usando las clases de estilos.css
        tablaArriendos.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Bicicleta bici, boolean empty) {
                super.updateItem(bici, empty);
                getStyleClass().removeAll("fila-reservada", "fila-en-curso", "fila-devuelta");
                if (!empty && bici != null && bici.getEstado() != null) {
                    switch (bici.getEstado()) {
                        case RESERVADA -> getStyleClass().add("fila-reservada");
                        case EN_USO -> getStyleClass().add("fila-en-curso");
                        case DEVUELTA -> getStyleClass().add("fila-devuelta");
                    }
                }
            }
        });
    }

    // Conecta la lista filtrada a la tabla
    private void configurarFiltro() {
        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        tablaArriendos.setItems(listaFiltrada);
    }

    // Filtra en tiempo real al escribir en txtFiltro (onKeyReleased="#onFiltrarTabla")
    @FXML
    private void onFiltrarTabla() {
        if (listaFiltrada == null) return;

        String texto = txtFiltro.getText() == null ? "" : txtFiltro.getText().trim().toLowerCase();

        listaFiltrada.setPredicate(bici -> texto.isEmpty()
                || bici.getCodigo().toLowerCase().contains(texto)
                || bici.getCliente().getRut().toLowerCase().contains(texto)
                || bici.getCliente().getNombre().toLowerCase().contains(texto));

        actualizarTotales();
    }

    // Carga los registros desde MySQL mediante el Repository
    private void cargarDatos() {
        try {
            listaMaestra.setAll(repository.listarTodos());
            onFiltrarTabla();
        } catch (SQLException e) {
            alerta(Alert.AlertType.ERROR, "Error MySQL", "No se pudieron cargar los datos:\n" + e.getMessage());
        }
    }

    // Actualiza las etiquetas inferiores con los totales calculados en el Repository
    private void actualizarTotales() {
        int enUso = repository.contarPorEstado(listaFiltrada, EstadoArriendo.EN_USO);
        int recaudado = repository.calcularTotalRecaudado(listaFiltrada);

        lblTotalRegistros.setText("Total Arriendos: " + listaFiltrada.size());
        lblEnUso.setText("En Uso: " + enUso);
        lblTotalRecaudado.setText("Total Recaudado: $" + recaudado);
    }

    @FXML
    private void onNuevoArriendo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarArriendo() {
        Bicicleta elegida = tablaArriendos.getSelectionModel().getSelectedItem();
        if (elegida == null) {
            alerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un arriendo de la tabla para editar.");
            return;
        }
        abrirFormulario(elegida);
    }

    @FXML
    private void onEliminarArriendo() {
        Bicicleta elegida = tablaArriendos.getSelectionModel().getSelectedItem();
        if (elegida == null) {
            alerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un arriendo de la tabla para eliminar.");
            return;
        }

        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el arriendo " + elegida.getCodigo() + " de " + elegida.getCliente().getNombre() + "?");
        confirmar.setTitle("Confirmar Eliminación");
        confirmar.setHeaderText(null);

        if (confirmar.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                repository.eliminarArriendo(elegida.getIdBicicleta());
                cargarDatos();
                alerta(Alert.AlertType.INFORMATION, "Eliminado", "Arriendo eliminado correctamente.");
            } catch (SQLException e) {
                alerta(Alert.AlertType.ERROR, "Error al Eliminar", e.getMessage());
            }
        }
    }

    // Abre el formulario modal para crear (bici == null) o editar (bici != null)
    private void abrirFormulario(Bicicleta bici) {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("formulario-arriendo.fxml"));
            Scene scene = new Scene(loader.load());

            FormularioArriendoController form = loader.getController();
            form.setRepository(repository);
            form.cargarDatosParaEdicion(bici);

            Stage modal = new Stage();
            modal.setTitle(bici == null ? "Nuevo Arriendo" : "Editar Arriendo");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaArriendos.getScene().getWindow());
            modal.setResizable(false);
            modal.setScene(scene);
            modal.showAndWait();

            if (form.isGuardadoExitoso()) {
                cargarDatos();
            }
        } catch (IOException e) {
            alerta(Alert.AlertType.ERROR, "Error de Vista", "No se pudo abrir el formulario:\n" + e.getMessage());
        }
    }

    private void alerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo, mensaje);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}