package br.com.clinica.DAO;

import br.com.clinica.model.Pacientes;
import br.com.clinica.util.Conexao;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PacientesDAO {

    public void insert(Pacientes paciente) throws SQLException {
        String sql = "{CALL sp_pacientes_insert(?, ?, ?, ?, ?)}";
        try (Connection conn = Conexao.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, paciente.getCodp());
            cs.setString(2, paciente.getNome());
            cs.setInt(3, paciente.getIdade());
            cs.setLong(4, paciente.getRG());
            cs.setString(5, paciente.getProblema());
            cs.execute();
        }
    }

    public void update(Pacientes paciente) throws SQLException {
        String sql = "{CALL sp_pacientes_update(?, ?, ?, ?, ?)}";
        try (Connection conn = Conexao.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, paciente.getCodp());
            cs.setString(2, paciente.getNome());
            cs.setInt(3, paciente.getIdade());
            cs.setLong(4, paciente.getRG());
            cs.setString(5, paciente.getProblema());
            cs.execute();
        }
    }

    public void delete(int codp) throws SQLException {
        String sql = "{CALL sp_pacientes_delete(?)}";
        try (Connection conn = Conexao.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, codp);
            cs.execute();
        }
    }


    public List<Pacientes> listarTodos() throws SQLException {
        List<Pacientes> lista = new ArrayList<>();
        String sql = "SELECT * FROM vw_pacientes"; // Certifique-se que esta View existe no BD

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Pacientes p = new Pacientes();
                p.setCodp(rs.getInt("codp"));
                p.setNome(rs.getString("nome"));
                p.setIdade(rs.getInt("idade"));
                p.setRG(rs.getLong("rg"));
                p.setProblema(rs.getString("problema"));
                lista.add(p);
            }
        }
        return lista;
    }

    public Pacientes buscarPorId(int codp) throws SQLException {
        String sql = "SELECT * FROM vw_pacientes WHERE codp = ?";
        Pacientes p = null;

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, codp);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    p = new Pacientes();
                    p.setCodp(rs.getInt("codp"));
                    p.setNome(rs.getString("nome"));
                    p.setIdade(rs.getInt("idade"));
                    p.setRG(rs.getLong("rg"));
                    p.setProblema(rs.getString("problema"));
                }
            }
        }
        return p;
    }
}