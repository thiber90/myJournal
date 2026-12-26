package controllers;

import com.sun.javafx.scene.control.skin.TableViewSkin;
import config.JPAUtil;
import daos.EventDao;
import entities.EventEntity;
import entities.TypeEnum;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.net.URL;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class JournalController {

    @FXML
    private TableView<EventEntity> tableEvent;

    @FXML
    private TableColumn<EventEntity, Boolean> selectColumn;

    @FXML
    private TableColumn<EventEntity, String> commentColumn;

    @FXML
    private ComboBox<String> sortComboBox;


    @FXML private Label deleteMessageLabel; // Add this to your FXML file

    @FXML private Button edit;

    @FXML private Button delete;

    @FXML private TextArea filterField;

    private ObservableList<EventEntity> eventList;

    private MainController mainController;

    private EventDao eventDao = new EventDao(JPAUtil.getEntityManager());

    private TypeEnum currentType;



    @FXML
    private VBox contentArea;


    private void filterDatas(){
            tableEvent.setItems(FXCollections.observableArrayList(eventList.stream().filter(predicateFilter).collect(Collectors.toList())));
            refreshButtons();

    }

    Predicate<EventEntity> predicateFilter = event -> {
        if ("Author".equals(sortComboBox.getValue()) && !filterField.getText().equals("")) {
            return event.getAuthor().toLowerCase().contains(filterField.getText().toLowerCase());
        }
        if ("Title".equals(sortComboBox.getValue()) && !filterField.getText().equals("")){
            return event.getTitle().toLowerCase().contains(filterField.getText().toLowerCase());}
        return true;
    };;    ;

    public void setupColumns() {

        tableEvent.setRowFactory(tv -> {
            TableRow<EventEntity> row = new TableRow<EventEntity>() {
                @Override
                public void updateIndex(int index) {
                    super.updateIndex(index);
                    if (index >= 0) {
                        this.pseudoClassStateChanged(PseudoClass.getPseudoClass("focused"), false);
                    }
                }
            };

            row.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
                if (row.getIndex() >= 0) {
                    Node clickedNode = (Node) event.getTarget();
                    while (clickedNode != null && !(clickedNode instanceof TableCell)) {
                        clickedNode = clickedNode.getParent();
                    }
                    if (clickedNode instanceof TableCell) {
                        TableCell cell = (TableCell) clickedNode;
                        int columnIndex = cell.getTableView().getColumns().indexOf(cell.getTableColumn());
                        if (columnIndex != 0) {
                            event.consume();
                        }
                    }
                }
            });

            return row;
        });

        tableEvent.setStyle("-fx-focus-color: #dddddd; -fx-faint-focus-color: transparent;");
        tableEvent.setSkin(new TableViewSkin<EventEntity>(tableEvent)
        {
            @Override
            public int getItemCount()
            {
                int r = super.getItemCount();
                return r == 0 ? 1 : r;
            }
        });



        selectColumn.setCellValueFactory(new PropertyValueFactory<>("selected"));
        selectColumn.setCellFactory(tc -> new TableCell<EventEntity, Boolean>() {
            private final CheckBox checkBox = new CheckBox();

            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(checkBox);
                    EventEntity event = getTableView().getItems().get(getIndex());
                    checkBox.setSelected(event.isSelected());
                    checkBox.setOnAction(e -> {
                        event.setSelected(checkBox.isSelected());
                        refreshButtons();
                    });
                }
            }
        });

        // Setup comment column with tooltip
        commentColumn.setCellValueFactory(new PropertyValueFactory<>("comment"));
        commentColumn.setCellFactory(tc -> new TableCell<EventEntity, String>() {
            private Tooltip tooltip = new Tooltip();

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setTooltip(null);
                } else {
                    setText(item.length() > 50 ? item.substring(0, 47) + "..." : item);
                    tooltip.setText(item);
                    tooltip.setWrapText(true);
                    tooltip.setMaxWidth(300);
                    tooltip.setShowDuration(Duration.seconds(30)); // Show for 30 seconds
                    tooltip.setShowDelay(Duration.millis(200)); // Show after 200 milliseconds
                    setTooltip(tooltip);
                }
            }
        });
        setupSortComboBox();

        filterField.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(final ObservableValue<? extends String> observable, final String oldValue, final String newValue) {
                filterDatas();
            }
        });

    }


    private void setupSortComboBox() {
        ObservableList<String> sortOptions = FXCollections.observableArrayList(
                "","Title",
                "Author"
        );
        sortComboBox.setItems(sortOptions);
        sortComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                filterDatas();
            }
        });
    }

    public void loadEventData(TypeEnum type) {
        currentType=type;
        List<EventEntity> events = eventDao.findAllByType(type);
        eventList = FXCollections.observableArrayList(events);
        tableEvent.setItems(eventList);
        refreshButtons();
        filterDatas();
    }

    public List<EventEntity> getSelectedEvents() {
        return tableEvent.getItems().stream()
                .filter(EventEntity::isSelected)
                .collect(Collectors.toList());
    }










    @FXML
    private void handleAddButton() {
        MainController mainController = getMainController();
        if (mainController != null) {
            mainController.loadAddEventView(currentType);
        }
    }

    @FXML
    private void handleEditButton() {
        MainController mainController = getMainController();
        EventEntity event = getSelectedEvents().get(0);
        if (mainController != null) {
            mainController.loadAddEventView(event);
        }
    }

    @FXML
    private void handleDelete() {
        List<EventEntity> eventsToDelete = getSelectedEvents();
        int numberToDelete = eventsToDelete.size();
        if(!eventsToDelete.isEmpty()) {
            for (EventEntity event : getSelectedEvents()) {
                eventDao.deleteById(event.getId());
            }
        }


        if(numberToDelete>0){
            loadEventData(currentType);
            deleteMessageLabel.setTextFill(Color.RED);
            deleteMessageLabel.setText(numberToDelete + " row(s) deleted.");
        }

    }

    public void refreshButtons(){
        refreshEditButton();
        refreshDeleteButton();
    }

    private void refreshEditButton(){
        if(getSelectedEvents().size()==1){
            edit.setOpacity(1);
            edit.setDisable(false);
        } else {
            edit.setOpacity(0.5);
            edit.setDisable(true);
        }
    }

    private void refreshDeleteButton(){
        if(getSelectedEvents().size()>0){
            delete.setOpacity(1);
            delete.setDisable(false);
        } else {
            delete.setOpacity(0.5);
            delete.setDisable(true);
        }
    }

    private MainController getMainController() {
        return mainController;
    }

    public void setMainController(MainController controller) {
        this.mainController=controller;
    }


    // Other methods to load and display entries
}