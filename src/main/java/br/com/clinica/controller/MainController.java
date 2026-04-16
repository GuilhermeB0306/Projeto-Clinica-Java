package br.com.clinica.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML
    private BorderPane mainBorderPane;

    @FXML
    private Button btnAmbulatorios;

    @FXML
    private Button btnMedicos;

    @FXML
    private Button btnPacientes;

    @FXML
    private Button btnFuncionarios;

    @FXML
    private Button btnConsultas;

    @FXML
    private Button btnRelatorios;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
    }

    @FXML
    void handleBtnAmbulatorios(ActionEvent event) {
        carregarTela("/br/com/clinica/view/AmbulatorioView.fxml");
    }

    @FXML
    void handleBtnMedicos(ActionEvent event) {
        carregarTela("/br/com/clinica/view/MedicoView.fxml");
    }

    @FXML
    void handleBtnPacientes(ActionEvent event) {
        carregarTela("/br/com/clinica/view/PacienteView.fxml");
    }

    @FXML
    void handleBtnFuncionarios(ActionEvent event) {
        carregarTela("/br/com/clinica/view/FuncionarioView.fxml");
    }

    @FXML
    void handleBtnConsultas(ActionEvent event) {
        carregarTela("/br/com/clinica/view/ConsultaView.fxml");
    }

    @FXML
    void handleBtnRelatorios(ActionEvent event) {
        carregarTela("/br/com/clinica/view/RelatorioView.fxml");
    }

    private void carregarTela(String caminhoFXML) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(caminhoFXML));
            Parent view = loader.load();
            mainBorderPane.setCenter(view);
        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erro");
            alert.setHeaderText("Erro ao carregar tela");
            alert.setContentText("Não foi possível carregar: " + caminhoFXML + "\n" + e.getMessage());
            alert.showAndWait();
        }
    }
}