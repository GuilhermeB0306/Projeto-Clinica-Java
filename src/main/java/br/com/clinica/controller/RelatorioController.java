package br.com.clinica.controller;

import br.com.clinica.DAO.RelatoriosDAO;
import br.com.clinica.model.*;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.util.List;

public class RelatorioController {

    @FXML private ComboBox<String> cbTipoRelatorio;
    @FXML private ComboBox<String> cbDepartamento;
    @FXML private TextField txtCodPaciente;
    @FXML private DatePicker dpData;
    @FXML private TableView<Object> tblResultados;

    private RelatoriosDAO dao = new RelatoriosDAO();

    @FXML
    public void initialize() {
        cbTipoRelatorio.getItems().addAll(
                "a) Todas consultas médicas",
                "b) Ambulatório maior capacidade sem médico",
                "c) Salários superiores no departamento",
                "d) Salários (Todos ou por Departamento)",
                "e) Médicos com consultas em data específica",
                "f) Médicos por Paciente",
                "g) Total de médicos por idade",
                "h) Média de capacidade por andar",
                "i) Pacientes com consultas anteriores à data"
        );

        atualizarDepartamentos();

        cbTipoRelatorio.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            esconderTodosFiltros();
            if (newVal != null) {
                if (newVal.startsWith("c)") || newVal.startsWith("d)")) {
                    cbDepartamento.setVisible(true);
                    cbDepartamento.setManaged(true);

                    if (newVal.startsWith("c)")) {
                        cbDepartamento.getItems().remove("TODOS OS SETORES");
                    } else {
                        if (!cbDepartamento.getItems().contains("TODOS OS SETORES")) {
                            cbDepartamento.getItems().add(0, "TODOS OS SETORES");
                        }
                    }
                } else if (newVal.startsWith("f)")) {
                    txtCodPaciente.setVisible(true); txtCodPaciente.setManaged(true);
                } else if (newVal.startsWith("e)") || newVal.startsWith("i)")) {
                    dpData.setVisible(true); dpData.setManaged(true);
                }
            }
        });
    }

    private void atualizarDepartamentos() {
        try {
            List<String> deptos = dao.listarDepartamentosUnicos();
            cbDepartamento.getItems().clear();
            cbDepartamento.getItems().addAll(deptos);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void esconderTodosFiltros() {
        cbDepartamento.setVisible(false); cbDepartamento.setManaged(false);
        txtCodPaciente.setVisible(false); txtCodPaciente.setManaged(false);
        dpData.setVisible(false);         dpData.setManaged(false);
    }

    private void mostrarAlerta(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void configurarColunas(String... nomes) {
        tblResultados.getColumns().clear();
        for (String nome : nomes) {
            String[] partes = nome.split(":");
            TableColumn<Object, String> col = new TableColumn<>(partes[0]);
            col.setCellValueFactory(new PropertyValueFactory<>(partes[1]));
            col.setMinWidth(100);
            tblResultados.getColumns().add(col);
        }
    }

    @FXML
    public void gerarRelatorio() {
        String selecionado = cbTipoRelatorio.getValue();
        if (selecionado == null) return;

        try {
            if (selecionado.startsWith("a)")) {
                configurarColunas("Médico:nomeMedico", "Paciente:nomePaciente", "Data:dataConsulta", "Hora:hora");
                tblResultados.setItems(FXCollections.observableArrayList(dao.listarTodasConsultas()));
            }
            else if (selecionado.startsWith("b)")) {
                configurarColunas("Nro Amb.:nroa", "Andar:andar", "Capacidade:capacidade");
                tblResultados.setItems(FXCollections.observableArrayList(dao.buscarAmbulatorioMaiorCapSemMedico()));
            }
            else if (selecionado.startsWith("c)")) {
                String depto = cbDepartamento.getValue();
                if (depto == null || depto.equals("TODOS OS SETORES") || depto.isEmpty()) {
                    mostrarAlerta("É obrigatório selecionar um departamento específico para esta consulta.");
                    return;
                }
                configurarColunas("Nome:nome", "Salário:salario", "Depto:departamento");
                tblResultados.setItems(FXCollections.observableArrayList(dao.buscarMaiorSalarioDepartamento(depto)));
            }
            else if (selecionado.startsWith("d)")) {
                String depto = cbDepartamento.getValue();
                // Se for "TODOS OS SETORES", passamos null para o DAO trazer tudo
                String filtroDepto = (depto == null || depto.equals("TODOS OS SETORES")) ? null : depto;
                configurarColunas("Nome:nome", "Salário:salario", "Depto:departamento");
                tblResultados.setItems(FXCollections.observableArrayList(dao.listarSalarios(filtroDepto)));
            }
            // ... (restante dos casos e, f, g, h, i continuam iguais) ...
            else if (selecionado.startsWith("e)")) {
                if (dpData.getValue() == null) { mostrarAlerta("Selecione uma data."); return; }
                configurarColunas("Médico:nomeMedico", "Data:dataConsulta", "Hora:hora");
                tblResultados.setItems(FXCollections.observableArrayList(dao.buscarMedicosPorData(dpData.getValue())));
            }
            else if (selecionado.startsWith("f)")) {
                if (txtCodPaciente.getText().isEmpty()) { mostrarAlerta("Informe o código do paciente."); return; }
                configurarColunas("Médico:nomeMedico", "Paciente:nomePaciente", "Data:dataConsulta");
                tblResultados.setItems(FXCollections.observableArrayList(dao.buscarMedicosPorPaciente(Integer.parseInt(txtCodPaciente.getText()))));
            }
            else if (selecionado.startsWith("g)")) {
                configurarColunas("Idade:idade", "Total Médicos:totalMedicos");
                tblResultados.setItems(FXCollections.observableArrayList(dao.listarTotalMedicosPorIdade()));
            }
            else if (selecionado.startsWith("h)")) {
                configurarColunas("Andar:andar", "Média Cap.:mediaCapacidade");
                tblResultados.setItems(FXCollections.observableArrayList(dao.listarMediaCapacidadePorAndar()));
            }
            else if (selecionado.startsWith("i)")) {
                if (dpData.getValue() == null) { mostrarAlerta("Selecione a data."); return; }
                configurarColunas("Nome:nome", "Idade:idade", "Problema:problema");
                tblResultados.setItems(FXCollections.observableArrayList(dao.buscarPacientesConsultasAnteriores(dpData.getValue())));
            }
        } catch (Exception e) {
            mostrarAlerta("Erro: " + e.getMessage());
        }
    }
}