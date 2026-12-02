package dao;

import model.Solicitante;

import java.sql.SQLException;
import java.util.List;

public interface SolicitanteDAO {
    void insertar(Solicitante solicitante) throws SQLException;

    Solicitante buscarPorCodigo(String codigo) throws SQLException;

    List<Solicitante> listarTodos() throws SQLException;

}
