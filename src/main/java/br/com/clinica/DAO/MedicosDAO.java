package br.com.clinica.DAO;

import br.com.clinica.model.Medicos;
import br.com.clinica.util.Conexao;

import java.sql.*;

import java.util.ArrayList;
import java.util.List;

public class MedicosDAO {

    public void insert(Medicos medico) throws SQLException {
        String sql = "{CALL sp_medicos_insert(?, ?, ?, ?, ?, ?, ?)}";
        try(Connection conn = Conexao.getConnection();
            CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, medico.getCodm());
            cs.setString(2, medico.getNome());
            cs.setInt(3, medico.getIdade());
            cs.setString(4, medico.getEspecialidade());
            cs.setLong(5, medico.getRG());
            cs.setString(6, medico.getCidade());
            cs.setInt(7, medico.getFkNroa());

            cs.execute();
        }
    }
    public void update(Medicos medico) throws SQLException {
        String sql = "{CALL sp_medicos_update(?, ?, ?, ?, ?, ?, ?)}";
        try(Connection conn = Conexao.getConnection();
            CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, medico.getCodm());
            cs.setString(2, medico.getNome());
            cs.setInt(3, medico.getIdade());
            cs.setString(4, medico.getEspecialidade());
            cs.setLong(5, medico.getRG());
            cs.setString(6, medico.getCidade());
            cs.setInt(7, medico.getFkNroa());

            cs.execute();
        }
    }
    public void delete(Medicos medico) throws SQLException{
        String sql = "{CALL sp_medicos_delete(?)}";
        try(Connection conn = Conexao.getConnection();
            CallableStatement cs = conn.prepareCall(sql)){

            cs.setInt(1, medico.getCodm());

            cs.execute();
        }
    }
    public List<Medicos> listarTodos() throws SQLException {
        List<Medicos> lista = new ArrayList<>();
        String sql = "SELECT * FROM vw_medicos";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Medicos m = new Medicos();
                m.setCodm(rs.getInt("codm"));
                m.setNome(rs.getString("nome"));
                m.setIdade(rs.getInt("idade"));
                m.setEspecialidade(rs.getString("especialidade"));
                m.setRG(rs.getLong("rg"));
                m.setCidade(rs.getString("cidade"));
                m.setFkNroa(rs.getInt("nroa"));

                lista.add(m);
            }
        }

        return lista;
    }
    public Medicos buscarPorId(int codm) throws SQLException {
        String sql = "SELECT * FROM vw_medicos WHERE codm = ?";
        Medicos m = null;

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, codm);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    m = new Medicos();
                    m.setCodm(rs.getInt("codm"));
                    m.setNome(rs.getString("nome"));
                    m.setIdade(rs.getInt("idade"));
                    m.setEspecialidade(rs.getString("especialidade"));
                    m.setRG(rs.getLong("rg"));
                    m.setCidade(rs.getString("cidade"));
                    m.setFkNroa(rs.getInt("nroa"));
                }
            }
        }

        return m;
    }
}

