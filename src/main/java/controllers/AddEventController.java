package controllers;

import config.JPAUtil;
import daos.EventDao;
import entities.EventEntity;
import entities.TypeEnum;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

public class AddEventController {

    @FXML
    private TextField titleField;
    @FXML
    private TextField authorField;
    @FXML
    private ComboBox<Integer> evaluationComboBox;
    @FXML
    private TextField placeField;
    @FXML
    private ComboBox<TypeEnum> typeComboBox;
    @FXML
    private TextArea commentField;
    @FXML
    private DatePicker datePicker;
    @FXML
    private Label errorMessageLabel; // Add this to your FXML file

    @FXML
    private VBox contentArea;

    private MainController mainController;

    private EventDao eventDao = new EventDao(JPAUtil.getEntityManager());

    private EventEntity data;

    private TypeEnum currentType;

    @FXML
    public void initialize() {
        // Initialize Evaluation ComboBox
        evaluationComboBox.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
        evaluationComboBox.setValue(1); // Set default value to 1

        // Initialize Type ComboBox
        typeComboBox.setItems(FXCollections.observableArrayList(TypeEnum.SERIE, TypeEnum.FILM, TypeEnum.LIVRE, TypeEnum.SPECTACLE));
        errorMessageLabel.setTextFill(Color.RED);

    }

    @FXML
    private void handleSave() {
        if (validateFields()) {
            if (data == null) {
                EventEntity newEvent = new EventEntity();
                newEvent.setTitle(titleField.getText());
                newEvent.setAuthor(authorField.getText());
                newEvent.setEvaluation(evaluationComboBox.getValue());
                newEvent.setPlace(placeField.getText());
                newEvent.setEventType(typeComboBox.getValue());
                newEvent.setComment(commentField.getText());
                newEvent.setEventDate(datePicker.getValue()); // This returns LocalDate
                newEvent.setCreationDate(LocalDate.now()); // This returns LocalDate

                eventDao.save(newEvent);
                currentType=newEvent.getEventType();
            } else {

                data.setTitle(titleField.getText());
                data.setAuthor(authorField.getText());
                data.setEvaluation(evaluationComboBox.getValue());
                data.setPlace(placeField.getText());
                data.setEventType(typeComboBox.getValue());
                data.setComment(commentField.getText());
                data.setEventDate(datePicker.getValue()); // This returns LocalDate
                data.setCreationDate(LocalDate.now()); // This returns LocalDate
                eventDao.update(data);
                currentType=data.getEventType();
            }

            clearFields();
            loadJournalView();
        }

    }

    private void clearFields() {
        titleField.clear();
        authorField.clear();
        evaluationComboBox.setValue(1);
        placeField.clear();
        typeComboBox.getSelectionModel().clearSelection();
        commentField.clear();
        datePicker.setValue(null);
        errorMessageLabel.setText(""); // Clear any previous error messages

    }

    private boolean validateFields() {
        StringBuilder errorMessage = new StringBuilder();
        Set<String> fields = new HashSet<String>();

        if (titleField.getText().trim().isEmpty()) {
            fields.add("Title");
        }
        if (authorField.getText().trim().isEmpty()) {
            fields.add("Author");
        }

        if (typeComboBox.getValue() == null) {
            fields.add("Type");
        }
        if (datePicker.getValue() == null) {
            fields.add("Date");
        }

        if (!fields.isEmpty()) {
            fields.stream().forEach(e -> errorMessage.append(e + ", "));
            errorMessageLabel.setText(errorMessage.substring(0, errorMessage.length() - 2) + " cannot be empty.");
            return false;
        }
        return true;
    }

    public void setData(EventEntity entity) {
        data = entity;
        titleField.setText(entity.getTitle());
        authorField.setText(entity.getAuthor());
        evaluationComboBox.setValue(entity.getEvaluation());
        placeField.setText(entity.getPlace());
        typeComboBox.setValue(entity.getEventType());
        commentField.setText(entity.getComment());
        datePicker.setValue(Instant.ofEpochMilli(entity.getEventDate().getTime()).atZone(ZoneId.systemDefault()).toLocalDate());
    }

    public void loadJournalView() {
        mainController.loadJournalView(currentType);
    }

    public void setMainController(MainController controller) {
        this.mainController = controller;
    }

    @FXML
    private void handleCancel() {
        loadJournalView();
    }

    public void setCurrentType(TypeEnum type){
        this.currentType=type;
    }
}
