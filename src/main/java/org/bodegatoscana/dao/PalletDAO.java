package org.bodegatoscana.dao;

import org.bodegatoscana.model.Pallet;
import org.bodegatoscana.model.Proveedor;

import java.sql.SQLException;
import java.util.List;

public interface PalletDAO {
    List<Pallet> listarTodos() throws SQLException;
    void guardar(Pallet pallet) throws SQLException;
    void actualizar(Pallet pallet) throws SQLException;
    void eliminar(String sscc) throws SQLException;
    boolean existeSscc(String sscc) throws SQLException;
    int contarActivosPorProveedor(String rutProveedor) throws SQLException;
    int contarActivosPorTipo(String tipo) throws SQLException;
    List<Proveedor> listarProveedores() throws SQLException;
}