package br.com.clinica.DAO;

import br.com.clinica.model.Funcionarios;
import br.com.clinica.util.Conexao;

import java.sql.*;

import java.util.ArrayList;
import java.util.List;

public class FuncionarioDAO {

    public void insert(Funcionarios funcionario) throws SQLException{
        String sql = "{CALL sp_funcionarios_insert(?, ?, ?, ?, ?, ?, ?)}";
        try(Connection conn = Conexao.getConnection();
            CallableStatement cs = conn.prepareCall(sql)){

            cs.setInt(1, funcionario.getCodf());
            cs.setString(2, funcionario.getNome());
            cs.setInt(3, funcionario.getIdade());
            cs.setLong(4, funcionario.getRG());
            cs.setBigDecimal(5, funcionario.getSalario());
            cs.setString(6, funcionario.getDepartamento());
            cs.setInt(7, funcionario.getTempoServico());

            cs.execute();
        }
    }
    public void update(Funcionarios funcionario) throws SQLException{
        String sql = "{CALL sp_funcionarios_update(?, ?, ?, ?, ?, ?, ?)}";

        try(Connection conn = Conexao.getConnection();
            CallableStatement cs = conn.prepareCall(sql)){

            cs.setInt(1, funcionario.getCodf());
            cs.setString(2, funcionario.getNome());
            cs.setInt(3, funcionario.getIdade());
            cs.setLong(4, funcionario.getRG());
            cs.setBigDecimal(5, funcionario.getSalario());
            cs.setString(6, funcionario.getDepartamento());
            cs.setInt(7, funcionario.getTempoServico());

            cs.execute();
        }
    }
    public void delete(Funcionarios funcionario) throws SQLException{
        String sql = "{CALL sp_funcionarios_delete(?)}";

        try(Connection conn = Conexao.getConnection();
            CallableStatement cs = conn.prepareCall(sql)){

            cs.setInt(1, funcionario.getCodf());

            cs.execute();
        }
    }
    public List<Funcionarios> listarTodos() throws SQLException {
        List<Funcionarios> lista = new ArrayList<>();
        String sql = "SELECT * FROM vw_funcionarios";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Funcionarios f = new Funcionarios();

                f.setCodf(rs.getInt("codf"));
                f.setNome(rs.getString("nome"));
                f.setIdade(rs.getInt("idade"));
                f.setRG(rs.getLong("rg"));
                f.setSalario(rs.getBigDecimal("salario"));
                f.setDepartamento(rs.getString("departamento"));
                f.setTempoServico(rs.getInt("tempoServico"));

                lista.add(f);
            }
        }

        return lista;
    }
    public Funcionarios buscarPorId(int codf) throws SQLException {
        String sql = "SELECT * FROM vw_funcionarios WHERE codf = ?";
        Funcionarios f = null;

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, codf);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    f = new Funcionarios();

                    f.setCodf(rs.getInt("codf"));
                    f.setNome(rs.getString("nome"));
                    f.setIdade(rs.getInt("idade"));
                    f.setRG(rs.getLong("rg"));
                    f.setSalario(rs.getBigDecimal("salario"));
                    f.setDepartamento(rs.getString("departamento"));
                    f.setTempoServico(rs.getInt("tempoServico"));
                }
            }
        }

        return f;
    }
}

