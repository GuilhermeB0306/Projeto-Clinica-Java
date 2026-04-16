package br.com.clinica.controller;

import br.com.clinica.DAO.ConsultasDAO;
import br.com.clinica.model.Consultas;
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
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class ConsultaController implements Initializable {

    @FXML private TableView<Consultas> tabela;

    @FXML private TableColumn<Consultas, Integer> colCodm;
    @FXML private TableColumn<Consultas, Integer> colCodp;
    @FXML private TableColumn<Consultas, LocalDate> colData;
    @FXML private TableColumn<Consultas, LocalTime> colHora;
    @FXML private TableColumn<Consultas, Void> colAcoes;

    @FXML private TextField txtBusca;
    @FXML private ComboBox<String> cbTipoBusca;

    private ConsultasDAO dao = new ConsultasDAO();
    private ObservableList<Consultas> listaConsultas = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbTipoBusca.getSelectionModel().selectFirst();

        colCodm.setCellValueFactory(new PropertyValueFactory<>("codm"));
        colCodp.setCellValueFactory(new PropertyValueFactory<>("codp"));
        colData.setCellValueFactory(new PropertyValueFactory<>("data_consulta"));
        colHora.setCellValueFactory(new PropertyValueFactory<>("hora"));

        adicionarBotoesDeAcao();
        carregarDados();
    }

    @FXML
    private void handleBuscar() {
        String termo = txtBusca.getText();
        String tipo = cbTipoBusca.getValue().toLowerCase();

        if (termo == null || termo.trim().isEmpty()) {
            carregarDados();
            return;
        }

        try {
            int cod = Integer.parseInt(termo);

            if(tipo.equals("médico")) tipo = "medico";

            List<Consultas> resultado = dao.buscarPorCodigo(cod, tipo);

            listaConsultas.clear();
            if (!resultado.isEmpty()) {
                listaConsultas.addAll(resultado);
                tabela.setItems(listaConsultas);
            } else {
                mostrarAlerta("Aviso", "Nenhuma consulta encontrada para este código.");
            }

        } catch (NumberFormatException e) {
            mostrarAlerta("Erro na busca", "Por favor, digite apenas números no campo de código.");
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
        Callback<TableColumn<Consultas, Void>, TableCell<Consultas, Void>> cellFactory = new Callback<>() {
            @Override
            public TableCell<Consultas, Void> call(final TableColumn<Consultas, Void> param) {
                return new TableCell<>() {
                    private final Button btnEditar = new Button("Editar");
                    private final Button btnExcluir = new Button("Excluir");
                    private final HBox pane = new HBox(10, btnEditar, btnExcluir);

                    {
                        btnEditar.setStyle("-fx-background-color: #ffc107; -fx-cursor: hand;");
                        btnExcluir.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-cursor: hand;");

                        btnEditar.setOnAction(event -> {
                            Consultas data = getTableView().getItems().get(getIndex());
                            abrirModal(data, false);
                        });

                        btnExcluir.setOnAction(event -> {
                            Consultas data = getTableView().getItems().get(getIndex());
                            excluirConsulta(data);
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
            listaConsultas.clear();
            listaConsultas.addAll(dao.listarTodos());
            tabela.setItems(listaConsultas);
        } catch (SQLException e) {
            mostrarAlerta("Erro ao listar", e.getMessage());
        }
    }

    @FXML
    private void handleNova() {
        Consultas nova = new Consultas();
        boolean salvou = abrirModal(nova, true);
        if (salvou) carregarDados();
    }

    private void excluirConsulta(Consultas consulta) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Exclusão");
        alert.setHeaderText("Deseja desmarcar esta consulta?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                dao.delete(consulta);
                carregarDados();
            } catch (SQLException e) {
                mostrarAlerta("Erro", "Erro ao excluir.\n" + e.getMessage());
            }
        }
    }

    private boolean abrirModal(Consultas consulta, boolean isNovo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/br/com/clinica/view/ConsultaForm.fxml"));
            VBox page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(isNovo ? "Agendar Consulta" : "Reagendar/Editar Consulta");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tabela.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            ConsultaFormController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setConsulta(consulta, isNovo);

            dialogStage.showAndWait();
            return controller.isOkClicked();

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void mostrarAlerta(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        if(titulo.contains("Erro")) alert.setAlertType(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}