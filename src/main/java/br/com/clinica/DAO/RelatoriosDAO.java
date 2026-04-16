package br.com.clinica.DAO;

import br.com.clinica.model.*;
import br.com.clinica.util.Conexao;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class RelatoriosDAO {

    public List<String> listarDepartamentosUnicos() throws SQLException {
        List<String> lista = new ArrayList<>();
        String sql = "SELECT * FROM vw_relatorio_departamentos_ativos";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(rs.getString("departamento"));
            }
        }
        return lista;
    }

    public List<RelatorioAgenda> listarTodasConsultas() throws SQLException {
        List<RelatorioAgenda> lista = new ArrayList<>();
        String sql = "SELECT * FROM vw_consultas_com_nomes";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new RelatorioAgenda(rs.getInt("codm"), rs.getString("nome_medico"), rs.getInt("codp"),
                        rs.getString("nome_paciente"), rs.getDate("data_consulta").toLocalDate(), rs.getTime("hora").toLocalTime()));
            }
        }
        return lista;
    }

    public List<Ambulatorios> buscarAmbulatorioMaiorCapSemMedico() throws SQLException {
        List<Ambulatorios> lista = new ArrayList<>();
        String sql = "SELECT * FROM vw_ambulatorio_maior_cap_sem_medico";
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

    public List<Funcionarios> buscarMaiorSalarioDepartamento(String departamento) throws SQLException {
        List<Funcionarios> lista = new ArrayList<>();
        String sql = "SELECT * FROM vw_maior_salario_departamento WHERE departamento = ?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, departamento);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Funcionarios f = new Funcionarios();
                f.setNome(rs.getString("nome"));
                f.setSalario(BigDecimal.valueOf(rs.getDouble("salario")));
                f.setDepartamento(rs.getString("departamento"));
                lista.add(f);
            }
        }
        return lista;
    }

    public List<Funcionarios> listarSalarios(String departamento) throws SQLException {
        List<Funcionarios> lista = new ArrayList<>();
        boolean filtrar = departamento != null && !departamento.trim().isEmpty();
        String sql = filtrar ? "SELECT * FROM vw_salarios_departamento WHERE departamento = ?" : "SELECT * FROM vw_salarios_departamento";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (filtrar) stmt.setString(1, departamento);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Funcionarios f = new Funcionarios();
                f.setNome(rs.getString("nome"));
                f.setSalario(BigDecimal.valueOf(rs.getDouble("salario")));
                f.setDepartamento(rs.getString("departamento"));
                lista.add(f);
            }
        }
        return lista;
    }

    public List<RelatorioAgenda> buscarMedicosPorData(LocalDate data) throws SQLException {
        List<RelatorioAgenda> lista = new ArrayList<>();
        String sql = "SELECT * FROM vw_medicos_consultas_agenda WHERE data_consulta = ?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(data));
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                RelatorioAgenda r = new RelatorioAgenda();
                r.setCodm(rs.getInt("codm"));
                r.setNomeMedico(rs.getString("nome_medico"));
                r.setDataConsulta(rs.getDate("data_consulta").toLocalDate());
                r.setHora(rs.getTime("hora").toLocalTime());
                lista.add(r);
            }
        }
        return lista;
    }

    public List<RelatorioAgenda> buscarMedicosPorPaciente(int codPaciente) throws SQLException {
        List<RelatorioAgenda> lista = new ArrayList<>();
        String sql = "SELECT * FROM vw_medicos_por_paciente WHERE cod_paciente = ?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, codPaciente);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                RelatorioAgenda r = new RelatorioAgenda();
                r.setNomeMedico(rs.getString("nome_medico"));
                r.setCodp(rs.getInt("cod_paciente"));
                r.setNomePaciente(rs.getString("nome_paciente"));
                r.setDataConsulta(rs.getDate("data_consulta").toLocalDate());
                r.setHora(rs.getTime("hora").toLocalTime());
                lista.add(r);
            }
        }
        return lista;
    }

    public List<RelatorioIdade> listarTotalMedicosPorIdade() throws SQLException {
        List<RelatorioIdade> lista = new ArrayList<>();
        String sql = "SELECT * FROM vw_total_medicos_por_idade";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new RelatorioIdade(rs.getInt("idade"), rs.getInt("total_medicos")));
            }
        }
        return lista;
    }

    public List<RelatorioCapacidade> listarMediaCapacidadePorAndar() throws SQLException {
        List<RelatorioCapacidade> lista = new ArrayList<>();
        String sql = "SELECT * FROM vw_media_capacidade_andar";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new RelatorioCapacidade(rs.getInt("andar"), rs.getDouble("media_capacidade")));
            }
        }
        return lista;
    }


    public List<Pacientes> buscarPacientesConsultasAnteriores(LocalDate data) throws SQLException {
        List<Pacientes> lista = new ArrayList<>();
        String sql = "SELECT codp, nome, idade, rg, problema FROM vw_relatorio_pacientes_atendimento WHERE data_consulta < ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(data));
            ResultSet rs = stmt.executeQuery();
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
}