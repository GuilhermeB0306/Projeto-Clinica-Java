package br.com.clinica.controller;

import br.com.clinica.DAO.ConsultasDAO;
import br.com.clinica.DAO.MedicosDAO;
import br.com.clinica.DAO.PacientesDAO;
import br.com.clinica.model.Consultas;
import br.com.clinica.model.Medicos;
import br.com.clinica.model.Pacientes;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.ResourceBundle;

public class ConsultaFormController implements Initializable {

    @FXML private ComboBox<Medicos> cbMedico;
    @FXML private ComboBox<Pacientes> cbPaciente;

    @FXML private DatePicker dpData;
    @FXML private TextField txtHora;

    private Stage dialogStage;
    private Consultas consulta;
    private boolean okClicked = false;
    private boolean isNovo;

    private ConsultasDAO daoConsulta = new ConsultasDAO();
    private MedicosDAO daoMedico = new MedicosDAO();
    private PacientesDAO daoPaciente = new PacientesDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarComboBoxes();
        carregarListas();
    }

    private void configurarComboBoxes() {
        cbMedico.setConverter(new StringConverter<Medicos>() {
            @Override
            public String toString(Medicos m) {
                if (m == null) return null;
                return m.getCodm() + " - " + m.getNome();
            }
            @Override
            public Medicos fromString(String string) { return null; } // Não precisamos converter texto digitado de volta
        });

        cbPaciente.setConverter(new StringConverter<Pacientes>() {
            @Override
            public String toString(Pacientes p) {
                if (p == null) return null;
                return p.getCodp() + " - " + p.getNome();
            }
            @Override
            public Pacientes fromString(String string) { return null; }
        });
    }

    private void carregarListas() {
        try {
            List<Medicos> medicos = daoMedico.listarTodos();
            cbMedico.setItems(FXCollections.observableArrayList(medicos));

            List<Pacientes> pacientes = daoPaciente.listarTodos();
            cbPaciente.setItems(FXCollections.observableArrayList(pacientes));
        } catch (SQLException e) {
            mostrarAlerta("Erro ao carregar", "Não foi possível carregar as listas do banco de dados:\n" + e.getMessage());
        }
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setConsulta(Consultas consulta, boolean isNovo) {
        this.consulta = consulta;
        this.isNovo = isNovo;

        if (!isNovo) {
            for (Medicos m : cbMedico.getItems()) {
                if (m.getCodm() == consulta.getCodm()) {
                    cbMedico.getSelectionModel().select(m);
                    break;
                }
            }

            for (Pacientes p : cbPaciente.getItems()) {
                if (p.getCodp() == consulta.getCodp()) {
                    cbPaciente.getSelectionModel().select(p);
                    break;
                }
            }

            if (consulta.getData_consulta() != null) dpData.setValue(consulta.getData_consulta());
            if (consulta.getHora() != null) txtHora.setText(consulta.getHora().toString());
        }
    }

    public boolean isOkClicked() { return okClicked; }

    @FXML
    private void handleSalvar() {

        if (validarEntrada()) {

            Consultas antiga = new Consultas();
            antiga.setCodm(consulta.getCodm());
            antiga.setCodp(consulta.getCodp());
            antiga.setData_consulta(consulta.getData_consulta());
            antiga.setHora(consulta.getHora());

            consulta.setCodm(cbMedico.getValue().getCodm());
            consulta.setCodp(cbPaciente.getValue().getCodp());
            consulta.setData_consulta(dpData.getValue());

            String horaStr = txtHora.getText();
            if (horaStr.length() == 4) horaStr = "0" + horaStr;
            consulta.setHora(LocalTime.parse(horaStr));

            try {
                if (isNovo) {
                    daoConsulta.insert(consulta);
                } else {
                    daoConsulta.update(antiga, consulta);
                }

                okClicked = true;
                dialogStage.close();

            } catch (SQLException e) {
                tratarErroBanco(e);
            }
        }
    }

    private void tratarErroBanco(SQLException e) {
        if (e.getErrorCode() == 1062) {
            mostrarAlerta("Conflito de Horário", "Já existe uma consulta marcada com esses mesmos dados.");
        } else {
            mostrarAlerta("Erro de Banco", "Não foi possível salvar a consulta.\n" + e.getMessage());
            System.out.println(e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        dialogStage.close();
    }

    private boolean validarEntrada() {
        String erro = "";

        if (cbMedico.getValue() == null) erro += "Por favor, selecione o Médico.\n";
        if (cbPaciente.getValue() == null) erro += "Por favor, selecione o Paciente.\n";

        if (dpData.getValue() == null) erro += "A data da consulta é obrigatória.\n";

        try {
            String hora = txtHora.getText();
            if (hora == null || hora.isEmpty()) {
                erro += "A hora é obrigatória.\n";
            } else {
                if (hora.length() == 4) hora = "0" + hora;
                LocalTime.parse(hora);
            }
        } catch (DateTimeParseException e) {
            erro += "Formato de hora inválido. Use HH:MM (ex: 14:30).\n";
        }

        if (erro.isEmpty()) return true;

        mostrarAlerta("Campos Inválidos", erro);
        return false;
    }

    private void mostrarAlerta(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText(titulo);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}