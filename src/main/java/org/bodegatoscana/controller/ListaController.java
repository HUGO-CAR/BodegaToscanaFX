package org.bodegatoscana.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.bodegatoscana.app.AppNavigator;
import org.bodegatoscana.model.Pallet;
import org.bodegatoscana.repository.BodegaRepository;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class ListaController {

    @FXML private TextField txtBuscar;
    @FXML private Label lblResumen;
    @FXML private TableView<Pallet> tablaPallets;
    @FXML private TableColumn<Pallet, String> colSscc;
    @FXML private TableColumn<Pallet, String> colTipo;
    @FXML private TableColumn<Pallet, String> colMarca;
    @FXML private TableColumn<Pallet, Integer> colAnio;
    @FXML private TableColumn<Pallet, Integer> colCajas;
    @FXML private TableColumn<Pallet, String> colProveedor;
    @FXML private TableColumn<Pallet, String> colEstado;
    @FXML private TableColumn<Pallet, String> colValorizacion;
    @FXML private Label lblCondicionAlmacenaje;

    private final BodegaRepository repository = new BodegaRepository();
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarSeleccionTabla();
        cargarDatos();
    }

    private void configurarColumnas() {
        colSscc.setCellValueFactory(new PropertyValueFactory<>("sscc"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colAnio.setCellValueFactory(new PropertyValueFactory<>("anioProduccion"));
        colCajas.setCellValueFactory(new PropertyValueFactory<>("cantidadCajas"));
        colProveedor.setCellValueFactory(new PropertyValueFactory<>("nombreProveedor"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colValorizacion.setCellValueFactory(cellData ->
                new SimpleStringProperty(formatoMoneda.format(cellData.getValue().calcularValorizacion()))
        );
    }

    private void configurarSeleccionTabla() {
        tablaPallets.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                lblCondicionAlmacenaje.setText("[" + seleccionado.getTipo() + "] " + seleccionado.obtenerCondicionAlmacenaje());
            } else {
                lblCondicionAlmacenaje.setText("Seleccione un pallet en la tabla para ver su requerimiento térmico y de resguardo.");
            }
        });
    }

    private void cargarDatos() {
        try {
            ObservableList<Pallet> datos = repository.obtenerPallets();
            FilteredList<Pallet> filtrados = new FilteredList<>(datos, p -> true);

            txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> {
                String filtro = (nuevo == null) ? "" : nuevo.trim().toLowerCase();
                filtrados.setPredicate(pallet -> {
                    if (filtro.isEmpty()) return true;
                    return pallet.getSscc().toLowerCase().contains(filtro)
                            || pallet.getMarca().toLowerCase().contains(filtro)
                            || pallet.getTipo().toLowerCase().contains(filtro)
                            || pallet.getNombreProveedor().toLowerCase().contains(filtro)
                            || pallet.getEstado().toLowerCase().contains(filtro);
                });
                actualizarResumen(filtrados);
            });

            SortedList<Pallet> ordenados = new SortedList<>(filtrados);
            ordenados.comparatorProperty().bind(tablaPallets.comparatorProperty());
            tablaPallets.setItems(ordenados);
            actualizarResumen(filtrados);
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar los pallets desde MySQL.\nVerifique que XAMPP/MySQL esté encendido.\nDetalle: " + e.getMessage());
        }
    }

    private void actualizarResumen(FilteredList<Pallet> lista) {
        long activos = lista.stream().filter(p -> !"Despachado".equals(p.getEstado())).count();
        lblResumen.setText("Mostrando: " + lista.size() + " | Activos en bodega: " + activos);
    }

    @FXML
    private void onNuevoPallet() {
        AppNavigator.showViewWithController("form-view.fxml", "Bodega Toscana — Registrar Pallet",
                (FormController controller) -> controller.configurarModoCreacion(repository));
    }

    @FXML
    private void onEditarPallet() {
        Pallet seleccionado = tablaPallets.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un pallet de la tabla para editar.");
            return;
        }
        AppNavigator.showViewWithController("form-view.fxml", "Bodega Toscana — Editar Pallet",
                (FormController controller) -> controller.configurarModoEdicion(repository, seleccionado));
    }

    @FXML
    private void onEliminarPallet() {
        Pallet seleccionado = tablaPallets.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un pallet de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar el pallet SSCC " + seleccionado.getSscc() + "?");
        confirmacion.setContentText("Marca: " + seleccionado.getMarca() + " (" + seleccionado.getTipo() + "). Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarPallet(seleccionado);
                lblCondicionAlmacenaje.setText("Pallet eliminado correctamente.");
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", "No se pudo eliminar el registro: " + e.getMessage());
            }
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}