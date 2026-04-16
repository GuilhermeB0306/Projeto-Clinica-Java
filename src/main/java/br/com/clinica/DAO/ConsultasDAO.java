package br.com.clinica.DAO;

import br.com.clinica.model.Consultas;
import br.com.clinica.util.Conexao;
import java.sql.*;

import java.util.List;
import java.util.ArrayList;

public class ConsultasDAO {

    public void insert(Consultas consulta) throws SQLException{
        String sql = "{CALL sp_consultas_insert(?, ?, ?, ?)}";

        try(Connection conn = Conexao.getConnection();
        CallableStatement cs = conn.prepareCall(sql)){
            cs.setInt(1, consulta.getCodm());
            cs.setInt(2, consulta.getCodp());
            cs.setDate(3, Date.valueOf(consulta.getData_consulta()));
            cs.setTime(4, Time.valueOf(consulta.getHora()));

            cs.execute();
        }
    }
    public void update(Consultas antiga, Consultas nova) throws SQLException {

        String sql = "{CALL sp_consultas_update(?, ?, ?, ?, ?, ?, ?, ?)}";

        try(Connection conn = Conexao.getConnection();
            CallableStatement cs = conn.prepareCall(sql)){

            cs.setInt(1, antiga.getCodm());
            cs.setInt(2, antiga.getCodp());
            cs.setDate(3, Date.valueOf(antiga.getData_consulta()));
            cs.setTime(4, Time.valueOf(antiga.getHora()));
            cs.setInt(5, nova.getCodm());
            cs.setInt(6, nova.getCodp());
            cs.setDate(7, Date.valueOf(nova.getData_consulta()));
            cs.setTime(8, Time.valueOf(nova.getHora()));

            cs.execute();
        }
    }
    public void delete(Consultas consulta) throws SQLException{
        String sql = "{CALL sp_consultas_delete(?, ?, ?, ?)}";

        try(Connection conn = Conexao.getConnection();
            CallableStatement cs = conn.prepareCall(sql)){
                cs.setInt(1, consulta.getCodm());
                cs.setInt(2, consulta.getCodp());
                cs.setDate(3, Date.valueOf(consulta.getData_consulta()));
                cs.setTime(4, Time.valueOf(consulta.getHora()));

                cs.execute();
        }
    }
    public List<Consultas> buscarPorCodigo(int codigo, String tipo) throws SQLException {
        List<Consultas> lista = new ArrayList<>();
        String sql;

        if (tipo.equalsIgnoreCase("medico")) {
            sql = "SELECT * FROM vw_consultas WHERE codm = ?";
        } else {
            sql = "SELECT * FROM vw_consultas WHERE codp = ?";
        }

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, codigo);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Consultas c = new Consultas();
                c.setCodm(rs.getInt("codm"));
                c.setCodp(rs.getInt("codp"));
                c.setData_consulta(rs.getDate("data_consulta").toLocalDate());
                c.setHora(rs.getTime("hora").toLocalTime());
                lista.add(c);
            }
        }

        return lista;
    }
    public List<Consultas> listarTodos() throws SQLException {
        List<Consultas> lista = new ArrayList<>();
        String sql = "SELECT * FROM vw_consultas";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Consultas c = new Consultas();
                c.setCodm(rs.getInt("codm"));
                c.setCodp(rs.getInt("codp"));
                c.setData_consulta(rs.getDate("data_consulta").toLocalDate());
                c.setHora(rs.getTime("hora").toLocalTime());


                lista.add(c);
            }
        }

        return lista;
    }

}
