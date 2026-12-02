package cl.duoc.tecnorescate.dao;

import cl.duoc.tecnorescate.model.OrdenRecuperacion;
import java.sql.SQLException;
import java.util.List;

public interface OrdenRecuperacionDAO {

    void insertar(OrdenRecuperacion orden) throws SQLException;

    void actualizar(OrdenRecuperacion orden) throws SQLException;

    void eliminar(String codigo) throws SQLException;

    OrdenRecuperacion buscarPorCodigo(String codigo) throws SQLException;

    List<OrdenRecuperacion> listarTodos() throws SQLException;

    int contarPorSolicitante(String codigoSolicitante) throws SQLException;

    boolean existeCodigo(String codigo) throws SQLException;

}
