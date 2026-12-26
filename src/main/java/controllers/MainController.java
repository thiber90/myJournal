package controllers;

import config.JPAUtil;
import daos.EventDao;
import entities.EventEntity;
import entities.TypeEnum;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class MainController implements Initializable {

    @FXML
    private TableView<EventEntity> tableEvent;

    @FXML
    private TableColumn<EventEntity, Boolean> selectColumn;

    @FXML
    private TableColumn<EventEntity, String> commentColumn;

    @FXML
    private ComboBox<String> sortComboBox;

    private ObservableList<EventEntity> eventList;

    private EventDao eventDao;

    @FXML
    private VBox contentArea;

    @FXML
    public void initialize() {
        loadJournalView(null);
    }

    private JournalController journalController;

    private AddEventController addEventController;



    public MainController() {
        this.eventDao = new EventDao(JPAUtil.getEntityManager());
    }


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadJournalView(null);

    }


    public void initializeScene(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            loader.setController(this);
            Parent root = loader.load();
            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.setTitle("My Journal");
            primaryStage.show();

            // Load event data after the scene is set
            //loadEventData();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }




    public void loadJournalView(TypeEnum type) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/journal.fxml"));
            Node journalView = loader.load();
            contentArea.getChildren().setAll(journalView);

            journalController = loader.getController();
            journalController.setMainController(this);

            // Appeler setupColumns ici, après que journal.fxml est chargé
            journalController.setupColumns();
            if(type!=null) {
                journalController.loadEventData(type);
            }
            journalController.refreshButtons();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setupColumns() {
        if (journalController != null) {
            journalController.setupColumns();
        } else {
            System.err.println("JournalController is null");
        }
    }


    public void loadAddEventView(EventEntity event, TypeEnum type) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/addEvent.fxml"));
            Node addEventView = loader.load();
            contentArea.getChildren().setAll(addEventView);

            addEventController = loader.getController();
            addEventController.setMainController(this);
            if (event != null){
                addEventController.setData(event);
             }
            addEventController.setCurrentType(type);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadAddEventView(TypeEnum type) {
        loadAddEventView(null, type);
    }

    public void loadAddEventView(EventEntity event) {
        loadAddEventView(event, event.getEventType());
    }

    public void handleSeriesAction(){
        loadJournalView(TypeEnum.SERIE);
    }

    public void handleFilmsAction(){
        loadJournalView(TypeEnum.FILM);
    }
    public void handleSpectaclesAction(){
        loadJournalView(TypeEnum.SPECTACLE);
    }
    public void handleLivresAction(){
        loadJournalView(TypeEnum.LIVRE);
    }




}