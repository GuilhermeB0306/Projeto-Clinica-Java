package br.com.clinica.controller;

import br.com.clinica.DAO.PacientesDAO;
import br.com.clinica.model.Pacientes;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class PacienteFormController {

    @FXML private TextField txtCodp;
    @FXML private TextField txtNome;
    @FXML private TextField txtIdade;
    @FXML private TextField txtRG;
    @FXML private TextField txtProblema;

    private Stage dialogStage;
    private Pacientes paciente;
    private boolean okClicked = false;
    private boolean isNovo;

    private PacientesDAO dao = new PacientesDAO();

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setPaciente(Pacientes paciente, boolean isNovo) {
        this.paciente = paciente;
        this.isNovo = isNovo;

        if (!isNovo) {
            txtCodp.setText(String.valueOf(paciente.getCodp()));
            txtCodp.setDisable(true);

            txtNome.setText(paciente.getNome());
            txtIdade.setText(String.valueOf(paciente.getIdade()));
            txtRG.setText(String.valueOf(paciente.getRG()));
            txtProblema.setText(paciente.getProblema());
        }
    }

    public boolean isOkClicked() { return okClicked; }

    @FXML
    private void handleSalvar() {
        if (validarEntrada()) {
            paciente.setCodp(Integer.parseInt(txtCodp.getText()));
            paciente.setNome(txtNome.getText());
            paciente.setIdade(Integer.parseInt(txtIdade.getText()));
            paciente.setRG(Long.parseLong(txtRG.getText()));
            paciente.setProblema(txtProblema.getText());

            try {
                if (isNovo) {
                    dao.insert(paciente);
                } else {
                    dao.update(paciente);
                }
                okClicked = true;
                dialogStage.close();

            } catch (SQLException e) {
                tratarErroBanco(e);
            } catch (Exception e) {
                mostrarAlerta("Erro Inesperado", e.getMessage());
            }
        }
    }

    private void tratarErroBanco(SQLException e) {
        System.out.println("Erro do Banco: " + e.getMessage());

        if (e.getErrorCode() == 1062) {
            String msgErro = e.getMessage();

            if (msgErro.contains(txtRG.getText())) {
                mostrarAlerta("RG Duplicado", "O RG " + txtRG.getText() + " já pertence a outro paciente.");
            }
            else if (msgErro.toUpperCase().contains("PRIMARY")) {
                mostrarAlerta("Código Duplicado", "O Código (ID) " + txtCodp.getText() + " já existe.");
            }
            else if (msgErro.contains(txtCodp.getText())) {
                mostrarAlerta("Código Duplicado", "O Código (ID) " + txtCodp.getText() + " já existe.");
            }
            else {
                mostrarAlerta("Dado Duplicado", "Já existe um registro com esses dados.\n" + msgErro);
            }
        } else {
            mostrarAlerta("Erro de Banco", "Não foi possível salvar.\n" + e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        dialogStage.close();
    }

    private boolean validarEntrada() {
        String erro = "";

        try {
            int cod = Integer.parseInt(txtCodp.getText());
            if (cod <= 0) erro += "Código deve ser maior que 0.\n";
        } catch (NumberFormatException e) { erro += "Código inválido (digite números).\n"; }

        if (txtNome.getText() == null || txtNome.getText().trim().isEmpty()) {
            erro += "Nome é obrigatório.\n";
        }

        try {
            int idade = Integer.parseInt(txtIdade.getText());
            if (idade <= 0) erro += "Idade deve ser maior que 0.\n";
        } catch (NumberFormatException e) { erro += "Idade inválida.\n"; }

        try {
            Long.parseLong(txtRG.getText());
        } catch (NumberFormatException e) { erro += "RG deve conter apenas números.\n"; }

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