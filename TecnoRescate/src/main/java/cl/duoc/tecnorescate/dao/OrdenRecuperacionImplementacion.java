
package cl.duoc.tecnorescate.dao;

import cl.duoc.tecnorescate.model.OrdenRecuperacion;
import cl.duoc.tecnorescate.model.RecuperacionDisco;
import cl.duoc.tecnorescate.model.RecuperacionMemoria;
import cl.duoc.tecnorescate.model.Solicitante;
import cl.duoc.tecnorescate.util.SQLConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenRecuperacionImplementacion implements OrdenRecuperacionDAO {

    @Override
    public void insertar(OrdenRecuperacion orden) throws SQLException {

        String sql = "INSERT INTO orden_recuperacion " +
                "(codigo, descripcion, cantidad_equipos, estado, solicitante_codigo, tipo) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conexion = SQLConnection.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                String tipo;
                if (orden instanceof RecuperacionDisco) {
                    tipo = "DISCO";
                } else if (orden instanceof RecuperacionMemoria) {
                    tipo = "MEMORIA";
                } else {
                    throw new SQLException("Tipo de recuperación desconocido");
                }
                try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                    ps.setString(1, orden.getCodigo());
                    ps.setString(2, orden.getDescripcion());
                    ps.setInt(3, orden.getCantidadEquipos());
                    ps.setString(4, orden.getEstado());
                    ps.setString(5, orden.getSolicitante().getCodigo());
                    ps.setString(6, tipo);
                    ps.executeUpdate();
                }
                insertarDatosTipo(conexion, orden);
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    private void insertarDatosTipo(Connection conexion, OrdenRecuperacion orden) throws SQLException {

        if (orden instanceof RecuperacionDisco disco) {
            String sql = "INSERT INTO recuperacion_disco " +
                    "(codigo, gigabytes, prioridad) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {

                ps.setString(1, disco.getCodigo());
                ps.setInt(2, disco.getGigabytes());
                ps.setString(3, disco.getPrioridad());

                ps.executeUpdate();
            }
        } else if (orden instanceof RecuperacionMemoria memoria) {
            String sql = "INSERT INTO recuperacion_memoria " +
                    "(codigo, medio, entrega) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, memoria.getCodigo());
                ps.setString(2, memoria.getMedio());
                ps.setString(3, memoria.getEntrega());
                ps.executeUpdate();
            }
        }
    }

    @Override
    public void actualizar(OrdenRecuperacion orden) throws SQLException {

        String sql = "UPDATE orden_recuperacion SET " +
                "descripcion = ?, cantidad_equipos = ?, estado = ?, " +
                "solicitante_codigo = ?, tipo = ? WHERE codigo = ?";
        try (Connection conexion = SQLConnection.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                String tipo;
                if (orden instanceof RecuperacionDisco) {
                    tipo = "DISCO";
                } else if (orden instanceof RecuperacionMemoria) {
                    tipo = "MEMORIA";
                } else {
                    throw new SQLException("Tipo de recuperación desconocido");
                }
                try (PreparedStatement ps = conexion.prepareStatement(sql)) {

                    ps.setString(1, orden.getDescripcion());
                    ps.setInt(2, orden.getCantidadEquipos());
                    ps.setString(3, orden.getEstado());
                    ps.setString(4, orden.getSolicitante().getCodigo());
                    ps.setString(5, tipo);
                    ps.setString(6, orden.getCodigo());
                    int filas = ps.executeUpdate();
                    if (filas == 0) {
                        throw new SQLException("No se encontró la solicitud");
                    }
                }
                try (PreparedStatement ps = conexion.prepareStatement(
                        "DELETE FROM recuperacion_disco WHERE codigo = ?")) {
                    ps.setString(1, orden.getCodigo());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conexion.prepareStatement(
                        "DELETE FROM recuperacion_memoria WHERE codigo = ?")) {
                    ps.setString(1, orden.getCodigo());
                    ps.executeUpdate();
                }
                insertarDatosTipo(conexion, orden);
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        try (Connection conexion = SQLConnection.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                String sqlDisco =
                        "DELETE FROM recuperacion_disco WHERE codigo = ?";
                try (PreparedStatement ps = conexion.prepareStatement(sqlDisco)) {
                    ps.setString(1, codigo);
                    ps.executeUpdate();
                }
                String sqlMemoria =
                        "DELETE FROM recuperacion_memoria WHERE codigo = ?";
                try (PreparedStatement ps = conexion.prepareStatement(sqlMemoria)) {
                    ps.setString(1, codigo);
                    ps.executeUpdate();
                }
                String sqlOrden =
                        "DELETE FROM orden_recuperacion WHERE codigo = ?";
                try (PreparedStatement ps = conexion.prepareStatement(sqlOrden)) {
                    ps.setString(1, codigo);

                    int filas = ps.executeUpdate();

                    if (filas == 0) {
                        throw new SQLException("No se encontró la solicitud");
                    }
                }
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    @Override
    public OrdenRecuperacion buscarPorCodigo(String codigo) throws SQLException {

        String sql = "SELECT o.*, s.nombre, s.correo, " +
                "d.gigabytes, d.prioridad, m.medio, m.entrega " +
                "FROM orden_recuperacion o " +
                "INNER JOIN solicitante s ON o.solicitante_codigo = s.codigo " +
                "LEFT JOIN recuperacion_disco d ON o.codigo = d.codigo " +
                "LEFT JOIN recuperacion_memoria m ON o.codigo = m.codigo " +
                "WHERE o.codigo = ?";
        try (Connection conexion = SQLConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearOrden(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<OrdenRecuperacion> listarTodos() throws SQLException {

        List<OrdenRecuperacion> ordenes = new ArrayList<>();

        String sql = "SELECT o.*, s.nombre, s.correo, " +
                "d.gigabytes, d.prioridad, m.medio, m.entrega " +
                "FROM orden_recuperacion o " +
                "INNER JOIN solicitante s ON o.solicitante_codigo = s.codigo " +
                "LEFT JOIN recuperacion_disco d ON o.codigo = d.codigo " +
                "LEFT JOIN recuperacion_memoria m ON o.codigo = m.codigo " +
                "ORDER BY o.codigo";
        try (Connection conexion = SQLConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ordenes.add(mapearOrden(rs));
            }
        }
        return ordenes;
    }
    private OrdenRecuperacion mapearOrden(ResultSet rs) throws SQLException {
        Solicitante solicitante = new Solicitante(
                rs.getString("solicitante_codigo"),
                rs.getString("nombre"),
                rs.getString("correo")
        );
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        int cantidad = rs.getInt("cantidad_equipos");

        OrdenRecuperacion orden;

        if ("DISCO".equals(rs.getString("tipo"))) {

            orden = new RecuperacionDisco(
                    codigo,
                    descripcion,
                    cantidad,
                    solicitante,
                    rs.getInt("gigabytes"),
                    rs.getString("prioridad")
            );

        } else if ("MEMORIA".equals(rs.getString("tipo"))) {

            orden = new RecuperacionMemoria(
                    codigo,
                    descripcion,
                    cantidad,
                    solicitante,
                    rs.getString("medio"),
                    rs.getString("entrega")
            );
        } else {
            throw new SQLException("Tipo de solicitud desconocido");
        }
        orden.setEstado(rs.getString("estado"));
        return orden;
    }

    @Override
    public int contarPorSolicitante(String codigoSolicitante)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM orden_recuperacion " +
                "WHERE solicitante_codigo = ?";
        try (Connection conexion = SQLConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigoSolicitante);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    @Override
    public boolean existeCodigo(String codigo) throws SQLException {

        String sql = "SELECT COUNT(*) FROM orden_recuperacion WHERE codigo = ?";

        try (Connection conexion = SQLConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
}
