package br.com.clinica.DAO;

import br.com.clinica.model.Ambulatorios;
import java.sql.*;
import br.com.clinica.util.Conexao;
import java.util.ArrayList;
import java.util.List;

public class AmbulatorioDAO {

    public void insert(Ambulatorios ambulatorio) throws SQLException{
        String sql = "{CALL sp_ambulatorios_insert(?, ?, ?)}";
        try(Connection conn = Conexao.getConnection();
            CallableStatement cs = conn.prepareCall(sql)){

            cs.setInt(1, ambulatorio.getNroa());
            cs.setInt(2, ambulatorio.getAndar());
            cs.setInt(3, ambulatorio.getCapacidade());

            cs.execute();
        }
    }
    public void update(Ambulatorios ambulatorio) throws SQLException{
        String sql = "{CALL sp_ambulatorios_update(?, ?, ?)}";

        try(Connection conn = Conexao.getConnection();
            CallableStatement cs = conn.prepareCall(sql)){

            cs.setInt(1, ambulatorio.getNroa());
            cs.setInt(2, ambulatorio.getAndar());
            cs.setInt(3, ambulatorio.getCapacidade());

            cs.execute();
        }
    }
    public void delete(Ambulatorios ambulatorio) throws SQLException{
        String sql = "{CALL sp_ambulatorios_delete(?)}";

        try(Connection conn = Conexao.getConnection();
        CallableStatement cs = conn.prepareCall(sql)){
            cs.setInt(1, ambulatorio.getNroa());
            cs.execute();
        }
    }
    public List<Ambulatorios> listarTodos() throws SQLException {
        List<Ambulatorios> lista = new ArrayList<>();
        String sql = "SELECT * FROM vw_ambulatorios";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Ambulatorios a = new Ambulatorios();
                a.setNroa(rs.getInt("nroa"));
                a.setAndar(rs.getInt("andar"));
                a.setCapacidade(rs.getInt("capacidade"));

                lista.add(a);
            }
        }

        return lista;
    }
    public Ambulatorios buscarPorId(int nroa) throws SQLException {
        String sql = "SELECT * FROM vw_ambulatorios WHERE nroa = ?";
        Ambulatorios a = null;

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, nroa);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    a = new Ambulatorios();
                    a.setNroa(rs.getInt("nroa"));
                    a.setAndar(rs.getInt("andar"));
                    a.setCapacidade(rs.getInt("capacidade"));
                }
            }
        }

        return a;
    }
}

