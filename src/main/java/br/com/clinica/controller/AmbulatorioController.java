package br.com.clinica.controller;

import br.com.clinica.DAO.AmbulatorioDAO;
import br.com.clinica.model.Ambulatorios;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;

public class AmbulatorioController implements Initializable {

    @FXML private TableView<Ambulatorios> tabela;
    @FXML private TableColumn<Ambulatorios, Integer> colNroa;
    @FXML private TableColumn<Ambulatorios, Integer> colAndar;
    @FXML private TableColumn<Ambulatorios, Integer> colCapacidade;
    @FXML private TableColumn<Ambulatorios, Void> colAcoes;

    @FXML private TextField txtBusca;

    private AmbulatorioDAO dao = new AmbulatorioDAO();
    private ObservableList<Ambulatorios> listaAmbulatorios = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colNroa.setCellValueFactory(new PropertyValueFactory<>("nroa"));
        colAndar.setCellValueFactory(new PropertyValueFactory<>("andar"));
        colCapacidade.setCellValueFactory(new PropertyValueFactory<>("capacidade"));

        adicionarBotoesDeAcao();
        carregarDados();
    }

    @FXML
    private void handleBuscar() {
        String termo = txtBusca.getText();

        if (termo == null || termo.trim().isEmpty()) {
            carregarDados(); // Se vazio, carrega tudo
            return;
        }

        try {
            int nroa = Integer.parseInt(termo);
            Ambulatorios resultado = dao.buscarPorId(nroa);

            listaAmbulatorios.clear();
            if (resultado != null) {
                listaAmbulatorios.add(resultado);
                tabela.setItems(listaAmbulatorios);
            } else {
                mostrarAlerta("Aviso", "Nenhum ambulatório encontrado com o número: " + nroa);
            }

        } catch (NumberFormatException e) {
            mostrarAlerta("Erro na busca", "Por favor, digite apenas números para o ID.");
        } catch (SQLException e) {
            mostrarAlerta("Erro de Banco", e.getMessage());
        }
    }

    @FXML
    private void handleLimpar() {
        txtBusca.clear();
        carregarDados();
    }

    private void adicionarBotoesDeAcao() {
        Callback<TableColumn<Ambulatorios, Void>, TableCell<Ambulatorios, Void>> cellFactory = new Callback<>() {
            @Override
            public TableCell<Ambulatorios, Void> call(final TableColumn<Ambulatorios, Void> param) {
                return new TableCell<>() {
                    private final Button btnEditar = new Button("Editar");
                    private final Button btnExcluir = new Button("Excluir");
                    private final HBox pane = new HBox(10, btnEditar, btnExcluir);

                    {
                        btnEditar.setStyle("-fx-background-color: #ffc107; -fx-cursor: hand;");
                        btnExcluir.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-cursor: hand;");

                        btnEditar.setOnAction(event -> {
                            Ambulatorios data = getTableView().getItems().get(getIndex());
                            abrirModal(data, false);
                        });

                        btnExcluir.setOnAction(event -> {
                            Ambulatorios data = getTableView().getItems().get(getIndex());
                            excluirAmbulatorio(data);
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) setGraphic(null);
                        else setGraphic(pane);
                    }
                };
            }
        };
        colAcoes.setCellFactory(cellFactory);
    }

    private void carregarDados() {
        try {
            listaAmbulatorios.clear();
            listaAmbulatorios.addAll(dao.listarTodos());
            tabela.setItems(listaAmbulatorios);
            tabela.refresh();
        } catch (SQLException e) {
            mostrarAlerta("Erro", "Erro ao listar dados: " + e.getMessage());
        }
    }

    @FXML
    private void handleNovo() {
        Ambulatorios novo = new Ambulatorios();
        boolean salvou = abrirModal(novo, true);
        if (salvou) carregarDados();
    }

    private void excluirAmbulatorio(Ambulatorios ambulatorio) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Exclusão");
        alert.setHeaderText("Excluir Ambulatório Nº " + ambulatorio.getNroa() + "?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                dao.delete(ambulatorio);
                carregarDados();
            } catch (SQLException e) {
                mostrarAlerta("Erro", "Não foi possível excluir (verifique vínculos com médicos).\n" + e.getMessage());
            }
        }
    }

    private boolean abrirModal(Ambulatorios ambulatorio, boolean isNovo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/br/com/clinica/view/AmbulatorioForm.fxml"));
            VBox page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(isNovo ? "Novo Ambulatório" : "Editar Ambulatório");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tabela.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            AmbulatorioFormController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setAmbulatorio(ambulatorio, isNovo);

            dialogStage.showAndWait();
            return controller.isOkClicked();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void mostrarAlerta(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION); // Usei Information para avisos de busca
        if(titulo.contains("Erro")) alert.setAlertType(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}