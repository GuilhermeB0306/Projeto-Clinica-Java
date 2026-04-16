package br.com.clinica.controller;

import br.com.clinica.DAO.MedicosDAO;
import br.com.clinica.model.Medicos;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class MedicoFormController {

    @FXML private TextField txtCodm;
    @FXML private TextField txtNome;
    @FXML private TextField txtIdade;
    @FXML private TextField txtEspecialidade;
    @FXML private TextField txtRG;
    @FXML private TextField txtCidade;
    @FXML private TextField txtNroa;

    private Stage dialogStage;
    private Medicos medico;
    private boolean okClicked = false;
    private boolean isNovo;

    private MedicosDAO dao = new MedicosDAO();

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setMedico(Medicos medico, boolean isNovo) {
        this.medico = medico;
        this.isNovo = isNovo;

        if (!isNovo) {
            txtCodm.setText(String.valueOf(medico.getCodm()));
            txtCodm.setDisable(true);

            txtNome.setText(medico.getNome());
            txtIdade.setText(String.valueOf(medico.getIdade()));
            txtEspecialidade.setText(medico.getEspecialidade());
            txtRG.setText(String.valueOf(medico.getRG()));
            txtCidade.setText(medico.getCidade());
            txtNroa.setText(String.valueOf(medico.getFkNroa()));
        }
    }

    public boolean isOkClicked() { return okClicked; }

    @FXML
    private void handleSalvar() {
        if (validarEntrada()) {
            medico.setCodm(Integer.parseInt(txtCodm.getText()));
            medico.setNome(txtNome.getText());
            medico.setIdade(Integer.parseInt(txtIdade.getText()));
            medico.setEspecialidade(txtEspecialidade.getText());
            medico.setRG(Long.parseLong(txtRG.getText()));
            medico.setCidade(txtCidade.getText());
            medico.setFkNroa(Integer.parseInt(txtNroa.getText()));

            try {
                if (isNovo) {
                    dao.insert(medico);
                } else {
                    dao.update(medico);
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
        System.out.println("Erro SQL: " + e.getMessage()); // Debug

        if (e.getErrorCode() == 1062) { // Duplicate entry
            String msgErro = e.getMessage();

            if (msgErro.contains(txtRG.getText())) {
                mostrarAlerta("RG Duplicado", "O RG " + txtRG.getText() + " já pertence a outro médico.");
            }
            else if (msgErro.toUpperCase().contains("PRIMARY") || msgErro.contains(txtCodm.getText())) {
                mostrarAlerta("Código Duplicado", "O Código (CODM) " + txtCodm.getText() + " já existe.");
            }
            else {
                mostrarAlerta("Dado Duplicado", "Existe um dado duplicado.\n" + msgErro);
            }
        }
        else if (e.getErrorCode() == 1452) { // Erro de Chave Estrangeira (NROA não existe)
            mostrarAlerta("Ambulatório Inválido", "O número do ambulatório (" + txtNroa.getText() + ") não existe cadastrado.");
        }
        else {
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
            int c = Integer.parseInt(txtCodm.getText());
            if (c <= 0) erro += "Código deve ser maior que 0.\n";
        } catch (NumberFormatException e) { erro += "Código inválido.\n"; }

        if (txtNome.getText() == null || txtNome.getText().trim().isEmpty()) {
            erro += "Nome é obrigatório.\n";
        }

        try {
            int i = Integer.parseInt(txtIdade.getText());
            if (i <= 0) erro += "Idade inválida.\n";
        } catch (NumberFormatException e) { erro += "Idade deve ser um número.\n"; }

        if (txtEspecialidade.getText() == null || txtEspecialidade.getText().trim().isEmpty()) {
            erro += "Especialidade é obrigatória.\n";
        }

        try {
            Long.parseLong(txtRG.getText());
        } catch (NumberFormatException e) { erro += "RG deve conter apenas números.\n"; }

        try {
            Integer.parseInt(txtNroa.getText());
        } catch (NumberFormatException e) { erro += "Número do ambulatório inválido.\n"; }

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