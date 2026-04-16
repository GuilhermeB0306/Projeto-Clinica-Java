package br.com.clinica.controller;

import br.com.clinica.DAO.PacientesDAO; // DAO continua Plural
import br.com.clinica.model.Pacientes;  // Model continua Plural (baseado no seu import)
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

public class PacienteController implements Initializable {

    @FXML private TableView<Pacientes> tabela;
    @FXML private TableColumn<Pacientes, Integer> colCodp;
    @FXML private TableColumn<Pacientes, String> colNome;
    @FXML private TableColumn<Pacientes, Integer> colIdade;
    @FXML private TableColumn<Pacientes, Long> colRG;
    @FXML private TableColumn<Pacientes, String> colProblema;
    @FXML private TableColumn<Pacientes, Void> colAcoes;

    @FXML private TextField txtBusca;

    private PacientesDAO dao = new PacientesDAO();
    private ObservableList<Pacientes> listaPacientes = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colCodp.setCellValueFactory(new PropertyValueFactory<>("codp"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colIdade.setCellValueFactory(new PropertyValueFactory<>("idade"));
        colRG.setCellValueFactory(new PropertyValueFactory<>("RG"));
        colProblema.setCellValueFactory(new PropertyValueFactory<>("problema"));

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
            int codp = Integer.parseInt(termo);
            Pacientes resultado = dao.buscarPorId(codp);

            listaPacientes.clear();
            if (resultado != null) {
                listaPacientes.add(resultado);
                tabela.setItems(listaPacientes);
            } else {
                mostrarAlerta("Aviso", "Nenhum paciente encontrado com o código: " + codp);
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
        Callback<TableColumn<Pacientes, Void>, TableCell<Pacientes, Void>> cellFactory = new Callback<>() {
            @Override
            public TableCell<Pacientes, Void> call(final TableColumn<Pacientes, Void> param) {
                return new TableCell<>() {
                    private final Button btnEditar = new Button("Editar");
                    private final Button btnExcluir = new Button("Excluir");
                    private final HBox pane = new HBox(10, btnEditar, btnExcluir);

                    {
                        btnEditar.setStyle("-fx-background-color: #ffc107; -fx-cursor: hand;");
                        btnExcluir.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-cursor: hand;");

                        btnEditar.setOnAction(event -> {
                            Pacientes data = getTableView().getItems().get(getIndex());
                            abrirModal(data, false);
                        });

                        btnExcluir.setOnAction(event -> {
                            Pacientes data = getTableView().getItems().get(getIndex());
                            excluirPaciente(data);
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
            listaPacientes.clear();
            listaPacientes.addAll(dao.listarTodos());
            tabela.setItems(listaPacientes);
            tabela.refresh();
        } catch (SQLException e) {
            mostrarAlerta("Erro ao listar", e.getMessage());
        }
    }

    @FXML
    private void handleNovo() {
        Pacientes novo = new Pacientes();
        boolean salvou = abrirModal(novo, true);
        if (salvou) carregarDados();
    }

    private void excluirPaciente(Pacientes paciente) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Exclusão");
        alert.setHeaderText("Deseja excluir o paciente " + paciente.getNome() + "?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                dao.delete(paciente.getCodp());
                carregarDados();
            } catch (SQLException e) {
                mostrarAlerta("Erro", "Erro ao excluir.\n" + e.getMessage());
            }
        }
    }

    private boolean abrirModal(Pacientes paciente, boolean isNovo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/br/com/clinica/view/PacienteForm.fxml"));
            VBox page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(isNovo ? "Novo Paciente" : "Editar Paciente");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tabela.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            PacienteFormController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setPaciente(paciente, isNovo);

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