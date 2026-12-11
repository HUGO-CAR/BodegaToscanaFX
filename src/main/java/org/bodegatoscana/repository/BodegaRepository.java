package org.bodegatoscana.repository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.bodegatoscana.dao.PalletDAO;
import org.bodegatoscana.dao.PalletDAOImpl;
import org.bodegatoscana.model.Pallet;
import org.bodegatoscana.model.Proveedor;

import java.sql.SQLException;
import java.util.List;

public class BodegaRepository {
    private static final int MAX_PALLETS_POR_PROVEEDOR = 5; // Regla R2
    private static final int MAX_PALLETS_VINO = 20;         // Regla R3
    private static final int MAX_PALLETS_DESTILADO = 15;    // Regla R3

    private final PalletDAO palletDAO;
    private final ObservableList<Pallet> palletsObservable;

    public BodegaRepository() {
        this.palletDAO = new PalletDAOImpl();
        this.palletsObservable = FXCollections.observableArrayList();
    }

    public ObservableList<Pallet> obtenerPallets() throws SQLException {
        palletsObservable.setAll(palletDAO.listarTodos());
        return palletsObservable;
    }

    public void registrarPallet(Pallet nuevo) throws SQLException {
        if (palletDAO.existeSscc(nuevo.getSscc())) {
            throw new IllegalArgumentException("Ya existe un pallet registrado con el SSCC " + nuevo.getSscc() + ".");
        }

        if (!"Despachado".equals(nuevo.getEstado())) {
            validarReglasCapacidad(nuevo.getProveedor().getRut(), nuevo.getTipo(), 0, 0);
        }

        palletDAO.guardar(nuevo);
        palletsObservable.setAll(palletDAO.listarTodos());
    }

    public void actualizarPallet(Pallet original, Pallet editado) throws SQLException {
        boolean estabaActivo = !"Despachado".equals(original.getEstado());
        boolean quedaActivo = !"Despachado".equals(editado.getEstado());

        if (quedaActivo) {
            int descuentoProveedor = (estabaActivo && original.getProveedor().getRut().equals(editado.getProveedor().getRut())) ? 1 : 0;
            int descuentoTipo = (estabaActivo && original.getTipo().equals(editado.getTipo())) ? 1 : 0;
            validarReglasCapacidad(editado.getProveedor().getRut(), editado.getTipo(), descuentoProveedor, descuentoTipo);
        }

        palletDAO.actualizar(editado);
        palletsObservable.setAll(palletDAO.listarTodos());
    }

    public void eliminarPallet(Pallet pallet) throws SQLException {
        palletDAO.eliminar(pallet.getSscc());
        palletsObservable.remove(pallet);
    }

    public List<Proveedor> obtenerProveedores() throws SQLException {
        return palletDAO.listarProveedores();
    }

    private void validarReglasCapacidad(String rutProveedor, String tipo, int descuentoProv, int descuentoTipo) throws SQLException {
        int activosProveedor = palletDAO.contarActivosPorProveedor(rutProveedor) - descuentoProv;
        if (activosProveedor >= MAX_PALLETS_POR_PROVEEDOR) {
            throw new IllegalArgumentException("Regla R2: El proveedor ya alcanzó el máximo de " + MAX_PALLETS_POR_PROVEEDOR + " pallets activos en bodega.");
        }

        int activosTipo = palletDAO.contarActivosPorTipo(tipo) - descuentoTipo;
        int limiteTipo = "Vino".equals(tipo) ? MAX_PALLETS_VINO : MAX_PALLETS_DESTILADO;
        if (activosTipo >= limiteTipo) {
            throw new IllegalArgumentException("Regla R3: Bodega llena para " + tipo + " (máximo " + limiteTipo + " pallets activos).");
        }
    }
}
