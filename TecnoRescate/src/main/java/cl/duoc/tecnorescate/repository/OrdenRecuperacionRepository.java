package cl.duoc.tecnorescate.repository;

import cl.duoc.tecnorescate.dao.OrdenRecuperacionDAO;
import cl.duoc.tecnorescate.model.OrdenRecuperacion;

import java.sql.SQLException;
import java.util.List;

public class OrdenRecuperacionRepository {

    private final OrdenRecuperacionDAO dao;

    public OrdenRecuperacionRepository(OrdenRecuperacionDAO dao) {
        this.dao = dao;
    }

    public void agregar(OrdenRecuperacion orden) {
        try {
            if (dao.existeCodigo(orden.getCodigo())) {
                throw new IllegalArgumentException("El código ya existe");
            }

            dao.insertar(orden);

        } catch (SQLException e) {
            throw new RuntimeException("Error al agregar la orden", e);
        }
    }

    public OrdenRecuperacion buscar(String codigo) {
        try {
            return dao.buscarPorCodigo(codigo);

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar la orden", e);
        }
    }

    public List<OrdenRecuperacion> listar() {
        try {
            return dao.listarTodos();

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar las órdenes", e);
        }
    }

    public void actualizar(OrdenRecuperacion orden) {
        try {
            dao.actualizar(orden);

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar la orden", e);
        }
    }

    public void eliminar(String codigo) {
        try {
            dao.eliminar(codigo);

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar la orden", e);
        }
    }

    public int contarPorSolicitante(String codigoSolicitante) {
        try {
            return dao.contarPorSolicitante(codigoSolicitante);

        } catch (SQLException e) {
            throw new RuntimeException("Error al contar las órdenes", e);
        }
    }

}
