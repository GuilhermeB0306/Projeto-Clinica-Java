package br.com.clinica.controller;

import br.com.clinica.DAO.MedicosDAO;
import br.com.clinica.model.Medicos;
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

public class MedicoController implements Initializable {

    @FXML private TableView<Medicos> tabela;

    // Declaração de TODAS as colunas
    @FXML private TableColumn<Medicos, Integer> colCodm;
    @FXML private TableColumn<Medicos, String> colNome;
    @FXML private TableColumn<Medicos, Integer> colIdade;       // Novo
    @FXML private TableColumn<Medicos, Long> colRG;             // Novo
    @FXML private TableColumn<Medicos, String> colEspecialidade;
    @FXML private TableColumn<Medicos, String> colCidade;
    @FXML private TableColumn<Medicos, Integer> colNroa;
    @FXML private TableColumn<Medicos, Void> colAcoes;

    @FXML private TextField txtBusca;

    private MedicosDAO dao = new MedicosDAO();
    private ObservableList<Medicos> listaMedicos = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Mapeamento EXATO com os getters do seu Model (Medicos)
        colCodm.setCellValueFactory(new PropertyValueFactory<>("codm"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colIdade.setCellValueFactory(new PropertyValueFactory<>("idade"));
        colRG.setCellValueFactory(new PropertyValueFactory<>("RG"));
        colEspecialidade.setCellValueFactory(new PropertyValueFactory<>("especialidade"));
        colCidade.setCellValueFactory(new PropertyValueFactory<>("cidade"));
        colNroa.setCellValueFactory(new PropertyValueFactory<>("fkNroa"));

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
            Medicos resultado = dao.buscarPorId(cod);

            listaMedicos.clear();
            if (resultado != null) {
                listaMedicos.add(resultado);
                tabela.setItems(listaMedicos);
            } else {
                mostrarAlerta("Aviso", "Nenhum médico encontrado com o código: " + cod);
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
        Callback<TableColumn<Medicos, Void>, TableCell<Medicos, Void>> cellFactory = new Callback<>() {
            @Override
            public TableCell<Medicos, Void> call(final TableColumn<Medicos, Void> param) {
                return new TableCell<>() {
                    private final Button btnEditar = new Button("Editar");
                    private final Button btnExcluir = new Button("Excluir");
                    private final HBox pane = new HBox(10, btnEditar, btnExcluir);

                    {
                        btnEditar.setStyle("-fx-background-color: #ffc107; -fx-cursor: hand;");
                        btnExcluir.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-cursor: hand;");

                        btnEditar.setOnAction(event -> {
                            Medicos data = getTableView().getItems().get(getIndex());
                            abrirModal(data, false);
                        });

                        btnExcluir.setOnAction(event -> {
                            Medicos data = getTableView().getItems().get(getIndex());
                            excluirMedico(data);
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
            listaMedicos.clear();
            listaMedicos.addAll(dao.listarTodos());
            tabela.setItems(listaMedicos);
        } catch (SQLException e) {
            mostrarAlerta("Erro ao listar", e.getMessage());
        }
    }

    @FXML
    private void handleNovo() {
        Medicos novo = new Medicos();
        boolean salvou = abrirModal(novo, true);
        if (salvou) carregarDados();
    }

    private void excluirMedico(Medicos medico) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Exclusão");
        alert.setHeaderText("Deseja excluir o médico " + medico.getNome() + "?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                dao.delete(medico);
                carregarDados();
            } catch (SQLException e) {
                mostrarAlerta("Erro", "Erro ao excluir.\n" + e.getMessage());
            }
        }
    }

    private boolean abrirModal(Medicos medico, boolean isNovo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/br/com/clinica/view/MedicoForm.fxml"));
            VBox page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(isNovo ? "Novo Médico" : "Editar Médico");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tabela.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            MedicoFormController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setMedico(medico, isNovo);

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