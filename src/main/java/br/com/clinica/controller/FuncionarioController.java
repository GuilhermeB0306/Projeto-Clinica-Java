package br.com.clinica.controller;

import br.com.clinica.DAO.FuncionarioDAO; // Ajuste se o nome do arquivo for FuncionariosDAO
import br.com.clinica.model.Funcionarios;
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
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;

public class FuncionarioController implements Initializable {

    @FXML private TableView<Funcionarios> tabela;

    @FXML private TableColumn<Funcionarios, Integer> colCodf;
    @FXML private TableColumn<Funcionarios, String> colNome;
    @FXML private TableColumn<Funcionarios, Integer> colIdade;
    @FXML private TableColumn<Funcionarios, Long> colRG;
    @FXML private TableColumn<Funcionarios, BigDecimal> colSalario;
    @FXML private TableColumn<Funcionarios, String> colDepartamento;
    @FXML private TableColumn<Funcionarios, Integer> colTempo;
    @FXML private TableColumn<Funcionarios, Void> colAcoes;

    @FXML private TextField txtBusca;

    private FuncionarioDAO dao = new FuncionarioDAO();
    private ObservableList<Funcionarios> listaFuncionarios = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colCodf.setCellValueFactory(new PropertyValueFactory<>("codf"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colIdade.setCellValueFactory(new PropertyValueFactory<>("idade"));
        colRG.setCellValueFactory(new PropertyValueFactory<>("RG"));
        colSalario.setCellValueFactory(new PropertyValueFactory<>("salario"));
        colDepartamento.setCellValueFactory(new PropertyValueFactory<>("departamento"));
        colTempo.setCellValueFactory(new PropertyValueFactory<>("tempoServico"));

        adicionarBotoesDeAcao();
        carregarDados();
    }

    @FXML
    private void handleBuscar() {
        String termo = txtBusca.getText();

        if (termo == null || termo.trim().isEmpty()) {
            carregarDados();
            return;
        }

        try {
            int cod = Integer.parseInt(termo);
            Funcionarios resultado = dao.buscarPorId(cod);

            listaFuncionarios.clear();
            if (resultado != null) {
                listaFuncionarios.add(resultado);
                tabela.setItems(listaFuncionarios);
            } else {
                mostrarAlerta("Aviso", "Nenhum funcionário encontrado com o código: " + cod);
            }

        } catch (NumberFormatException e) {
            mostrarAlerta("Erro na busca", "Por favor, digite apenas números.");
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
        Callback<TableColumn<Funcionarios, Void>, TableCell<Funcionarios, Void>> cellFactory = new Callback<>() {
            @Override
            public TableCell<Funcionarios, Void> call(final TableColumn<Funcionarios, Void> param) {
                return new TableCell<>() {
                    private final Button btnEditar = new Button("Editar");
                    private final Button btnExcluir = new Button("Excluir");
                    private final HBox pane = new HBox(10, btnEditar, btnExcluir);

                    {
                        btnEditar.setStyle("-fx-background-color: #ffc107; -fx-cursor: hand;");
                        btnExcluir.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-cursor: hand;");

                        btnEditar.setOnAction(event -> {
                            Funcionarios data = getTableView().getItems().get(getIndex());
                            abrirModal(data, false);
                        });

                        btnExcluir.setOnAction(event -> {
                            Funcionarios data = getTableView().getItems().get(getIndex());
                            excluirFuncionario(data);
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
            listaFuncionarios.clear();
            listaFuncionarios.addAll(dao.listarTodos());
            tabela.setItems(listaFuncionarios);
        } catch (SQLException e) {
            mostrarAlerta("Erro ao listar", e.getMessage());
        }
    }

    @FXML
    private void handleNovo() {
        Funcionarios novo = new Funcionarios();
        boolean salvou = abrirModal(novo, true);
        if (salvou) carregarDados();
    }

    private void excluirFuncionario(Funcionarios funcionario) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Exclusão");
        alert.setHeaderText("Deseja excluir o funcionário " + funcionario.getNome() + "?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                dao.delete(funcionario);
                carregarDados();
            } catch (SQLException e) {
                mostrarAlerta("Erro", "Erro ao excluir.\n" + e.getMessage());
            }
        }
    }

    private boolean abrirModal(Funcionarios funcionario, boolean isNovo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/br/com/clinica/view/FuncionarioForm.fxml"));
            VBox page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(isNovo ? "Novo Funcionário" : "Editar Funcionário");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tabela.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            FuncionarioFormController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setFuncionario(funcionario, isNovo);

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