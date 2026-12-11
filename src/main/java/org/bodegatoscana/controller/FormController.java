package org.bodegatoscana.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.bodegatoscana.app.AppNavigator;
import org.bodegatoscana.model.*;
import org.bodegatoscana.repository.BodegaRepository;

import java.sql.SQLException;
import java.time.Year;
import java.util.List;

public class FormController {

    @FXML private Label lblTituloFormulario;
    @FXML private ComboBox<Proveedor> cmbProveedorExistente;
    @FXML private TextField txtRutProveedor;
    @FXML private TextField txtRazonSocial;
    @FXML private TextField txtTelefono;

    @FXML private TextField txtSscc;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtAnio;
    @FXML private TextField txtCajas;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private GridPane panelVino;
    @FXML private ComboBox<String> cmbCepa;
    @FXML private ComboBox<String> cmbTonalidad;

    @FXML private GridPane panelDestilado;
    @FXML private TextField txtGradoAlcoholico;
    @FXML private ComboBox<String> cmbSabor;

    private BodegaRepository repository;
    private Pallet palletOriginal;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Vino", "Destilado"));
        cmbEstado.setItems(FXCollections.observableArrayList("Recepcionado", "Almacenado", "Despachado"));
        cmbCepa.setItems(FXCollections.observableArrayList(Vino.CEPAS_VALIDAS));
        cmbTonalidad.setItems(FXCollections.observableArrayList(Vino.TONALIDADES_VALIDAS));
        cmbSabor.setItems(FXCollections.observableArrayList(Destilado.SABORES_VALIDOS));

        cmbTipo.valueProperty().addListener((obs, viejo, nuevo) -> alternarPanelTipo(nuevo));

        cmbProveedorExistente.valueProperty().addListener((obs, viejo, prov) -> {
            if (prov != null) {
                txtRutProveedor.setText(prov.getRut());
                txtRazonSocial.setText(prov.getRazonSocial());
                txtTelefono.setText(prov.getTelefono());
            }
        });
    }

    public void configurarModoCreacion(BodegaRepository repository) {
        this.repository = repository;
        this.palletOriginal = null;
        lblTituloFormulario.setText("Registrar Nuevo Pallet");
        cargarProveedores();

        cmbTipo.setValue("Vino");
        cmbEstado.setValue("Recepcionado");
        cmbCepa.setValue(Vino.CEPAS_VALIDAS.getFirst());
        cmbTonalidad.setValue(Vino.TONALIDADES_VALIDAS.getFirst());
        cmbSabor.setValue(Destilado.SABORES_VALIDOS.getFirst());
        txtSscc.setDisable(false);
    }

    public void configurarModoEdicion(BodegaRepository repository, Pallet pallet) {
        this.repository = repository;
        this.palletOriginal = pallet;
        lblTituloFormulario.setText("Editar Pallet — SSCC " + pallet.getSscc());
        cargarProveedores();

        Proveedor pr = pallet.getProveedor();
        txtRutProveedor.setText(pr.getRut());
        txtRazonSocial.setText(pr.getRazonSocial());
        txtTelefono.setText(pr.getTelefono());

        txtSscc.setText(pallet.getSscc());
        txtSscc.setDisable(true); // Identificador único e inmutable (C5)
        cmbTipo.setValue(pallet.getTipo());
        txtMarca.setText(pallet.getMarca());
        txtAnio.setText(String.valueOf(pallet.getAnioProduccion()));
        txtCajas.setText(String.valueOf(pallet.getCantidadCajas()));
        cmbEstado.setValue(pallet.getEstado());

        if (pallet instanceof Vino vino) {
            cmbCepa.setValue(vino.getCepa());
            cmbTonalidad.setValue(vino.getTonalidad());
        } else if (pallet instanceof Destilado destilado) {
            txtGradoAlcoholico.setText(String.valueOf(destilado.getGradoAlcoholico()));
            cmbSabor.setValue(destilado.getSabor());
        }
    }

    private void cargarProveedores() {
        try {
            List<Proveedor> proveedores = repository.obtenerProveedores();
            cmbProveedorExistente.setItems(FXCollections.observableArrayList(proveedores));
        } catch (SQLException e) {
            // Si aún no hay proveedores guardados, el combo queda vacío sin bloquear el formulario
        }
    }

    private void alternarPanelTipo(String tipo) {
        boolean esVino = "Vino".equals(tipo);
        panelVino.setVisible(esVino);
        panelVino.setManaged(esVino);
        panelDestilado.setVisible(!esVino);
        panelDestilado.setManaged(!esVino);
    }

    @FXML
    private void onGuardar() {
        try {
            Proveedor proveedor = validarYConstruirProveedor();
            Pallet palletConstruido = validarYConstruirPallet(proveedor);

            if (palletOriginal == null) {
                repository.registrarPallet(palletConstruido);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Registro Exitoso",
                        "Pallet registrado correctamente.\nValorización calculada: $" + palletConstruido.calcularValorizacion());
            } else {
                repository.actualizarPallet(palletOriginal, palletConstruido);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Actualización Exitosa",
                        "Pallet actualizado correctamente.\nNueva valorización: $" + palletConstruido.calcularValorizacion());
            }

            volverALista();
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Datos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudo guardar en MySQL: " + e.getMessage());
        }
    }

    private Proveedor validarYConstruirProveedor() {
        String rut = txtRutProveedor.getText() == null ? "" : txtRutProveedor.getText().trim().toUpperCase();
        String razonSocial = txtRazonSocial.getText() == null ? "" : txtRazonSocial.getText().trim();
        String telefono = txtTelefono.getText() == null ? "" : txtTelefono.getText().trim();

        if (!rut.matches("\\d{7,8}-[0-9K]")) {
            throw new IllegalArgumentException("El RUT del proveedor debe tener formato válido sin puntos y con guión (Ej: 76123456-K).");
        }
        if (razonSocial.isBlank()) {
            throw new IllegalArgumentException("La razón social del proveedor es obligatoria.");
        }
        if (!telefono.matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono del proveedor debe contener exactamente 9 dígitos numéricos.");
        }

        return new Proveedor(rut, razonSocial, telefono);
    }

    private Pallet validarYConstruirPallet(Proveedor proveedor) {
        String sscc = txtSscc.getText() == null ? "" : txtSscc.getText().trim();
        if (!sscc.matches("\\d{18}")) {
            throw new IllegalArgumentException("El código SSCC debe contener exactamente 18 dígitos numéricos.");
        }

        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de bebestible (Vino o Destilado).");
        }

        String marca = txtMarca.getText() == null ? "" : txtMarca.getText().trim();
        if (marca.isBlank()) {
            throw new IllegalArgumentException("La marca comercial es obligatoria.");
        }

        int anio;
        try {
            anio = Integer.parseInt(txtAnio.getText().trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("El año de producción debe ser un número entero válido.");
        }
        int anioActual = Year.now().getValue();
        if (anio < 1950 || anio > anioActual) {
            throw new IllegalArgumentException("El año de producción debe estar entre 1950 y " + anioActual + ".");
        }

        int cajas;
        try {
            cajas = Integer.parseInt(txtCajas.getText().trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("La cantidad de cajas debe ser un número entero válido.");
        }
        if (cajas < 1 || cajas > 120) {
            throw new IllegalArgumentException("La cantidad de cajas debe estar entre 1 y 120.");
        }

        String estado = cmbEstado.getValue();
        if (estado == null) {
            throw new IllegalArgumentException("Debe seleccionar un estado logístico.");
        }

        if ("Vino".equals(tipo)) {
            String cepa = cmbCepa.getValue();
            String tonalidad = cmbTonalidad.getValue();
            if (cepa == null || tonalidad == null) {
                throw new IllegalArgumentException("Debe seleccionar cepa y tonalidad para el Vino.");
            }
            return new Vino(sscc, marca, anio, cajas, estado, proveedor, cepa, tonalidad);
        } else {
            double grado;
            try {
                grado = Double.parseDouble(txtGradoAlcoholico.getText().trim().replace(",", "."));
            } catch (Exception e) {
                throw new IllegalArgumentException("El grado alcohólico debe ser un número decimal válido (Ej: 40.0).");
            }
            if (grado < 15.0 || grado > 60.0) {
                throw new IllegalArgumentException("El grado alcohólico debe estar entre 15,0° y 60,0°.");
            }
            String sabor = cmbSabor.getValue();
            if (sabor == null) {
                throw new IllegalArgumentException("Debe seleccionar el sabor del Destilado.");
            }
            return new Destilado(sscc, marca, anio, cajas, estado, proveedor, grado, sabor);
        }
    }

    @FXML
    private void onCancelar() {
        volverALista();
    }

    private void volverALista() {
        AppNavigator.showView("lista-view.fxml", "Bodega Toscana - Gestión de Pallets");
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}