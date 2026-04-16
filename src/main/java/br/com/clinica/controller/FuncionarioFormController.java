package br.com.clinica.controller;

import br.com.clinica.DAO.FuncionarioDAO;
import br.com.clinica.model.Funcionarios;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.SQLException;

public class FuncionarioFormController {

    @FXML private TextField txtCodf;
    @FXML private TextField txtNome;
    @FXML private TextField txtIdade;
    @FXML private TextField txtRG;
    @FXML private TextField txtSalario;
    @FXML private TextField txtDepartamento;
    @FXML private TextField txtTempo;

    private Stage dialogStage;
    private Funcionarios funcionario;
    private boolean okClicked = false;
    private boolean isNovo;

    private FuncionarioDAO dao = new FuncionarioDAO();

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setFuncionario(Funcionarios funcionario, boolean isNovo) {
        this.funcionario = funcionario;
        this.isNovo = isNovo;

        if (!isNovo) {
            txtCodf.setText(String.valueOf(funcionario.getCodf()));
            txtCodf.setDisable(true); // Bloqueia ID

            txtNome.setText(funcionario.getNome());
            txtIdade.setText(String.valueOf(funcionario.getIdade()));
            txtRG.setText(String.valueOf(funcionario.getRG()));
            txtSalario.setText(funcionario.getSalario().toString()); // BigDecimal -> String
            txtDepartamento.setText(funcionario.getDepartamento());
            txtTempo.setText(String.valueOf(funcionario.getTempoServico()));
        }
    }

    public boolean isOkClicked() { return okClicked; }

    @FXML
    private void handleSalvar() {
        if (validarEntrada()) {
            funcionario.setCodf(Integer.parseInt(txtCodf.getText()));
            funcionario.setNome(txtNome.getText());
            funcionario.setIdade(Integer.parseInt(txtIdade.getText()));
            funcionario.setRG(Long.parseLong(txtRG.getText()));

            String salarioStr = txtSalario.getText().replace(",", ".");
            funcionario.setSalario(new BigDecimal(salarioStr));

            funcionario.setDepartamento(txtDepartamento.getText());
            funcionario.setTempoServico(Integer.parseInt(txtTempo.getText()));

            try {
                if (isNovo) {
                    dao.insert(funcionario);
                } else {
                    dao.update(funcionario);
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
        System.out.println("Erro SQL: " + e.getMessage());

        if (e.getErrorCode() == 1062) {
            String msgErro = e.getMessage();

            if (msgErro.contains(txtRG.getText())) {
                mostrarAlerta("RG Duplicado", "O RG " + txtRG.getText() + " já pertence a outro funcionário.");
            }
            else if (msgErro.toUpperCase().contains("PRIMARY") || msgErro.contains(txtCodf.getText())) {
                mostrarAlerta("Código Duplicado", "O Código (CODF) " + txtCodf.getText() + " já existe.");
            }
            else {
                mostrarAlerta("Dado Duplicado", "Existe um dado duplicado.\n" + msgErro);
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
            int c = Integer.parseInt(txtCodf.getText());
            if (c <= 0) erro += "Código deve ser maior que 0.\n";
        } catch (NumberFormatException e) { erro += "Código inválido.\n"; }

        if (txtNome.getText() == null || txtNome.getText().trim().isEmpty()) {
            erro += "Nome é obrigatório.\n";
        }

        try {
            int i = Integer.parseInt(txtIdade.getText());
            if (i <= 0) erro += "Idade inválida.\n";
        } catch (NumberFormatException e) { erro += "Idade deve ser um número.\n"; }

        try {
            Long.parseLong(txtRG.getText());
        } catch (NumberFormatException e) { erro += "RG deve conter apenas números.\n"; }

        try {
            String sal = txtSalario.getText().replace(",", ".");
            new BigDecimal(sal);
        } catch (Exception e) { erro += "Salário inválido (Ex: 2500.00).\n"; }

        try {
            Integer.parseInt(txtTempo.getText());
        } catch (NumberFormatException e) { erro += "Tempo de serviço inválido.\n"; }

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