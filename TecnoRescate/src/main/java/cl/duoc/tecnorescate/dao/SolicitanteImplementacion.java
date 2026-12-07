
package cl.duoc.tecnorescate.dao;

import cl.duoc.tecnorescate.model.Solicitante;
import cl.duoc.tecnorescate.util.SQLConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SolicitanteImplementacion implements SolicitanteDAO {

    @Override
    public void insertar(Solicitante solicitante) throws SQLException {

        String sql = "INSERT INTO solicitante (codigo, nombre, correo) " +
                "VALUES (?, ?, ?)";
        try (Connection conexion = SQLConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, solicitante.getCodigo());
            ps.setString(2, solicitante.getNombre());
            ps.setString(3, solicitante.getCorreo());
            ps.executeUpdate();
        }
    }

    @Override
    public Solicitante buscarPorCodigo(String codigo) throws SQLException {

        String sql = "SELECT codigo, nombre, correo " +
                "FROM solicitante WHERE codigo = ?";
        try (Connection conexion = SQLConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Solicitante(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("correo")
                    );
                }
            }
        }

        return null;
    }
    @Override
    public List<Solicitante> listarTodos() throws SQLException {
        List<Solicitante> solicitantes = new ArrayList<>();

        String sql = "SELECT codigo, nombre, correo " +
                "FROM solicitante ORDER BY codigo";
        try (Connection conexion = SQLConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Solicitante solicitante = new Solicitante(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                );
                solicitantes.add(solicitante);
            }
        }
        return solicitantes;
    }
}
