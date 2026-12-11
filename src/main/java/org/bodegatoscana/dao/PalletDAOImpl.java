package org.bodegatoscana.dao;

import org.bodegatoscana.model.Destilado;
import org.bodegatoscana.model.Pallet;
import org.bodegatoscana.model.Proveedor;
import org.bodegatoscana.model.Vino;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PalletDAOImpl implements PalletDAO {

    @Override
    public List<Pallet> listarTodos() throws SQLException {
        List<Pallet> lista = new ArrayList<>();
        String sql = "SELECT p.sscc, p.tipo, p.marca, p.anio_produccion, p.cantidad_cajas, p.estado, " +
                "p.cepa, p.tonalidad, p.grado_alcoholico, p.sabor, " +
                "pr.rut, pr.razon_social, pr.telefono " +
                "FROM pallets p " +
                "INNER JOIN proveedores pr ON p.rut_proveedor = pr.rut " +
                "ORDER BY p.sscc ASC";

        Connection conn = null;
        try {
            conn = Conexion.getConexion();
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    Proveedor proveedor = new Proveedor(
                            rs.getString("rut"),
                            rs.getString("razon_social"),
                            rs.getString("telefono")
                    );

                    String tipo = rs.getString("tipo");
                    Pallet pallet;
                    if ("Vino".equals(tipo)) {
                        pallet = new Vino(
                                rs.getString("sscc"),
                                rs.getString("marca"),
                                rs.getInt("anio_produccion"),
                                rs.getInt("cantidad_cajas"),
                                rs.getString("estado"),
                                proveedor,
                                rs.getString("cepa"),
                                rs.getString("tonalidad")
                        );
                    } else {
                        pallet = new Destilado(
                                rs.getString("sscc"),
                                rs.getString("marca"),
                                rs.getInt("anio_produccion"),
                                rs.getInt("cantidad_cajas"),
                                rs.getString("estado"),
                                proveedor,
                                rs.getDouble("grado_alcoholico"),
                                rs.getString("sabor")
                        );
                    }
                    lista.add(pallet);
                }
            }
        } finally {
            Conexion.cerrarConexion(conn);
        }
        return lista;
    }

    @Override
    public void guardar(Pallet pallet) throws SQLException {
        String sqlProveedor = "INSERT INTO proveedores (rut, razon_social, telefono) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE razon_social = VALUES(razon_social), telefono = VALUES(telefono)";
        String sqlPallet = "INSERT INTO pallets (sscc, rut_proveedor, tipo, marca, anio_produccion, cantidad_cajas, estado, " +
                "cepa, tonalidad, grado_alcoholico, sabor) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = Conexion.getConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement stmtProv = conn.prepareStatement(sqlProveedor)) {
                Proveedor pr = pallet.getProveedor();
                stmtProv.setString(1, pr.getRut());
                stmtProv.setString(2, pr.getRazonSocial());
                stmtProv.setString(3, pr.getTelefono());
                stmtProv.executeUpdate();
            }

            try (PreparedStatement stmtPal = conn.prepareStatement(sqlPallet)) {
                stmtPal.setString(1, pallet.getSscc());
                stmtPal.setString(2, pallet.getProveedor().getRut());
                stmtPal.setString(3, pallet.getTipo());
                stmtPal.setString(4, pallet.getMarca());
                stmtPal.setInt(5, pallet.getAnioProduccion());
                stmtPal.setInt(6, pallet.getCantidadCajas());
                stmtPal.setString(7, pallet.getEstado());

                if (pallet instanceof Vino vino) {
                    stmtPal.setString(8, vino.getCepa());
                    stmtPal.setString(9, vino.getTonalidad());
                    stmtPal.setNull(10, Types.DECIMAL);
                    stmtPal.setNull(11, Types.VARCHAR);
                } else if (pallet instanceof Destilado destilado) {
                    stmtPal.setNull(8, Types.VARCHAR);
                    stmtPal.setNull(9, Types.VARCHAR);
                    stmtPal.setDouble(10, destilado.getGradoAlcoholico());
                    stmtPal.setString(11, destilado.getSabor());
                }
                stmtPal.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            Conexion.cerrarConexion(conn);
        }
    }

    @Override
    public void actualizar(Pallet pallet) throws SQLException {
        String sqlProveedor = "INSERT INTO proveedores (rut, razon_social, telefono) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE razon_social = VALUES(razon_social), telefono = VALUES(telefono)";
        String sqlPallet = "UPDATE pallets SET rut_proveedor = ?, tipo = ?, marca = ?, anio_produccion = ?, " +
                "cantidad_cajas = ?, estado = ?, cepa = ?, tonalidad = ?, grado_alcoholico = ?, sabor = ? " +
                "WHERE sscc = ?";

        Connection conn = null;
        try {
            conn = Conexion.getConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement stmtProv = conn.prepareStatement(sqlProveedor)) {
                Proveedor pr = pallet.getProveedor();
                stmtProv.setString(1, pr.getRut());
                stmtProv.setString(2, pr.getRazonSocial());
                stmtProv.setString(3, pr.getTelefono());
                stmtProv.executeUpdate();
            }

            try (PreparedStatement stmtPal = conn.prepareStatement(sqlPallet)) {
                stmtPal.setString(1, pallet.getProveedor().getRut());
                stmtPal.setString(2, pallet.getTipo());
                stmtPal.setString(3, pallet.getMarca());
                stmtPal.setInt(4, pallet.getAnioProduccion());
                stmtPal.setInt(5, pallet.getCantidadCajas());
                stmtPal.setString(6, pallet.getEstado());

                if (pallet instanceof Vino vino) {
                    stmtPal.setString(7, vino.getCepa());
                    stmtPal.setString(8, vino.getTonalidad());
                    stmtPal.setNull(9, Types.DECIMAL);
                    stmtPal.setNull(10, Types.VARCHAR);
                } else if (pallet instanceof Destilado destilado) {
                    stmtPal.setNull(7, Types.VARCHAR);
                    stmtPal.setNull(8, Types.VARCHAR);
                    stmtPal.setDouble(9, destilado.getGradoAlcoholico());
                    stmtPal.setString(10, destilado.getSabor());
                }
                stmtPal.setString(11, pallet.getSscc());
                stmtPal.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            Conexion.cerrarConexion(conn);
        }
    }

    @Override
    public void eliminar(String sscc) throws SQLException {
        String sql = "DELETE FROM pallets WHERE sscc = ?";
        Connection conn = null;
        try {
            conn = Conexion.getConexion();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, sscc);
                stmt.executeUpdate();
            }
        } finally {
            Conexion.cerrarConexion(conn);
        }
    }

    @Override
    public boolean existeSscc(String sscc) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pallets WHERE sscc = ?";
        Connection conn = null;
        try {
            conn = Conexion.getConexion();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, sscc);
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            }
        } finally {
            Conexion.cerrarConexion(conn);
        }
    }

    @Override
    public int contarActivosPorProveedor(String rutProveedor) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pallets WHERE rut_proveedor = ? AND estado <> 'Despachado'";
        Connection conn = null;
        try {
            conn = Conexion.getConexion();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, rutProveedor);
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        } finally {
            Conexion.cerrarConexion(conn);
        }
    }

    @Override
    public int contarActivosPorTipo(String tipo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pallets WHERE tipo = ? AND estado <> 'Despachado'";
        Connection conn = null;
        try {
            conn = Conexion.getConexion();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, tipo);
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        } finally {
            Conexion.cerrarConexion(conn);
        }
    }

    @Override
    public List<Proveedor> listarProveedores() throws SQLException {
        List<Proveedor> proveedores = new ArrayList<>();
        String sql = "SELECT rut, razon_social, telefono FROM proveedores ORDER BY razon_social ASC";
        Connection conn = null;
        try {
            conn = Conexion.getConexion();
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    proveedores.add(new Proveedor(
                            rs.getString("rut"),
                            rs.getString("razon_social"),
                            rs.getString("telefono")
                    ));
                }
            }
        } finally {
            Conexion.cerrarConexion(conn);
        }
        return proveedores;
    }
}