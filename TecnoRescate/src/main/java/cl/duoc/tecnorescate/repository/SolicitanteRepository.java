package cl.duoc.tecnorescate.repository;

import cl.duoc.tecnorescate.dao.SolicitanteDAO;
import cl.duoc.tecnorescate.model.Solicitante;
import java.sql.SQLException;
import java.util.List;

public class SolicitanteRepository {
    private final SolicitanteDAO dao;

    public SolicitanteRepository(SolicitanteDAO dao) {
        this.dao = dao;
    }

    public void agregar(Solicitante solicitante) {
        try {
            dao.insertar(solicitante);

        } catch (SQLException e) {
            throw new RuntimeException("Error al agregar el solicitante", e);
        }
    }

    public Solicitante buscar(String codigo) {
        try {
            return dao.buscarPorCodigo(codigo);

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar el solicitante", e);
        }
    }

    public List<Solicitante> listar() {
        try {
            return dao.listarTodos();

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar los solicitantes", e);
        }
    }

}
