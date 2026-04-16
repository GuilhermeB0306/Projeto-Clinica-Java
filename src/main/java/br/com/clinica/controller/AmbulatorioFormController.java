package br.com.clinica.controller;

import br.com.clinica.DAO.AmbulatorioDAO;
import br.com.clinica.model.Ambulatorios;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class AmbulatorioFormController {

    @FXML private TextField txtNroa;
    @FXML private TextField txtAndar;
    @FXML private TextField txtCapacidade;

    private Stage dialogStage;
    private Ambulatorios ambulatorio;
    private boolean okClicked = false;
    private boolean isNovo;

    private AmbulatorioDAO dao = new AmbulatorioDAO();

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setAmbulatorio(Ambulatorios ambulatorio, boolean isNovo) {
        this.ambulatorio = ambulatorio;
        this.isNovo = isNovo;

        if (!isNovo) {
            txtNroa.setText(String.valueOf(ambulatorio.getNroa()));
            txtNroa.setDisable(true);
            txtAndar.setText(String.valueOf(ambulatorio.getAndar()));
            txtCapacidade.setText(String.valueOf(ambulatorio.getCapacidade()));
        }
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    @FXML
    private void handleSalvar() {

        if (validarEntrada()) {

            ambulatorio.setNroa(Integer.parseInt(txtNroa.getText()));
            ambulatorio.setAndar(Integer.parseInt(txtAndar.getText()));
            ambulatorio.setCapacidade(Integer.parseInt(txtCapacidade.getText()));

            try {

                if (isNovo) {
                    dao.insert(ambulatorio);
                } else {
                    dao.update(ambulatorio);
                }


                okClicked = true;
                dialogStage.close();

            } catch (SQLException e) {

                if (e.getErrorCode() == 1062) {
                    mostrarAlerta("Código Duplicado",
                            "O Nº do Ambulatório " + txtNroa.getText() + " já está cadastrado.\n" +
                                    "Por favor, informe um número diferente.");
                } else {

                    mostrarAlerta("Erro de Banco de Dados",
                            "Não foi possível salvar.\nDetalhe: " + e.getMessage());
                }
            } catch (Exception e) {
                mostrarAlerta("Erro Inesperado", e.getMessage());
            }
        }
    }

    @FXML
    private void handleCancelar() {
        dialogStage.close();
    }


    private boolean validarEntrada() {
        String erro = "";

        try {
            int nroa = Integer.parseInt(txtNroa.getText());
            if (nroa <= 0) erro += "O Nº Ambulatório deve ser maior que 0.\n";
        } catch (NumberFormatException e) {
            erro += "Nº Ambulatório inválido.\n";
        }

        try {
            int andar = Integer.parseInt(txtAndar.getText());

            if (andar <= 0) erro += "O Andar deve ser maior que 0.\n";
        } catch (NumberFormatException e) {
            erro += "Andar inválido.\n";
        }

        try {
            int cap = Integer.parseInt(txtCapacidade.getText());
            if (cap <= 0) erro += "A Capacidade deve ser maior que 0.\n";
        } catch (NumberFormatException e) {
            erro += "Capacidade inválida.\n";
        }

        if (erro.isEmpty()) {
            return true;
        } else {
            mostrarAlerta("Campos Inválidos", erro);
            return false;
        }
    }

    private void mostrarAlerta(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR); // Ícone de Erro Vermelho
        alert.setTitle("Erro");
        alert.setHeaderText(titulo);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}